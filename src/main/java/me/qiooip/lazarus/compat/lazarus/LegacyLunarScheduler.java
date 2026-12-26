package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.lunarclient.api.LunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.api.LunarTask;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyLunarScheduler implements LunarScheduler {

    @Override
    public void runSync(Runnable task) {
        Tasks.sync(task::run);
    }

    @Override
    public LunarTask runAsyncTimer(long delayTicks, long periodTicks, Runnable task) {
        BukkitTask bukkitTask = new BukkitRunnable() {
            @Override
            public void run() {
                task.run();
            }
        }.runTaskTimerAsynchronously(Lazarus.getInstance(), delayTicks, periodTicks);

        return bukkitTask::cancel;
    }
}
