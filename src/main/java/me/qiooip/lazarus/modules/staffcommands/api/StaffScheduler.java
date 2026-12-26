package me.qiooip.lazarus.modules.staffcommands.api;

public interface StaffScheduler {

    StaffTask runTimer(long delayTicks, long periodTicks, Runnable action);
}
