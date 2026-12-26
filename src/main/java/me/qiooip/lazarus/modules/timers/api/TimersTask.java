package me.qiooip.lazarus.modules.timers.api;

import java.util.concurrent.TimeUnit;

public interface TimersTask {

    boolean cancel(boolean mayInterruptIfRunning);

    long getDelay(TimeUnit unit);
}
