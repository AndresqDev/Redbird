package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;

public final class FakeTimersFormatting implements TimersFormatting {

    @Override
    public String formatTime(long millis, TimersTimeFormat format) {
        return format.name() + "@" + millis;
    }

    @Override
    public String translateColors(String text) {
        return text.replace('&', '§');
    }
}
