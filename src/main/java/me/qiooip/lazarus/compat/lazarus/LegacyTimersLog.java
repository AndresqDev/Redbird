package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.timers.api.TimersLog;

public final class LegacyTimersLog implements TimersLog {

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }
}
