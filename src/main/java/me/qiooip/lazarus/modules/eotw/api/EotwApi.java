package me.qiooip.lazarus.modules.eotw.api;

import org.bukkit.command.CommandSender;

public interface EotwApi {

    boolean isActive();

    void startPreEotwTask(CommandSender sender, int delay);

    void startEotw(int delay);

    void stopEotw(CommandSender sender);
}
