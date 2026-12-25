package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeScheduledTask;
import me.qiooip.lazarus.modules.freeze.api.FreezeScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeFreezeScheduler implements FreezeScheduler {

    public final List<Scheduled> tasks = new ArrayList<>();

    @Override
    public FreezeScheduledTask runAsyncTimer(Runnable task, long delayTicks, long periodTicks) {
        Scheduled scheduled = new Scheduled(task, delayTicks, periodTicks);
        this.tasks.add(scheduled);
        return scheduled;
    }

    public static final class Scheduled implements FreezeScheduledTask {

        public final Runnable runnable;
        public final long delayTicks;
        public final long periodTicks;
        public int cancelCalls;
        public boolean cancelled;

        private Scheduled(Runnable runnable, long delayTicks, long periodTicks) {
            this.runnable = runnable;
            this.delayTicks = delayTicks;
            this.periodTicks = periodTicks;
        }

        @Override
        public void cancel() {
            this.cancelCalls++;
            this.cancelled = true;
        }

        public void run() {
            if(!this.cancelled) {
                this.runnable.run();
            }
        }
    }
}
