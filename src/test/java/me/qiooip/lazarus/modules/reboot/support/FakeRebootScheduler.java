package me.qiooip.lazarus.modules.reboot.support;

import me.qiooip.lazarus.modules.reboot.api.RebootScheduler;
import me.qiooip.lazarus.modules.reboot.api.RebootTaskHandle;

import java.util.ArrayList;
import java.util.List;

public final class FakeRebootScheduler implements RebootScheduler {

    public final List<Scheduled> scheduled = new ArrayList<>();
    public final List<Runnable> syncActions = new ArrayList<>();
    public final List<DelayedAction> syncLaterActions = new ArrayList<>();

    @Override
    public RebootTaskHandle scheduleAsync(long delayTicks, long periodTicks, Runnable action) {
        Handle handle = new Handle();
        this.scheduled.add(new Scheduled(delayTicks, periodTicks, action, handle));
        return handle;
    }

    @Override
    public void runSync(Runnable action) {
        this.syncActions.add(action);
    }

    @Override
    public void runSyncLater(Runnable action, long delayTicks) {
        this.syncLaterActions.add(new DelayedAction(delayTicks, action));
    }

    public Scheduled lastScheduled() {
        return this.scheduled.get(this.scheduled.size() - 1);
    }

    public void runAsync() {
        this.lastScheduled().action.run();
    }

    public void runAllSync() {
        List<Runnable> actions = new ArrayList<>(this.syncActions);
        this.syncActions.clear();
        for(Runnable action : actions) {
            action.run();
        }
    }

    public void runAllSyncLater() {
        List<DelayedAction> actions = new ArrayList<>(this.syncLaterActions);
        this.syncLaterActions.clear();
        for(DelayedAction action : actions) {
            action.action.run();
        }
    }

    public static final class Handle implements RebootTaskHandle {

        public boolean canceled;
        public int cancelCalls;

        @Override
        public void cancel() {
            this.cancelCalls++;
            this.canceled = true;
        }
    }

    public static final class Scheduled {

        public final long delayTicks;
        public final long periodTicks;
        public final Runnable action;
        public final Handle handle;

        private Scheduled(long delayTicks, long periodTicks, Runnable action, Handle handle) {
            this.delayTicks = delayTicks;
            this.periodTicks = periodTicks;
            this.action = action;
            this.handle = handle;
        }
    }

    public static final class DelayedAction {

        public final long delayTicks;
        public final Runnable action;

        private DelayedAction(long delayTicks, Runnable action) {
            this.delayTicks = delayTicks;
            this.action = action;
        }
    }
}
