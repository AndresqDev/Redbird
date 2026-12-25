package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyKothBroadcasts implements KothBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
