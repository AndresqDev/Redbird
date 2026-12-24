package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.schedule.api.Cancellable;
import me.qiooip.lazarus.modules.schedule.api.ScheduleScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyScheduleScheduler implements ScheduleScheduler {

    private final Plugin plugin;

    public LegacyScheduleScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public Cancellable scheduleAsyncTimer(Runnable runnable, long delayTicks, long periodTicks) {
        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, runnable, delayTicks, periodTicks);
        return task::cancel;
    }

    @Override
    public void runSync(Runnable runnable) {
        Bukkit.getScheduler().runTask(this.plugin, runnable);
    }

    @Override
    public void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, runnable);
    }
}
