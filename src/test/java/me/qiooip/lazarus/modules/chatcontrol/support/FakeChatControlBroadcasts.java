package me.qiooip.lazarus.modules.chatcontrol.support;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatControlBroadcasts implements ChatControlBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
