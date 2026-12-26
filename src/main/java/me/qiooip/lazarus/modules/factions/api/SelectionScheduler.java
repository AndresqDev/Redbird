package me.qiooip.lazarus.modules.factions.api;

public interface SelectionScheduler {

    void sync(Runnable runnable);

    void async(Runnable runnable);
}
