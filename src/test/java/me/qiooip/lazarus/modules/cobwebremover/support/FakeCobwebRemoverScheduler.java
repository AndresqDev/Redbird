package me.qiooip.lazarus.modules.cobwebremover.support;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverTask;

import java.util.ArrayList;
import java.util.List;

public final class FakeCobwebRemoverScheduler implements CobwebRemoverScheduler {

    public final FakeCobwebRemoverTask task = new FakeCobwebRemoverTask();
    public final List<Runnable> syncTasks = new ArrayList<>();
    public Runnable asyncTask;
    public long asyncDelay = -1;
    public long asyncPeriod = -1;
    public int asyncCalls;

    @Override
    public CobwebRemoverTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        this.asyncTask = task;
        this.asyncDelay = delayTicks;
        this.asyncPeriod = periodTicks;
        this.asyncCalls++;
        return this.task;
    }

    @Override
    public void sync(Runnable task) {
        this.syncTasks.add(task);
    }

    public void tick() {
        this.asyncTask.run();
    }

    public void runSync() {
        List<Runnable> pending = new ArrayList<>(this.syncTasks);
        this.syncTasks.clear();
        for(Runnable task : pending) {
            task.run();
        }
    }
}
