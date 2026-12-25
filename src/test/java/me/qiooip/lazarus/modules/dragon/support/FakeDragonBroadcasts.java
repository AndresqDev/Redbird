package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.modules.dragon.api.DragonBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeDragonBroadcasts implements DragonBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
