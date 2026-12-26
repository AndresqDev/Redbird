package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicBroadcasts implements DynamicBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendStaffMessage(String message) {
        this.messages.add(message);
    }
}
