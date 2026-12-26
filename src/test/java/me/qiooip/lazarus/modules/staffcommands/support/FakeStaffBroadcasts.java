package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffBroadcasts implements StaffBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendMessage(String message) {
        this.messages.add(message);
    }
}
