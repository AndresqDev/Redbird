package me.qiooip.lazarus.modules.timers.api;

import java.util.concurrent.TimeUnit;

public interface TimersExecutor {

    TimersTask schedule(Runnable task, long delay, TimeUnit unit);

    TimersTask scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit);

    void shutdownNow();
}
