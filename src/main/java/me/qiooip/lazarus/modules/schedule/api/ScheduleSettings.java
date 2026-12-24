package me.qiooip.lazarus.modules.schedule.api;

import java.time.ZoneId;

public interface ScheduleSettings {

    ZoneId zoneId();

    String dateFormat();

    int scheduleListEventAmount();

    int dtcCoreBreaks();
}
