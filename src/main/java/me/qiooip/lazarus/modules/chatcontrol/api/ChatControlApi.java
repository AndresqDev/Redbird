package me.qiooip.lazarus.modules.chatcontrol.api;

import org.bukkit.command.CommandSender;

public interface ChatControlApi {

    void toggleChat(CommandSender sender);

    void setDelay(CommandSender sender, String time);

    void toggleFoundOreMessages(CommandSender sender);

    void clearChat(CommandSender sender);

    boolean isShowFoundOre();
}
