package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverTask;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyCobwebRemoverScheduler implements CobwebRemoverScheduler {

    private final Plugin plugin;

    public LegacyCobwebRemoverScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public CobwebRemoverTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, task,
            delayTicks, periodTicks);
        return bukkitTask::cancel;
    }

    @Override
    public void sync(Runnable task) {
        Tasks.sync(task::run);
    }
}
