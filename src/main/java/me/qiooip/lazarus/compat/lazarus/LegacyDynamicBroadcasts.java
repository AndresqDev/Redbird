package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyDynamicBroadcasts implements DynamicBroadcasts {

    @Override
    public void sendStaffMessage(String message) {
        Messages.sendMessage(message, "lazarus.staff");
    }
}
