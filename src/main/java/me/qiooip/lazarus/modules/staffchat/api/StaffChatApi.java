package me.qiooip.lazarus.modules.staffchat.api;

import org.bukkit.entity.Player;

public interface StaffChatApi {

    void toggleStaffChat(Player player);

    boolean isStaffChatEnabled(Player player);

    void sendStaffChat(Player player, String message);
}
