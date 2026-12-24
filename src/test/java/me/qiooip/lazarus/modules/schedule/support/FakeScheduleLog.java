package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.ScheduleLog;

public final class FakeScheduleLog implements ScheduleLog {

    public int maxKothsReachedCalls;

    @Override
    public void maxKothsReached() {
        this.maxKothsReachedCalls++;
    }
}
