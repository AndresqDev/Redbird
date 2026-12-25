package me.qiooip.lazarus.modules.cobwebremover.api;

public interface CobwebRemoverScheduler {

    CobwebRemoverTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks);

    void sync(Runnable task);
}
