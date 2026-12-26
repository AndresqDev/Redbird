package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyTopCommandsBroadcasts implements TopCommandsBroadcasts {

    @Override
    public void sendMessage(String message, String permission) {
        Messages.sendMessage(message, permission);
    }
}
