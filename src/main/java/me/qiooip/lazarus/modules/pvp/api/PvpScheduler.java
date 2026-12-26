package me.qiooip.lazarus.modules.pvp.api;

public interface PvpScheduler {

    void sync(Runnable task);

    PvpTask runSyncTimer(Runnable task, long delay, long period);
}
