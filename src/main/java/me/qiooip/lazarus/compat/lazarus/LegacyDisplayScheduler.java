package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.display.api.DisplayScheduler;
import me.qiooip.lazarus.utils.Tasks;

import java.util.concurrent.ThreadFactory;

public final class LegacyDisplayScheduler implements DisplayScheduler {

    @Override
    public void sync(Runnable task) {
        Tasks.sync(() -> task.run());
    }

    @Override
    public void async(Runnable task) {
        Tasks.async(() -> task.run());
    }

    @Override
    public void syncLater(Runnable task, long delayTicks) {
        Tasks.syncLater(() -> task.run(), delayTicks);
    }

    @Override
    public void asyncLater(Runnable task, long delayTicks) {
        Tasks.asyncLater(() -> task.run(), delayTicks);
    }

    @Override
    public ThreadFactory newThreadFactory(String nameFormat) {
        return Tasks.newThreadFactory(nameFormat);
    }
}
