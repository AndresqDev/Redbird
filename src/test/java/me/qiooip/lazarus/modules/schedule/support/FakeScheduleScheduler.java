package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.Cancellable;
import me.qiooip.lazarus.modules.schedule.api.ScheduleScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeScheduleScheduler implements ScheduleScheduler {

    public Runnable timerTask;
    public long delayTicks = -1L;
    public long periodTicks = -1L;
    public int timerSchedules;
    public int cancelCalls;
    public final List<Runnable> syncTasks = new ArrayList<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();

    @Override
    public Cancellable scheduleAsyncTimer(Runnable runnable, long delayTicks, long periodTicks) {
        this.timerSchedules++;
        this.timerTask = runnable;
        this.delayTicks = delayTicks;
        this.periodTicks = periodTicks;
        return () -> this.cancelCalls++;
    }

    @Override
    public void runSync(Runnable runnable) {
        this.syncTasks.add(runnable);
    }

    @Override
    public void runAsync(Runnable runnable) {
        this.asyncTasks.add(runnable);
    }

    public void runTimer() {
        this.timerTask.run();
    }

    public void runAllSync() {
        while(!this.syncTasks.isEmpty()) {
            this.syncTasks.remove(0).run();
        }
    }

    public void runAllAsync() {
        while(!this.asyncTasks.isEmpty()) {
            this.asyncTasks.remove(0).run();
        }
    }

    public void runNextAsync() {
        this.asyncTasks.remove(0).run();
    }
}
