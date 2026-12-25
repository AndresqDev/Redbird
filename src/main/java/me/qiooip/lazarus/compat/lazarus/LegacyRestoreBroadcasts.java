package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.restore.api.RestoreBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyRestoreBroadcasts implements RestoreBroadcasts {

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
