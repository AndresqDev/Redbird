package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyReclaimBroadcasts implements ReclaimBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
