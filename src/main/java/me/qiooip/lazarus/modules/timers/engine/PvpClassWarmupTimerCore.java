package me.qiooip.lazarus.modules.timers.engine;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersPlayers;
import me.qiooip.lazarus.modules.timers.api.TimersPvpClass;
import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.modules.timers.api.TimersSettings;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class PvpClassWarmupTimerCore extends PlayerTimerCore {

    private final Table<UUID, String, TimersTask> warmups;
    private final TimersSettings settings;
    private final TimersScheduler scheduler;

    public PvpClassWarmupTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersPlayers players,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersSettings settings,
        TimersScheduler scheduler
    ) {
        super(executor, events, players, formatting, persistence, "PvpClassWarmupTimer", 0, false);
        this.warmups = HashBasedTable.create();
        this.settings = settings;
        this.scheduler = scheduler;
        this.format(TimersTimeFormat.MILLIS_TO_SECONDS);
    }

    @Override
    public void disable() {
        this.warmups.values().forEach(future -> future.cancel(true));
        this.warmups.clear();
    }

    public void activateWarmup(Player player, int delay, TimersPvpClass pvpClass) {
        this.activateWarmup(player.getUniqueId(), delay, pvpClass);
    }

    public void activateWarmup(UUID uuid, int delay, TimersPvpClass pvpClass) {
        String name = pvpClass.name();
        if(delay <= 0 || this.isWarmupActive(uuid, name)) return;

        this.warmups.put(uuid, name, this.scheduleExpiry(uuid, name, delay,
            () -> this.scheduler.sync(() -> pvpClass.activate(uuid))));
    }

    public void cancelWarmup(Player player, String pvpClassName) {
        this.cancelWarmup(player.getUniqueId(), pvpClassName);
    }

    public void cancelWarmup(UUID uuid, String pvpClassName) {
        if(!this.isWarmupActive(uuid, pvpClassName)) return;
        this.warmups.remove(uuid, pvpClassName).cancel(true);
    }

    public boolean isWarmupActive(Player player, String pvpClassName) {
        return this.isWarmupActive(player.getUniqueId(), pvpClassName);
    }

    public boolean isWarmupActive(UUID uuid, String pvpClassName) {
        return this.warmups.contains(uuid, pvpClassName);
    }

    public long getWarmupCooldown(Player player, String pvpClassName) {
        return this.getWarmupCooldown(player.getUniqueId(), pvpClassName);
    }

    public long getWarmupCooldown(UUID uuid, String pvpClassName) {
        return this.warmups.get(uuid, pvpClassName).getDelay(TimeUnit.MILLISECONDS);
    }

    public String getWarmupTimeLeft(Player player, String pvpClassName) {
        return this.formatting.formatTime(this.getWarmupCooldown(player, pvpClassName), this.format());
    }

    public String placeholder() {
        return this.settings.pvpClassWarmupPlaceholder();
    }

    public String scoreboardEntry(Player player, String pvpClassName) {
        return this.getWarmupTimeLeft(player, pvpClassName) + "s";
    }

    private TimersTask scheduleExpiry(UUID uuid, String pvpClassName, int delay, Runnable callable) {
        return this.executor.schedule(() -> {
            try {
                this.warmups.remove(uuid, pvpClassName);
                callable.run();
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
