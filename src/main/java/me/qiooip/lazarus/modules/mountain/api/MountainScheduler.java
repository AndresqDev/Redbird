package me.qiooip.lazarus.modules.mountain.api;

public interface MountainScheduler {

    MountainTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks);

    void runSync(Runnable task);
}
