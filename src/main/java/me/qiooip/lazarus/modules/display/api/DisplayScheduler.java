package me.qiooip.lazarus.modules.display.api;

import java.util.concurrent.ThreadFactory;

public interface DisplayScheduler {

    void sync(Runnable task);

    void async(Runnable task);

    void syncLater(Runnable task, long delayTicks);

    void asyncLater(Runnable task, long delayTicks);

    ThreadFactory newThreadFactory(String nameFormat);
}
