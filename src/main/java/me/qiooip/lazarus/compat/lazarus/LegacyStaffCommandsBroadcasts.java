package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyStaffCommandsBroadcasts implements StaffBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
