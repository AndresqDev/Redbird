package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsTask;

import java.util.ArrayList;
import java.util.List;

public final class RecordingFactionsScheduler implements FactionsScheduler {

    public final List<TimerCall> timers = new ArrayList<>();
    public final List<Runnable> syncTasks = new ArrayList<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();

    @Override
    public FactionsTask asyncTimer(Runnable runnable, long delay, long period) {
        FakeTask task = new FakeTask(runnable);
        this.timers.add(new TimerCall(runnable, delay, period, task));
        return task;
    }

    @Override
    public void sync(Runnable runnable) {
        this.syncTasks.add(runnable);
    }

    @Override
    public void async(Runnable runnable) {
        this.asyncTasks.add(runnable);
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

    public static final class TimerCall {

        public final Runnable runnable;
        public final long delay;
        public final long period;
        public final FakeTask task;

        private TimerCall(Runnable runnable, long delay, long period, FakeTask task) {
            this.runnable = runnable;
            this.delay = delay;
            this.period = period;
            this.task = task;
        }
    }

    public static final class FakeTask implements FactionsTask {

        public final Runnable runnable;
        public boolean cancelled;

        private FakeTask(Runnable runnable) {
            this.runnable = runnable;
        }

        @Override
        public void cancel() {
            this.cancelled = true;
        }
    }
}
