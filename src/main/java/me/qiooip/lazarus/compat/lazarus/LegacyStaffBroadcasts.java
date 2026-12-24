package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staff.api.StaffBroadcasts;
import me.qiooip.lazarus.utils.Messages;
import org.bukkit.entity.Player;

public final class LegacyStaffBroadcasts implements StaffBroadcasts {

    @Override
    public void sendToPermitted(String message, String permission) {
        Messages.sendMessage(message, permission);
    }

    @Override
    public void sendToPermittedWithout(Player excluded, String message, String permission) {
        Messages.sendMessageWithoutPlayer(excluded, message, permission);
    }
}
