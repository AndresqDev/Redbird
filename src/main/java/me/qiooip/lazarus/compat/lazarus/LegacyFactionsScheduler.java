package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsTask;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyFactionsScheduler implements FactionsScheduler {

    @Override
    public FactionsTask asyncTimer(Runnable runnable, long delay, long period) {
        BukkitTask task = Tasks.asyncTimer(() -> runnable.run(), delay, period);
        return task::cancel;
    }

    @Override
    public void sync(Runnable runnable) {
        Tasks.sync(() -> runnable.run());
    }

    @Override
    public void async(Runnable runnable) {
        Tasks.async(() -> runnable.run());
    }
}
