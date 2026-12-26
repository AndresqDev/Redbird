package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersScheduler implements TimersScheduler {

    public final List<Runnable> syncTasks = new ArrayList<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();

    @Override
    public void sync(Runnable runnable) {
        this.syncTasks.add(runnable);
    }

    @Override
    public void async(Runnable runnable) {
        this.asyncTasks.add(runnable);
    }

    public void runSyncAll() {
        List<Runnable> tasks = new ArrayList<>(this.syncTasks);
        this.syncTasks.clear();
        for(Runnable task : tasks) {
            task.run();
        }
    }

    public void runAsyncAll() {
        List<Runnable> tasks = new ArrayList<>(this.asyncTasks);
        this.asyncTasks.clear();
        for(Runnable task : tasks) {
            task.run();
        }
    }
}
