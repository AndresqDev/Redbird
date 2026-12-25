package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.modules.koth.api.KothBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeKothBroadcasts implements KothBroadcasts {

    public final List<String> messages = new ArrayList<>();
    public final List<String> staffMessages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }

    @Override
    public void sendStaffMessage(String message) {
        this.staffMessages.add(message);
    }
}
