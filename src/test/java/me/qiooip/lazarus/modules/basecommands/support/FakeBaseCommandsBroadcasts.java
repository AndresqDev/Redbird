package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeBaseCommandsBroadcasts implements BaseCommandsBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
