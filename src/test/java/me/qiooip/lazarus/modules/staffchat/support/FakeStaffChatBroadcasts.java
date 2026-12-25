package me.qiooip.lazarus.modules.staffchat.support;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffChatBroadcasts implements StaffChatBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void sendStaffMessage(String message) {
        this.messages.add(message);
    }
}
