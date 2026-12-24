package me.qiooip.lazarus.modules.schedule.api;

public interface ScheduleScheduler {

    Cancellable scheduleAsyncTimer(Runnable runnable, long delayTicks, long periodTicks);

    void runSync(Runnable runnable);

    void runAsync(Runnable runnable);
}
