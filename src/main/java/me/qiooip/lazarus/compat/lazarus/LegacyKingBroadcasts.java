package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.king.api.KingBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyKingBroadcasts implements KingBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
