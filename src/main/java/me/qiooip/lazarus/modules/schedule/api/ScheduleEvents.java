package me.qiooip.lazarus.modules.schedule.api;

import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;

public interface ScheduleEvents {

    void fireCreate(ScheduleEntry entry);

    void fireDelete(ScheduleEntry entry);

    void fireClear();

    void bind(Runnable onScheduleChange);

    void unbind();
}
