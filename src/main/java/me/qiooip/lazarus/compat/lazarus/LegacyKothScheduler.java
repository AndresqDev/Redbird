package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.koth.api.KothScheduler;
import me.qiooip.lazarus.modules.koth.api.KothTask;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyKothScheduler implements KothScheduler {

    private final Plugin plugin;

    public LegacyKothScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public KothTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, task,
            delayTicks, periodTicks);
        return bukkitTask::cancel;
    }

    @Override
    public void runAsync(Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, task);
    }
}
