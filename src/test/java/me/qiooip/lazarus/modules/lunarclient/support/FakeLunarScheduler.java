package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.api.LunarTask;

import java.util.ArrayList;
import java.util.List;

public final class FakeLunarScheduler implements LunarScheduler {

    public final List<Runnable> syncTasks = new ArrayList<>();
    public final List<TimerCall> timers = new ArrayList<>();
    public final List<FakeLunarTask> tasks = new ArrayList<>();
    public long delayTicks = -1L;
    public long periodTicks = -1L;
    public Runnable asyncTask;

    @Override
    public void runSync(Runnable task) {
        this.syncTasks.add(task);
    }

    @Override
    public LunarTask runAsyncTimer(long delayTicks, long periodTicks, Runnable task) {
        this.delayTicks = delayTicks;
        this.periodTicks = periodTicks;
        this.asyncTask = task;
        FakeLunarTask lunarTask = new FakeLunarTask();
        this.tasks.add(lunarTask);
        this.timers.add(new TimerCall(delayTicks, periodTicks, task));
        return lunarTask;
    }

    public void runSyncTasks() {
        for(Runnable task : new ArrayList<>(this.syncTasks)) {
            task.run();
        }
        this.syncTasks.clear();
    }

    public void runAsync() {
        if(this.asyncTask != null) this.asyncTask.run();
    }

    public static final class TimerCall {

        public final long delayTicks;
        public final long periodTicks;
        public final Runnable task;

        private TimerCall(long delayTicks, long periodTicks, Runnable task) {
            this.delayTicks = delayTicks;
            this.periodTicks = periodTicks;
            this.task = task;
        }
    }

    public static final class FakeLunarTask implements LunarTask {

        public int cancels;

        @Override
        public void cancel() {
            this.cancels++;
        }
    }
}
