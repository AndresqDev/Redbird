package me.qiooip.lazarus.modules.economy.api;

public interface SignShopScheduler {

    Cancellable schedule(Runnable runnable, long delayTicks);
}
