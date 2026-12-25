package me.qiooip.lazarus.modules.reclaim.support;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeReclaimBroadcasts implements ReclaimBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
