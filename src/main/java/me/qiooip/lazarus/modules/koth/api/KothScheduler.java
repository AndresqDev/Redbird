package me.qiooip.lazarus.modules.koth.api;

public interface KothScheduler {

    KothTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks);

    void runAsync(Runnable task);
}
