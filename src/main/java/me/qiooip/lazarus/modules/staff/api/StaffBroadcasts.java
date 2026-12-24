package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.entity.Player;

public interface StaffBroadcasts {

    void sendToPermitted(String message, String permission);

    void sendToPermittedWithout(Player excluded, String message, String permission);
}
