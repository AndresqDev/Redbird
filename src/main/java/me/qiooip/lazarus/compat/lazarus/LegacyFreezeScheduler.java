package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.freeze.api.FreezeScheduledTask;
import me.qiooip.lazarus.modules.freeze.api.FreezeScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyFreezeScheduler implements FreezeScheduler {

    private final Plugin plugin;

    public LegacyFreezeScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public FreezeScheduledTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, task, delayTicks,
            periodTicks);
        return bukkitTask::cancel;
    }
}
