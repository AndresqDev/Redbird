package me.qiooip.lazarus.modules.kitmap.api;

public interface KitmapScheduler {

    KitmapTaskHandle runSyncTimer(long delayTicks, long periodTicks, Runnable action);

    void runAsync(Runnable action);
}
