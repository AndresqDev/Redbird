package me.qiooip.lazarus.modules.timers.api;

public interface TimersScheduler {

    void sync(Runnable runnable);

    void async(Runnable runnable);
}
