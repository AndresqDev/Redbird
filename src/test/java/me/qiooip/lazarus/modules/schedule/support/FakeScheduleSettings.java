package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.ScheduleSettings;

import java.time.ZoneId;
import java.time.ZoneOffset;

public final class FakeScheduleSettings implements ScheduleSettings {

    public ZoneId zoneId = ZoneOffset.UTC;
    public String dateFormat = "dd/MM/yyyy";
    public int scheduleListEventAmount = 3;
    public int dtcCoreBreaks = 5;

    @Override
    public ZoneId zoneId() {
        return this.zoneId;
    }

    @Override
    public String dateFormat() {
        return this.dateFormat;
    }

    @Override
    public int scheduleListEventAmount() {
        return this.scheduleListEventAmount;
    }

    @Override
    public int dtcCoreBreaks() {
        return this.dtcCoreBreaks;
    }
}
