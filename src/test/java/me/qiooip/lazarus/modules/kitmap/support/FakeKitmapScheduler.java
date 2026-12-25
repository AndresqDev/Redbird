package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapScheduler;
import me.qiooip.lazarus.modules.kitmap.api.KitmapTaskHandle;

import java.util.ArrayList;
import java.util.List;

public final class FakeKitmapScheduler implements KitmapScheduler {

    public final List<Timer> timers = new ArrayList<>();
    public final List<Runnable> asyncActions = new ArrayList<>();

    @Override
    public KitmapTaskHandle runSyncTimer(long delayTicks, long periodTicks, Runnable action) {
        Handle handle = new Handle();
        this.timers.add(new Timer(delayTicks, periodTicks, action, handle));
        return handle;
    }

    @Override
    public void runAsync(Runnable action) {
        this.asyncActions.add(action);
    }

    public Timer lastTimer() {
        return this.timers.get(this.timers.size() - 1);
    }

    public void runAllAsync() {
        List<Runnable> actions = new ArrayList<>(this.asyncActions);
        this.asyncActions.clear();
        for(Runnable action : actions) {
            action.run();
        }
    }

    public static final class Handle implements KitmapTaskHandle {

        public boolean cancelled;
        public int cancelCalls;

        @Override
        public void cancel() {
            this.cancelled = true;
            this.cancelCalls++;
        }
    }

    public static final class Timer {

        public final long delayTicks;
        public final long periodTicks;
        public final Runnable action;
        public final Handle handle;

        private Timer(long delayTicks, long periodTicks, Runnable action, Handle handle) {
            this.delayTicks = delayTicks;
            this.periodTicks = periodTicks;
            this.action = action;
            this.handle = handle;
        }
    }
}
