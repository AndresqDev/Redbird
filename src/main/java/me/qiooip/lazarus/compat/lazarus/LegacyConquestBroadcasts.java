package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.conquest.api.ConquestBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyConquestBroadcasts implements ConquestBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
