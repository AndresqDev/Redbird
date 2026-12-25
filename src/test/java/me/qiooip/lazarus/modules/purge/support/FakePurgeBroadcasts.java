package me.qiooip.lazarus.modules.purge.support;

import me.qiooip.lazarus.modules.purge.api.PurgeBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakePurgeBroadcasts implements PurgeBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
