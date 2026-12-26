package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffScheduler;
import me.qiooip.lazarus.modules.staffcommands.api.StaffTask;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffScheduler implements StaffScheduler {

    public final List<Schedule> schedules = new ArrayList<>();

    @Override
    public StaffTask runTimer(long delayTicks, long periodTicks, Runnable action) {
        Schedule schedule = new Schedule(delayTicks, periodTicks, action);
        this.schedules.add(schedule);
        return schedule;
    }

    public void runTick() {
        for(Schedule schedule : new ArrayList<>(this.schedules)) {
            if(!schedule.cancelled) {
                schedule.action.run();
            }
        }
    }

    public static final class Schedule implements StaffTask {

        public final long delayTicks;
        public final long periodTicks;
        public final Runnable action;
        public boolean cancelled;

        private Schedule(long delayTicks, long periodTicks, Runnable action) {
            this.delayTicks = delayTicks;
            this.periodTicks = periodTicks;
            this.action = action;
        }

        @Override
        public void cancel() {
            this.cancelled = true;
        }
    }
}
