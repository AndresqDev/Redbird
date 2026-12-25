package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.mountain.api.MountainBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyMountainBroadcasts implements MountainBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
