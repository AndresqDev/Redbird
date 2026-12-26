package me.qiooip.lazarus.modules.timers.api;

import java.util.UUID;

public interface TimersEvents {

    boolean activate(UUID uuid, String timerName, int delay);

    void cancel(UUID uuid, String timerName);

    void expire(UUID uuid, String timerName);
}
