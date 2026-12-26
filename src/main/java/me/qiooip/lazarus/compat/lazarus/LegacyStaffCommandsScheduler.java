package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.staffcommands.api.StaffScheduler;
import me.qiooip.lazarus.modules.staffcommands.api.StaffTask;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

public final class LegacyStaffCommandsScheduler implements StaffScheduler {

    @Override
    public StaffTask runTimer(long delayTicks, long periodTicks, Runnable action) {
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(Lazarus.getInstance(), action, delayTicks, periodTicks);
        return task::cancel;
    }
}
