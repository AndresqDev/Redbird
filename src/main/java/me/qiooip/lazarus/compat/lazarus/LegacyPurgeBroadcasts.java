package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.purge.api.PurgeBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyPurgeBroadcasts implements PurgeBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
