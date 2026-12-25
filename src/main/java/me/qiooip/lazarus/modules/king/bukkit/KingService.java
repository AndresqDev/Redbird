package me.qiooip.lazarus.modules.king.bukkit;

import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.api.KingBroadcasts;
import me.qiooip.lazarus.modules.king.api.KingEvents;
import me.qiooip.lazarus.modules.king.api.KingFormatter;
import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.api.KingMessages;
import me.qiooip.lazarus.modules.king.api.KingRewards;
import me.qiooip.lazarus.modules.king.api.KingSettings;
import me.qiooip.lazarus.modules.kits.api.KitsApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;

import java.time.Clock;
import java.util.Objects;

public final class KingService implements KingApi, Listener {

    private final KitsApi kits;
    private final KingSettings settings;
    private final KingMessages messages;
    private final KingBroadcasts broadcasts;
    private final KingFormatter formatter;
    private final KingRewards rewards;
    private final KingEvents events;
    private final ListenerRegistrar listenerRegistrar;
    private final Clock clock;

    private boolean listenerRegistered;
    private boolean killedListenerBound;
    private boolean active;
    private long startTime;
    private Player kingPlayer;

    public KingService(
        KitsApi kits,
        KingSettings settings,
        KingMessages messages,
        KingBroadcasts broadcasts,
        KingFormatter formatter,
        KingRewards rewards,
        KingEvents events,
        ListenerRegistrar listenerRegistrar,
        Clock clock
    ) {
        this.kits = Objects.requireNonNull(kits, "kits");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.events = Objects.requireNonNull(events, "events");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.events.bindKilledListener(this::handleKingKilled);
        this.killedListenerBound = true;
    }

    public void stop() {
        try {
            this.active = false;
            this.kingPlayer = null;
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }

            if(this.killedListenerBound) {
                this.events.unbindKilledListener();
                this.killedListenerBound = false;
            }
        }
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    @Override
    public void startKillTheKing(Player kingPlayer) {
        this.active = true;
        this.startTime = this.clock.millis();
        this.kingPlayer = kingPlayer;

        this.kits.applyKit(kingPlayer, "King");

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(KingMessage.START_STARTED)
            .replace("<location>", this.formatter.formatLocationWithWorld(kingPlayer.getLocation())));
    }

    @Override
    public void stopKillTheKing(boolean death) {
        this.active = false;

        if(!death) {
            this.kingPlayer.getInventory().clear();
            this.kingPlayer.getInventory().setArmorContents(null);
        }

        this.kingPlayer = null;
    }

    @Override
    public String getKingName() {
        return this.kingPlayer.getName();
    }

    @Override
    public String getKingWorld() {
        return this.formatter.formatWorld(this.kingPlayer.getLocation());
    }

    @Override
    public String getKingLocation() {
        return this.formatter.formatLocationWithoutY(this.kingPlayer.getLocation());
    }

    @Override
    public String getKingLocationString() {
        if(!this.isActive()) {
            return this.messages.prefix() + this.messages.message(KingMessage.EXCEPTION_NOT_RUNNING);
        }

        return this.messages.prefix() + this.messages.message(KingMessage.KING_KINGS_LOCATION)
            .replace("<location>", this.formatter.formatLocationWithWorld(this.kingPlayer.getLocation()));
    }

    @Override
    public String getTimeLasted() {
        return this.formatter.formatDuration(this.clock.millis() - this.startTime);
    }

    private void handleKingKilled(Player king, Player killer) {
        this.rewards.rewardKiller(killer);

        this.messages.kingSlain().forEach(line -> this.broadcasts.sendMessage(line
            .replace("<king>", king.getName())
            .replace("<killer>", killer.getName())));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if(!this.isActive() || !event.getPlayer().getUniqueId().equals(this.kingPlayer.getUniqueId())) return;
        if(!this.settings.denyItemDrop()) return;

        event.setCancelled(true);

        event.getPlayer().updateInventory();
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(KingMessage.EXCEPTION_ITEM_DROP_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(!this.isActive() || !player.getUniqueId().equals(this.kingPlayer.getUniqueId())) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(!this.isActive() || !event.getEntity().getUniqueId().equals(this.kingPlayer.getUniqueId())) return;

        event.getDrops().clear();
        this.stopKillTheKing(true);

        if(event.getEntity().getKiller() != null) {
            this.events.fireKingKilled(event.getEntity(), event.getEntity().getKiller());
        }
    }
}
