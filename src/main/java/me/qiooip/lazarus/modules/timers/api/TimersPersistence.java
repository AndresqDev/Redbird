package me.qiooip.lazarus.modules.timers.api;

public interface TimersPersistence {

    TimersFile file();

    void reset();
}
