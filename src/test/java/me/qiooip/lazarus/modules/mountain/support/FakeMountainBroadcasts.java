package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.modules.mountain.api.MountainBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeMountainBroadcasts implements MountainBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
