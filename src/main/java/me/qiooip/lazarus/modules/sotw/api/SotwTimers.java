package me.qiooip.lazarus.modules.sotw.api;

public interface SotwTimers {

    boolean isActive();

    void activate(int seconds);

    void cancel();

    String dynamicTimeLeft();
}
