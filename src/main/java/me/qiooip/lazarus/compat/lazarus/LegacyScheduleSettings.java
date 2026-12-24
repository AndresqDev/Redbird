package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.schedule.api.ScheduleSettings;

import java.time.ZoneId;

public final class LegacyScheduleSettings implements ScheduleSettings {

    @Override
    public ZoneId zoneId() {
        return Config.TIMEZONE.toZoneId();
    }

    @Override
    public String dateFormat() {
        return Config.DATE_FORMAT;
    }

    @Override
    public int scheduleListEventAmount() {
        return Config.SCHEDULE_LIST_EVENT_AMOUNT;
    }

    @Override
    public int dtcCoreBreaks() {
        return Config.DTC_CORE_BREAKS;
    }
}
