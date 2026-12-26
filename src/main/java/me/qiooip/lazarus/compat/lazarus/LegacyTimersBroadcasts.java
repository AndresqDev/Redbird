package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyTimersBroadcasts implements TimersBroadcasts {

    @Override
    public void send(String message) {
        Messages.sendMessage(message);
    }
}
