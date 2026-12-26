package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersLog;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersLog implements TimersLog {

    public final List<String> messages = new ArrayList<>();

    @Override
    public void log(String message) {
        this.messages.add(message);
    }
}
