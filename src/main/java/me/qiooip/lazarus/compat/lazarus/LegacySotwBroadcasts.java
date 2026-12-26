package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacySotwBroadcasts implements SotwBroadcasts {

    @Override
    public void broadcast(String message) {
        Messages.sendMessage(message);
    }
}
