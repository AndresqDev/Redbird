package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.modules.koth.api.KothScheduler;
import me.qiooip.lazarus.modules.koth.api.KothTask;

import java.util.ArrayList;
import java.util.List;

public final class FakeKothScheduler implements KothScheduler {

    public Runnable timerTask;
    public long delayTicks;
    public long periodTicks;
    public int timerCalls;
    public FakeTask task = new FakeTask();
    public RuntimeException timerFailure;
    public final List<Runnable> asyncTasks = new ArrayList<>();

    @Override
    public KothTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        this.timerCalls++;
        if(this.timerFailure != null) {
            throw this.timerFailure;
        }
        this.timerTask = task;
        this.delayTicks = delayTicks;
        this.periodTicks = periodTicks;
        this.task = new FakeTask();
        return this.task;
    }

    @Override
    public void runAsync(Runnable task) {
        this.asyncTasks.add(task);
    }

    public void runTimer() {
        if(this.timerTask != null) {
            this.timerTask.run();
        }
    }

    public void runAllAsync() {
        while(!this.asyncTasks.isEmpty()) {
            this.asyncTasks.remove(0).run();
        }
    }

    public static final class FakeTask implements KothTask {

        public int cancelCalls;

        @Override
        public void cancel() {
            this.cancelCalls++;
        }
    }
}
