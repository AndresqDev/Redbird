package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyDragonBroadcasts implements DragonBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
