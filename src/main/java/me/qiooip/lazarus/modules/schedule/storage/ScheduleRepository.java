package me.qiooip.lazarus.modules.schedule.storage;

import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;

import java.util.List;

public interface ScheduleRepository {

    List<ScheduleEntry> load();

    void save(List<ScheduleEntry> schedules);
}
