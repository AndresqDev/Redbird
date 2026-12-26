package me.qiooip.lazarus.modules.staffcommands.api;

import org.bukkit.command.CommandSender;

public interface StaffCustomTimers {

    void listActiveTimers(CommandSender sender);

    boolean cancel(CommandSender sender, String name);

    void activate(CommandSender sender, String[] args, int duration);
}
