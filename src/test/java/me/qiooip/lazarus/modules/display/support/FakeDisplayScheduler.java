package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayScheduler;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadFactory;

public final class FakeDisplayScheduler implements DisplayScheduler {

    public final List<Runnable> syncTasks = new ArrayList<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();
    public final List<DelayedTask> delayedTasks = new ArrayList<>();
    public final List<String> threadFactoryFormats = new ArrayList<>();

    @Override
    public void sync(Runnable task) {
        this.syncTasks.add(task);
    }

    @Override
    public void async(Runnable task) {
        this.asyncTasks.add(task);
    }

    @Override
    public void syncLater(Runnable task, long delayTicks) {
        this.delayedTasks.add(new DelayedTask(task, delayTicks));
    }

    @Override
    public void asyncLater(Runnable task, long delayTicks) {
        this.delayedTasks.add(new DelayedTask(task, delayTicks));
    }

    @Override
    public ThreadFactory newThreadFactory(String nameFormat) {
        this.threadFactoryFormats.add(nameFormat);
        return runnable -> new Thread(runnable, nameFormat.replace("%d", "0")) {
            @Override
            public synchronized void start() {
            }
        };
    }

    public void runSync() {
        List<Runnable> tasks = new ArrayList<>(this.syncTasks);
        this.syncTasks.clear();

        for(Runnable task : tasks) {
            task.run();
        }
    }

    public void runAsync() {
        List<Runnable> tasks = new ArrayList<>(this.asyncTasks);
        this.asyncTasks.clear();

        for(Runnable task : tasks) {
            task.run();
        }
    }

    public void runDelayed() {
        List<DelayedTask> tasks = new ArrayList<>(this.delayedTasks);
        this.delayedTasks.clear();

        for(DelayedTask task : tasks) {
            task.runnable.run();
        }
    }

    public static final class DelayedTask {

        public final Runnable runnable;
        public final long delayTicks;

        private DelayedTask(Runnable runnable, long delayTicks) {
            this.runnable = runnable;
            this.delayTicks = delayTicks;
        }
    }
}
