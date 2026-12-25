package me.qiooip.lazarus.modules.reboot.support;

import me.qiooip.lazarus.modules.reboot.api.RebootBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeRebootBroadcasts implements RebootBroadcasts {

    public final List<String> sent = new ArrayList<>();

    @Override
    public void send(String message) {
        this.sent.add(message);
    }
}
