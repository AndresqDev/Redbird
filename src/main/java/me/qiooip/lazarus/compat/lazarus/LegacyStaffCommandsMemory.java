package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffMemory;

public final class LegacyStaffCommandsMemory implements StaffMemory {

    @Override
    public long maxMemoryMb() {
        return Runtime.getRuntime().maxMemory() / 1024 / 1024;
    }

    @Override
    public long allocatedMemoryMb() {
        return Runtime.getRuntime().totalMemory() / 1024 / 1024;
    }

    @Override
    public long freeMemoryMb() {
        return Runtime.getRuntime().freeMemory() / 1024 / 1024;
    }
}
