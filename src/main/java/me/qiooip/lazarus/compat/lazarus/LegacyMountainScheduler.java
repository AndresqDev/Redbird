package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.mountain.api.MountainScheduler;
import me.qiooip.lazarus.modules.mountain.api.MountainTask;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyMountainScheduler implements MountainScheduler {

    private final Plugin plugin;

    public LegacyMountainScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public MountainTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, task, delayTicks, periodTicks);
        return bukkitTask::cancel;
    }

    @Override
    public void runSync(Runnable task) {
        Bukkit.getScheduler().runTask(this.plugin, task);
    }
}
