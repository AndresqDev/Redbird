package me.qiooip.lazarus.modules.lunarclient.api;

public interface LunarScheduler {

    void runSync(Runnable task);

    LunarTask runAsyncTimer(long delayTicks, long periodTicks, Runnable task);
}
