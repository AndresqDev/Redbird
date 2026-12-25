package me.qiooip.lazarus.modules.rankannouncer.support;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerScheduler;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerTask;

import java.util.ArrayList;
import java.util.List;

public final class FakeRankAnnouncerScheduler implements RankAnnouncerScheduler {

    public final List<Delayed> later = new ArrayList<>();
    public final List<Timer> timers = new ArrayList<>();

    @Override
    public RankAnnouncerTask scheduleLater(long delayTicks, Runnable action) {
        Handle handle = new Handle();
        this.later.add(new Delayed(delayTicks, action, handle));
        return handle;
    }

    @Override
    public RankAnnouncerTask scheduleAsyncTimer(long delayTicks, long periodTicks,
                                                Runnable action) {
        Handle handle = new Handle();
        this.timers.add(new Timer(delayTicks, periodTicks, action, handle));
        return handle;
    }

    public void runLater() {
        for(Delayed delayed : new ArrayList<>(this.later)) {
            delayed.action.run();
        }
    }

    public static final class Handle implements RankAnnouncerTask {

        public boolean cancelled;
        public int cancelCalls;

        @Override
        public void cancel() {
            this.cancelled = true;
            this.cancelCalls++;
        }
    }

    public static final class Delayed {

        public final long delayTicks;
        public final Runnable action;
        public final Handle handle;

        private Delayed(long delayTicks, Runnable action, Handle handle) {
            this.delayTicks = delayTicks;
            this.action = action;
            this.handle = handle;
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
