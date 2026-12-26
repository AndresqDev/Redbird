package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatBroadcasts implements ChatBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void send(String message) {
        this.messages.add(message);
    }
}
