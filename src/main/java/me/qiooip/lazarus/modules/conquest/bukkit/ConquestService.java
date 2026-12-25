package me.qiooip.lazarus.modules.conquest.bukkit;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.event.ConquestStartEvent;
import me.qiooip.lazarus.games.conquest.event.ConquestStopEvent;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.api.ConquestEvents;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import me.qiooip.lazarus.modules.conquest.api.ConquestFormatter;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;
import me.qiooip.lazarus.modules.conquest.api.ConquestSettings;
import me.qiooip.lazarus.modules.conquest.api.ConquestSigns;
import me.qiooip.lazarus.modules.conquest.storage.ConquestLoadResult;
import me.qiooip.lazarus.modules.conquest.storage.ConquestRepository;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Objects;
import java.util.function.Supplier;

public final class ConquestService implements ConquestApi, Listener {

    private final ConquestRepository repository;
    private final ConquestSettings settings;
    private final ConquestMessages messages;
    private final ConquestBroadcasts broadcasts;
    private final ConquestFormatter formatter;
    private final ConquestFactions factions;
    private final ConquestEvents events;
    private final Supplier<LootApi> lootApi;
    private final ListenerRegistrar listenerRegistrar;
    private final ConquestEventListener eventListener;

    private ConquestData conquest;
    private RunningConquest runningConquest;
    private boolean eventListenerRegistered;
    private boolean dynamicListenerRegistered;
    private boolean started;

    public ConquestService(
        ConquestRepository repository,
        ConquestSettings settings,
        ConquestMessages messages,
        ConquestBroadcasts broadcasts,
        ConquestFormatter formatter,
        ConquestFactions factions,
        ConquestEvents events,
        ConquestSigns signs,
        Supplier<LootApi> lootApi,
        ListenerRegistrar listenerRegistrar
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.events = Objects.requireNonNull(events, "events");
        this.lootApi = Objects.requireNonNull(lootApi, "lootApi");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.eventListener = new ConquestEventListener(factions, settings, Objects.requireNonNull(signs, "signs"));
    }

    public void start() {
        ConquestLoadResult result = this.repository.load();
        this.conquest = result.getConquest();

        if(result.isContentPresent()) {
            this.factions.setConquestDeathban(this.conquest, true);
        }

        this.listenerRegistrar.register(this.eventListener);
        this.eventListenerRegistered = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started && this.conquest != null) {
                this.repository.save(this.conquest);
            }
        } finally {
            try {
                if(this.isActive()) {
                    this.stopConquest(true);
                }
            } finally {
                if(this.eventListenerRegistered) {
                    this.listenerRegistrar.unregister(this.eventListener);
                    this.eventListenerRegistered = false;
                }
                this.started = false;
            }
        }
    }

    @Override
    public ConquestData getConquest() {
        return this.conquest;
    }

    @Override
    public RunningConquest getRunningConquest() {
        return this.runningConquest;
    }

    @Override
    public boolean isActive() {
        return this.runningConquest != null;
    }

    @Override
    public void startConquest(CommandSender sender) {
        if(this.conquest.getCuboids().values().stream().anyMatch(Objects::isNull)) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(ConquestMessage.CONQUEST_START_NOT_SETUP));
            return;
        }

        this.listenerRegistrar.register(this);
        this.dynamicListenerRegistered = true;
        this.events.bind();

        this.factions.setConquestDeathban(this.conquest, false);

        LootData loot = this.lootApi.get().getLootByName("Conquest");
        this.runningConquest = new RunningConquest(this.conquest, loot, this.settings.capTime());

        new ConquestStartEvent(this.runningConquest);

        this.messages.startedLines().forEach(line -> this.broadcasts.sendMessage(
            this.formatter.formatConquest(this.conquest, line)));
    }

    @Override
    public void stopConquest(boolean serverStop) {
        if(!serverStop) {
            this.factions.setConquestDeathban(this.conquest, true);
        }

        if(this.dynamicListenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.dynamicListenerRegistered = false;
        }
        this.events.unbind();

        this.runningConquest.cancel();
        this.runningConquest = null;

        new ConquestStopEvent();
    }

    @Override
    public void togglePlayerCapzone(Player player, boolean join) {
        if(!this.isActive()) return;

        this.conquest.getCuboids().forEach((type, capzone) -> {
            if(!capzone.contains(player.getLocation())) return;

            if(join && !player.isDead()) {
                this.runningConquest.onPlayerEnterCapzone(player, type);
            } else {
                this.runningConquest.onPlayerLeaveCapzone(player, type);
            }
        });
    }

    @Override
    public void onDeath(Player player) {
        this.factions.penalizeDeath(player, this.runningConquest, this.settings.deathPenalty());
    }

    private void checkCapzone(Player player, Location from, Location to) {
        if(player.isDead()) return;

        this.conquest.getCuboids().forEach((type, capzone) -> {
            boolean fromCapzone = capzone.contains(from);
            boolean toCapzone = capzone.contains(to);

            if(!fromCapzone && toCapzone) {
                this.runningConquest.onPlayerEnterCapzone(player, type);
            } else if(fromCapzone && !toCapzone) {
                this.runningConquest.onPlayerLeaveCapzone(player, type);
            }
        });
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();

        if(from.getBlockX() == to.getBlockX()
            && from.getBlockY() == to.getBlockY()
            && from.getBlockZ() == to.getBlockZ()) return;

        this.checkCapzone(event.getPlayer(), from, to);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        this.checkCapzone(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.togglePlayerCapzone(event.getEntity(), false);
        this.factions.penalizeDeath(event.getEntity(), this.runningConquest, this.settings.deathPenalty());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.togglePlayerCapzone(event.getPlayer(), true);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.togglePlayerCapzone(event.getPlayer(), false);
    }
}
