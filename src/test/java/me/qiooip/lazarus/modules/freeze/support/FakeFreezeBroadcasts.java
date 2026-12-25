package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeFreezeBroadcasts implements FreezeBroadcasts {

    public final List<String> staffMessages = new ArrayList<>();
    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendStaffMessage(String message) {
        this.staffMessages.add(message);
    }

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
