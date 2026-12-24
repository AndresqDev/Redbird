package me.qiooip.lazarus.modules.schedule.api;

public interface ScheduleApi {

    void removeScheduleByName(String name);

    ScheduledEvent getNextEventSchedule();
}
