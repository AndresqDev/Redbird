package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.reboot.api.RebootScheduler;
import me.qiooip.lazarus.modules.reboot.api.RebootTaskHandle;
import me.qiooip.lazarus.utils.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyRebootScheduler implements RebootScheduler {

    private final Plugin plugin;

    public LegacyRebootScheduler(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public RebootTaskHandle scheduleAsync(long delayTicks, long periodTicks, Runnable action) {
        BukkitTask task = Bukkit.getScheduler().runTaskTimerAsynchronously(this.plugin, action,
            delayTicks, periodTicks);
        return task::cancel;
    }

    @Override
    public void runSync(Runnable action) {
        Tasks.sync(action::run);
    }

    @Override
    public void runSyncLater(Runnable action, long delayTicks) {
        Tasks.syncLater(action::run, delayTicks);
    }
}
