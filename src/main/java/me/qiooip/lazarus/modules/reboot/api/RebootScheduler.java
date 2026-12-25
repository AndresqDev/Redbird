package me.qiooip.lazarus.modules.reboot.api;

public interface RebootScheduler {

    RebootTaskHandle scheduleAsync(long delayTicks, long periodTicks, Runnable action);

    void runSync(Runnable action);

    void runSyncLater(Runnable action, long delayTicks);
}
