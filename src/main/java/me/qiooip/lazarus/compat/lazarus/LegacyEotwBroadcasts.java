package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.eotw.api.EotwBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyEotwBroadcasts implements EotwBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
