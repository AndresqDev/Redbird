package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dtc.api.DtcBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyDtcBroadcasts implements DtcBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
