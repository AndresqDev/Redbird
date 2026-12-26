package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersTask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class FakeTimersExecutor implements TimersExecutor {

    public long nowMillis;
    public int shutdownCalls;
    public boolean shutdown;
    public final List<FakeTask> tasks = new ArrayList<>();
    private long sequence;

    @Override
    public TimersTask schedule(Runnable task, long delay, TimeUnit unit) {
        FakeTask fakeTask = new FakeTask(this, task, this.nowMillis + unit.toMillis(delay), -1L, this.sequence++);
        this.tasks.add(fakeTask);
        return fakeTask;
    }

    @Override
    public TimersTask scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        FakeTask fakeTask = new FakeTask(this, task, this.nowMillis + unit.toMillis(initialDelay),
            unit.toMillis(period), this.sequence++);
        this.tasks.add(fakeTask);
        return fakeTask;
    }

    @Override
    public void shutdownNow() {
        this.shutdownCalls++;
        this.shutdown = true;
        for(FakeTask task : this.tasks) {
            if(!task.done && !task.cancelled) {
                task.cancelled = true;
            }
        }
    }

    public void advance(long millis) {
        long target = this.nowMillis + millis;

        while(true) {
            FakeTask next = null;

            for(FakeTask task : this.tasks) {
                if(task.cancelled || task.done) continue;
                if(task.dueMillis > target) continue;

                if(next == null || task.dueMillis < next.dueMillis
                    || (task.dueMillis == next.dueMillis && task.sequence < next.sequence)) {
                    next = task;
                }
            }

            if(next == null) break;

            this.nowMillis = Math.max(this.nowMillis, next.dueMillis);

            if(next.periodMillis < 0L) {
                next.done = true;
            } else {
                next.dueMillis += next.periodMillis;
            }

            next.runnable.run();
        }

        this.nowMillis = target;
    }

    public int activeTaskCount() {
        int count = 0;
        for(FakeTask task : this.tasks) {
            if(!task.cancelled && !task.done) count++;
        }
        return count;
    }

    public static final class FakeTask implements TimersTask {

        private final FakeTimersExecutor executor;
        public final Runnable runnable;
        public final long periodMillis;
        public final long sequence;
        public long dueMillis;
        public boolean cancelled;
        public boolean done;

        private FakeTask(FakeTimersExecutor executor, Runnable runnable, long dueMillis, long periodMillis, long sequence) {
            this.executor = executor;
            this.runnable = runnable;
            this.dueMillis = dueMillis;
            this.periodMillis = periodMillis;
            this.sequence = sequence;
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            boolean wasActive = !this.cancelled && !this.done;
            this.cancelled = true;
            return wasActive;
        }

        @Override
        public long getDelay(TimeUnit unit) {
            if(this.cancelled || this.done) return 0L;
            long remaining = Math.max(0L, this.dueMillis - this.executor.nowMillis);
            return unit.convert(remaining, TimeUnit.MILLISECONDS);
        }
    }
}
