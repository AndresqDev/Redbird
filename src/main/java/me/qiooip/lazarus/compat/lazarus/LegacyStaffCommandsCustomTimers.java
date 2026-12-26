package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffCustomTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.command.CommandSender;

public final class LegacyStaffCommandsCustomTimers implements StaffCustomTimers {

    @Override
    public void listActiveTimers(CommandSender sender) {
        TimerManager.getInstance().getCustomTimer().listActiveTimers(sender);
    }

    @Override
    public boolean cancel(CommandSender sender, String name) {
        return TimerManager.getInstance().getCustomTimer().cancel(sender, name);
    }

    @Override
    public void activate(CommandSender sender, String[] args, int duration) {
        TimerManager.getInstance().getCustomTimer().activate(sender, args, duration);
    }
}
