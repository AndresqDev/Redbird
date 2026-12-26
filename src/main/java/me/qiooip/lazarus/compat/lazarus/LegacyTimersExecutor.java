package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.utils.Tasks;

import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class LegacyTimersExecutor implements TimersExecutor {

    private final ScheduledThreadPoolExecutor executor;

    public LegacyTimersExecutor() {
        this.executor = new ScheduledThreadPoolExecutor(1, Tasks.newThreadFactory("Timer Thread - %d"));
        this.executor.setRemoveOnCancelPolicy(true);
    }

    public ScheduledThreadPoolExecutor executor() {
        return this.executor;
    }

    @Override
    public TimersTask schedule(Runnable task, long delay, TimeUnit unit) {
        return new LegacyTimersTask(this.executor.schedule(task, delay, unit));
    }

    @Override
    public TimersTask scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        return new LegacyTimersTask(this.executor.scheduleAtFixedRate(task, initialDelay, period, unit));
    }

    @Override
    public void shutdownNow() {
        this.executor.shutdownNow();
    }

    private static final class LegacyTimersTask implements TimersTask {

        private final ScheduledFuture<?> future;

        private LegacyTimersTask(ScheduledFuture<?> future) {
            this.future = future;
        }

        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return this.future.cancel(mayInterruptIfRunning);
        }

        @Override
        public long getDelay(TimeUnit unit) {
            return this.future.getDelay(unit);
        }
    }
}
