package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMemory;

public final class FakeStaffMemory implements StaffMemory {

    public long maxMemoryMb;
    public long allocatedMemoryMb;
    public long freeMemoryMb;
    public int maxCalls;
    public int allocatedCalls;
    public int freeCalls;

    @Override
    public long maxMemoryMb() {
        this.maxCalls++;
        return this.maxMemoryMb;
    }

    @Override
    public long allocatedMemoryMb() {
        this.allocatedCalls++;
        return this.allocatedMemoryMb;
    }

    @Override
    public long freeMemoryMb() {
        this.freeCalls++;
        return this.freeMemoryMb;
    }
}
