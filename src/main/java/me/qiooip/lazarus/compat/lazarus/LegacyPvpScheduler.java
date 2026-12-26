package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.pvp.api.PvpScheduler;
import me.qiooip.lazarus.modules.pvp.api.PvpTask;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyPvpScheduler implements PvpScheduler {

    @Override
    public void sync(Runnable task) {
        Bukkit.getScheduler().runTask(Lazarus.getInstance(), task);
    }

    @Override
    public PvpTask runSyncTimer(Runnable task, long delay, long period) {
        BukkitTask scheduled = Bukkit.getScheduler().runTaskTimer(Lazarus.getInstance(), task, delay, period);
        return scheduled::cancel;
    }
}
