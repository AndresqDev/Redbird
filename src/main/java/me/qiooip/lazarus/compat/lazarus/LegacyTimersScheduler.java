package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyTimersScheduler implements TimersScheduler {

    @Override
    public void sync(Runnable runnable) {
        Tasks.sync(runnable::run);
    }

    @Override
    public void async(Runnable runnable) {
        Tasks.async(runnable::run);
    }
}
