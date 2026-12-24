package me.qiooip.lazarus.modules.hologram.api;

public interface HologramScheduler {

    void runSyncLater(Runnable runnable, long delayTicks);

    Cancellable scheduleAsyncTimer(Runnable runnable, long delayTicks, long periodTicks);

    void runAsync(Runnable runnable);
}
