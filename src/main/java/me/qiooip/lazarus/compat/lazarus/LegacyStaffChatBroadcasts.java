package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyStaffChatBroadcasts implements StaffChatBroadcasts {

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staffchat");
    }
}
