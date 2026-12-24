package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.hologram.api.Cancellable;
import me.qiooip.lazarus.modules.hologram.api.HologramScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyHologramScheduler implements HologramScheduler {

    private final Plugin plugin;

    public LegacyHologramScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void runSyncLater(Runnable runnable, long delayTicks) {
        Bukkit.getScheduler().runTaskLater(this.plugin, runnable, delayTicks);
    }

    @Override
    public Cancellable scheduleAsyncTimer(Runnable runnable, long delayTicks, long periodTicks) {
        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, runnable, delayTicks, periodTicks);
        return task::cancel;
    }

    @Override
    public void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, runnable);
    }
}
