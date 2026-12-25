package me.qiooip.lazarus.modules.dtc.bukkit;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.api.DtcEvents;
import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;
import me.qiooip.lazarus.modules.dtc.api.DtcRewards;
import me.qiooip.lazarus.modules.dtc.api.DtcSettings;
import me.qiooip.lazarus.modules.dtc.storage.DtcRepository;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.time.Clock;
import java.util.Objects;

public final class DtcService implements DtcApi, Listener {

    private final DtcRepository repository;
    private final DtcSettings settings;
    private final DtcMessages messages;
    private final DtcBroadcasts broadcasts;
    private final DtcLocationFormatter locationFormatter;
    private final DtcEvents events;
    private final DtcRewards rewards;
    private final ListenerRegistrar listenerRegistrar;
    private final Clock clock;

    private DtcData dtcData;
    private boolean rewardsListenerBound;
    private boolean started;
    private boolean active;

    public DtcService(
        DtcRepository repository,
        DtcSettings settings,
        DtcMessages messages,
        DtcBroadcasts broadcasts,
        DtcLocationFormatter locationFormatter,
        DtcEvents events,
        DtcRewards rewards,
        ListenerRegistrar listenerRegistrar,
        Clock clock
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.locationFormatter = Objects.requireNonNull(locationFormatter, "locationFormatter");
        this.events = Objects.requireNonNull(events, "events");
        this.rewards = Objects.requireNonNull(rewards, "rewards");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void start() {
        this.dtcData = this.repository.load();
        this.events.bindDestroyedListener(this::rewardDestroyer);
        this.rewardsListenerBound = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started) {
                this.saveDtc();

                if(this.active) {
                    this.stopDtc(null);
                }
            }
        } finally {
            if(this.rewardsListenerBound) {
                this.events.unbindDestroyedListener();
                this.rewardsListenerBound = false;
            }
            this.started = false;
        }
    }

    private void saveDtc() {
        if(this.dtcData == null) return;

        this.repository.save(this.dtcData);
    }

    @Override
    public DtcData getDtcData() {
        return this.dtcData;
    }

    @Override
    public boolean isActive() {
        return this.active;
    }

    @Override
    public int getBreaksLeft() {
        return this.dtcData.getBreaksLeft();
    }

    @Override
    public void startDtc(CommandSender sender, int breaks) {
        if(this.dtcData.getLocation() == null) {
            sender.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.START_NOT_SETUP));
            return;
        }

        this.listenerRegistrar.register(this);
        this.active = true;

        this.dtcData.getLocation().getBlock().setType(Material.OBSIDIAN);
        this.dtcData.setBreaksLeft(breaks);
        this.dtcData.setStartTime(this.clock.millis());

        this.events.fireStart(this.dtcData);

        String location = this.locationFormatter.formatLocation(this.dtcData.getLocation());
        String amount = String.valueOf(breaks);

        this.messages.startStarted().forEach(line -> this.broadcasts.sendMessage(
            line.replace("<location>", location).replace("<amount>", amount)));
    }

    @Override
    public void stopDtc(Player winner) {
        this.active = false;
        this.dtcData.getLocation().getBlock().setType(Material.AIR);
        this.listenerRegistrar.unregister(this);

        if(winner == null) {
            this.events.fireStop(this.dtcData);
        } else {
            this.events.fireDestroyed(this.dtcData, winner);
        }
    }

    private void handleWin(Player winner) {
        winner.getWorld().playSound(this.dtcData.getLocation(), Sound.WITHER_DEATH, 1.0f, 1.0f);
        long duration = this.clock.millis() - this.dtcData.getStartTime();

        this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.DESTROYED)
            .replace("<player>", winner.getName())
            .replace("<time>", this.locationFormatter.formatDurationWords(duration)));

        this.stopDtc(winner);
    }

    private void rewardDestroyer(Player winner) {
        this.rewards.rewardDtcDestroy(winner);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!event.getBlock().getLocation().equals(this.dtcData.getLocation())) return;

        event.setCancelled(true);

        int breaksLeft = this.dtcData.getBreaksLeft() - 1;
        this.dtcData.setBreaksLeft(breaksLeft);

        if(breaksLeft <= 0) {
            this.handleWin(event.getPlayer());
            return;
        }

        int breakMessageInterval = this.settings.breakMessageInterval();

        if(breakMessageInterval != 0 && breaksLeft % breakMessageInterval == 0) {
            this.broadcasts.sendMessage(this.messages.prefix() + this.messages.message(DtcMessage.HEALTH_MESSAGE)
                .replace("<amount>", String.valueOf(breaksLeft)));
        }
    }
}
