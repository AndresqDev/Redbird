package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.freeze.api.FreezeBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyFreezeBroadcasts implements FreezeBroadcasts {

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
