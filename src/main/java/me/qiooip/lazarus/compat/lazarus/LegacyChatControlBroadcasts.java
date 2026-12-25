package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyChatControlBroadcasts implements ChatControlBroadcasts {

    @Override
    public void sendMessage(String message) {
        Messages.sendMessage(message);
    }
}
