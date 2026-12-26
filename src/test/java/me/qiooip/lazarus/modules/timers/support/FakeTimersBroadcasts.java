package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersBroadcasts implements TimersBroadcasts {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void send(String message) {
        this.messages.add(message);
    }
}
