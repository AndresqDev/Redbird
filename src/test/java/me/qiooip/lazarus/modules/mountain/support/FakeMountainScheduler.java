package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.modules.mountain.api.MountainScheduler;
import me.qiooip.lazarus.modules.mountain.api.MountainTask;

import java.util.ArrayList;
import java.util.List;

public final class FakeMountainScheduler implements MountainScheduler {

    public Runnable asyncTask;
    public long delayTicks = -1L;
    public long periodTicks = -1L;
    public int cancelCalls;
    public RuntimeException timerFailure;
    public final List<Runnable> syncTasks = new ArrayList<>();

    @Override
    public MountainTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        if(this.timerFailure != null) {
            throw this.timerFailure;
        }
        this.asyncTask = task;
        this.delayTicks = delayTicks;
        this.periodTicks = periodTicks;
        return () -> this.cancelCalls++;
    }

    @Override
    public void runSync(Runnable task) {
        this.syncTasks.add(task);
    }

    public void runAsync() {
        this.asyncTask.run();
    }

    public void runAllSync() {
        while(!this.syncTasks.isEmpty()) {
            this.syncTasks.remove(0).run();
        }
    }
}
