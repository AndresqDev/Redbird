package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersExecutorFactory;

public final class LegacyTimersExecutorFactory implements TimersExecutorFactory {

    @Override
    public TimersExecutor create() {
        return new LegacyTimersExecutor();
    }
}
