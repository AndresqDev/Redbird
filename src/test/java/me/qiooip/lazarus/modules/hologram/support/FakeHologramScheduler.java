package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.Cancellable;
import me.qiooip.lazarus.modules.hologram.api.HologramScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeHologramScheduler implements HologramScheduler {

    public final List<Runnable> syncLaterTasks = new ArrayList<>();
    public final List<Long> syncLaterDelays = new ArrayList<>();
    public Runnable timerTask;
    public long timerDelay = -1L;
    public long timerPeriod = -1L;
    public int timerSchedules;
    public int cancelCalls;
    public final List<Runnable> asyncTasks = new ArrayList<>();

    @Override
    public void runSyncLater(Runnable runnable, long delayTicks) {
        this.syncLaterTasks.add(runnable);
        this.syncLaterDelays.add(delayTicks);
    }

    @Override
    public Cancellable scheduleAsyncTimer(Runnable runnable, long delayTicks, long periodTicks) {
        this.timerSchedules++;
        this.timerTask = runnable;
        this.timerDelay = delayTicks;
        this.timerPeriod = periodTicks;
        return () -> this.cancelCalls++;
    }

    @Override
    public void runAsync(Runnable runnable) {
        this.asyncTasks.add(runnable);
    }

    public void runAllSyncLater() {
        while(!this.syncLaterTasks.isEmpty()) {
            this.syncLaterTasks.remove(0).run();
        }
    }

    public void runNextSyncLater() {
        this.syncLaterTasks.remove(0).run();
    }

    public void runAllAsync() {
        while(!this.asyncTasks.isEmpty()) {
            this.asyncTasks.remove(0).run();
        }
    }

    public void runNextAsync() {
        this.asyncTasks.remove(0).run();
    }

    public void runTimer() {
        this.timerTask.run();
    }
}
