package me.qiooip.lazarus.modules.staffcommands.api;

public interface StaffMemory {

    long maxMemoryMb();

    long allocatedMemoryMb();

    long freeMemoryMb();
}
