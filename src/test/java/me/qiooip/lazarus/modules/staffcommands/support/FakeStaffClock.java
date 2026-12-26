package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffClock;

public final class FakeStaffClock implements StaffClock {

    public long currentTimeMillis;
    public long startTime;
    public int currentCalls;
    public int startCalls;

    @Override
    public long currentTimeMillis() {
        this.currentCalls++;
        return this.currentTimeMillis;
    }

    @Override
    public long startTime() {
        this.startCalls++;
        return this.startTime;
    }
}
