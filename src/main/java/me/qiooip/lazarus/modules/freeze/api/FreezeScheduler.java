package me.qiooip.lazarus.modules.freeze.api;

public interface FreezeScheduler {

    FreezeScheduledTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks);
}
