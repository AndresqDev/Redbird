package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.modules.restore.api.RestoreBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeRestoreBroadcasts implements RestoreBroadcasts {

    public final List<String> staffMessages = new ArrayList<>();

    @Override
    public void sendStaffMessage(String message) {
        this.staffMessages.add(message);
    }
}
