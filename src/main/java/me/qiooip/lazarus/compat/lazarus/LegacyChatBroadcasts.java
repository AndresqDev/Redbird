package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chat.api.ChatBroadcasts;
import me.qiooip.lazarus.utils.Messages;

public final class LegacyChatBroadcasts implements ChatBroadcasts {

    @Override
    public void send(String message) {
        Messages.sendMessage(message);
    }
}
