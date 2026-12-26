package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeSotwBroadcasts implements SotwBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void broadcast(String message) {
        this.messages.add(message);
    }
}
