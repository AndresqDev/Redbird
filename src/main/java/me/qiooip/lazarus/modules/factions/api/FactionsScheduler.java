package me.qiooip.lazarus.modules.factions.api;

public interface FactionsScheduler {

    FactionsTask asyncTimer(Runnable runnable, long delay, long period);

    void sync(Runnable runnable);

    void async(Runnable runnable);
}
