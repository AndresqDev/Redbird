package me.qiooip.lazarus.modules.schedule.bukkit;

import me.qiooip.lazarus.modules.schedule.api.Cancellable;
import me.qiooip.lazarus.modules.schedule.api.ScheduleLog;
import me.qiooip.lazarus.modules.schedule.api.ScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.api.ScheduleSettings;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventOutcome;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleCalendar;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

public final class ScheduleTask {

    private final ScheduleService service;
    private final ScheduleSettings settings;
    private final ScheduleScheduler scheduler;
    private final ScheduledEventStarter starter;
    private final ScheduleLog log;
    private final Clock clock;
    private final Cancellable handle;

    private DayOfWeek day;
    private List<ScheduleEntry> daySchedules;

    public ScheduleTask(
        ScheduleService service,
        ScheduleSettings settings,
        ScheduleScheduler scheduler,
        ScheduledEventStarter starter,
        ScheduleLog log,
        Clock clock
    ) {
        this.service = service;
        this.settings = settings;
        this.scheduler = scheduler;
        this.starter = starter;
        this.log = log;
        this.clock = clock;

        this.day = ScheduleCalendar.now(this.clock, this.settings.zoneId()).getDayOfWeek();
        this.daySchedules = service.getSchedulesByDay(this.day);

        this.handle = this.scheduler.scheduleAsyncTimer(this::run, 0L, 20L);
    }

    public DayOfWeek getDay() {
        return this.day;
    }

    public List<ScheduleEntry> getDaySchedules() {
        return this.daySchedules;
    }

    public void cancel() {
        this.handle.cancel();
    }

    public void run() {
        LocalDateTime date = ScheduleCalendar.now(this.clock, this.settings.zoneId());
        if(date.getSecond() != 0) return;

        DayOfWeek day = date.getDayOfWeek();

        if(this.day != day) {
            this.day = day;
            this.daySchedules = this.service.getSchedulesByDay(day);
        }

        for(ScheduleEntry schedule : this.daySchedules) {
            LocalDateTime time = schedule.getTime();
            if(time.getHour() != date.getHour() || time.getMinute() != date.getMinute()) continue;

            this.scheduler.runSync(() -> this.startScheduledEvent(schedule.getName()));
        }
    }

    private void startScheduledEvent(String scheduleName) {
        this.service.cacheNextEventSchedule();

        ScheduledEventOutcome outcome = this.starter.start(scheduleName, this.settings.dtcCoreBreaks());

        if(outcome == ScheduledEventOutcome.KOTH_MAX_REACHED) {
            this.log.maxKothsReached();
        } else if(outcome == ScheduledEventOutcome.KOTH_NOT_FOUND) {
            this.service.removeScheduleByName(scheduleName);
        }
    }
}
