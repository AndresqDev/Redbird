package me.qiooip.lazarus.modules.purge.api;

public interface PurgeTimers {

    boolean isPurgeActive();

    boolean isPreTaskOrActive();

    void activateInitialDelay(int delay, int purgeDuration);

    void activatePurge(int delay);

    void cancel();
}
