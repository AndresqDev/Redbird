package me.qiooip.lazarus.modules.schedule.bukkit;

import me.qiooip.lazarus.modules.schedule.api.ScheduledEventOutcome;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleEvents;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleLog;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleMessages;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleRepository;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleSettings;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.support.MutableClock;
import me.qiooip.lazarus.modules.schedule.support.ScheduleTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleTaskTest {

    private FakeScheduleRepository repository;
    private FakeScheduleSettings settings;
    private FakeScheduleMessages messages;
    private FakeScheduleEvents events;
    private FakeScheduledEventStarter starter;
    private FakeScheduleScheduler scheduler;
    private FakeScheduleLog log;
    private MutableClock clock;
    private ScheduleService service;

    @BeforeEach
    void setUp() {
        this.repository = new FakeScheduleRepository();
        this.settings = ScheduleTestSupport.settings();
        this.messages = ScheduleTestSupport.messages();
        this.events = new FakeScheduleEvents();
        this.starter = new FakeScheduledEventStarter();
        this.scheduler = new FakeScheduleScheduler();
        this.log = new FakeScheduleLog();
        this.clock = new MutableClock(ScheduleTestSupport.NOW);
    }

    private ScheduleService startService() {
        this.service = new ScheduleService(this.repository, this.settings, this.messages, this.events,
            this.starter, this.scheduler, this.log, this.clock);
        this.service.start();
        this.events.bind(this.service::cacheNextEventSchedule);
        return this.service;
    }

    private void loadEntry(String name, LocalDateTime time) {
        this.repository.loaded.add(new ScheduleEntry(1, name, "ignored", time));
    }

    @Test
    void constructorSchedulesAsyncTimerAndRunRequiresSecondZeroAndMatchingHourMinute() {
        this.loadEntry("Koth", LocalDateTime.of(2026, 12, 24, 10, 0));
        ScheduleService started = this.startService();

        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(0L, this.scheduler.delayTicks);
        assertEquals(20L, this.scheduler.periodTicks);
        assertEquals(DayOfWeek.THURSDAY, started.getTask().getDay());
        assertEquals(1, started.getTask().getDaySchedules().size());

        this.clock.setInstant(Instant.parse("2026-12-24T10:00:30Z"));
        this.scheduler.runTimer();
        assertTrue(this.scheduler.syncTasks.isEmpty());
        assertTrue(this.starter.starts.isEmpty());

        this.clock.setInstant(Instant.parse("2026-12-24T10:01:00Z"));
        this.scheduler.runTimer();
        assertTrue(this.scheduler.syncTasks.isEmpty());

        this.clock.setInstant(Instant.parse("2026-12-24T11:00:00Z"));
        this.scheduler.runTimer();
        assertTrue(this.scheduler.syncTasks.isEmpty());

        this.clock.setInstant(Instant.parse("2026-12-24T09:59:00Z"));
        this.scheduler.runTimer();
        assertTrue(this.scheduler.syncTasks.isEmpty());

        this.clock.setInstant(Instant.parse("2026-12-24T10:00:00Z"));
        this.scheduler.runTimer();
        assertEquals(1, this.scheduler.syncTasks.size());
        assertTrue(this.starter.starts.isEmpty());

        this.scheduler.runAllSync();
        assertEquals(1, this.starter.starts.size());
        assertEquals("Koth", this.starter.starts.get(0).eventName);
        assertEquals(5, this.starter.starts.get(0).dtcCoreBreaks);
        assertEquals(0, this.log.maxKothsReachedCalls);
        assertTrue(this.events.deleted.isEmpty());
        assertEquals(0, this.scheduler.cancelCalls);
        assertNotNull(started.getNextEventSchedule());
        assertEquals("Koth", started.getNextEventSchedule().getEventName());
        assertEquals(ScheduleTestSupport.NOW.toEpochMilli(), started.getNextEventSchedule().getStartTime());
    }

    @Test
    void syncStartCachesNextEventBeforeStartingEvent() {
        this.loadEntry("Koth", LocalDateTime.of(2026, 12, 24, 10, 0));
        ScheduleService started = this.startService();

        this.scheduler.runTimer();
        assertEquals(1, this.scheduler.syncTasks.size());
        this.clock.setInstant(Instant.parse("2026-12-24T10:00:05Z"));
        this.scheduler.runAllSync();

        ScheduleEntry entry = started.getSchedulesByDay(DayOfWeek.THURSDAY).get(0);
        assertEquals(LocalDateTime.of(2026, 12, 31, 10, 0), entry.getTime());
        assertEquals(1, this.starter.starts.size());
        assertEquals("Koth", this.starter.starts.get(0).eventName);
        assertEquals("Koth", started.getNextEventSchedule().getEventName());
        assertEquals(ScheduleTestSupport.NOW.toEpochMilli() + 604800000L,
            started.getNextEventSchedule().getStartTime());
    }

    @Test
    void maxRunningKothsOutcomeLogsWithoutRemovingSchedule() {
        this.loadEntry("Koth", LocalDateTime.of(2026, 12, 24, 10, 0));
        this.starter.outcome = ScheduledEventOutcome.KOTH_MAX_REACHED;
        this.startService();

        this.scheduler.runTimer();
        this.scheduler.runAllSync();

        assertEquals(1, this.starter.starts.size());
        assertEquals(1, this.log.maxKothsReachedCalls);
        assertTrue(this.events.deleted.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
        assertNotNull(this.service.getScheduleById(1));
        assertNotNull(this.service.getTask());
    }

    @Test
    void kothNotFoundOutcomeRemovesMatchingSchedulesAndSaves() {
        this.loadEntry("Missing", LocalDateTime.of(2026, 12, 24, 10, 0));
        this.starter.outcome = ScheduledEventOutcome.KOTH_NOT_FOUND;
        ScheduleService started = this.startService();

        this.scheduler.runTimer();
        this.scheduler.runAllSync();

        assertEquals(1, this.starter.starts.size());
        assertEquals("Missing", this.starter.starts.get(0).eventName);
        assertEquals(0, this.log.maxKothsReachedCalls);
        assertEquals(1, this.events.deleted.size());
        assertEquals("Missing", this.events.deleted.get(0).getName());
        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
        assertNull(started.getScheduleById(1));
        assertNull(started.getTask());
        assertNull(started.getNextEventSchedule());
        assertEquals(1, this.scheduler.cancelCalls);
    }

    @Test
    void twoTicksInSameSecondQueueTwoSyncStarts() {
        this.loadEntry("Koth", LocalDateTime.of(2026, 12, 24, 10, 0));
        this.startService();

        this.scheduler.runTimer();
        this.scheduler.runTimer();
        assertEquals(2, this.scheduler.syncTasks.size());
        assertTrue(this.starter.starts.isEmpty());

        this.scheduler.runAllSync();

        assertEquals(2, this.starter.starts.size());
        assertEquals("Koth", this.starter.starts.get(0).eventName);
        assertEquals("Koth", this.starter.starts.get(1).eventName);
        assertTrue(this.events.deleted.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void dayRolloverReloadsSchedulesForNewDay() {
        this.loadEntry("FridayKoth", LocalDateTime.of(2026, 12, 25, 10, 0));
        ScheduleService started = this.startService();

        assertEquals(DayOfWeek.THURSDAY, started.getTask().getDay());
        assertTrue(started.getTask().getDaySchedules().isEmpty());

        this.clock.setInstant(Instant.parse("2026-12-25T10:00:00Z"));
        this.scheduler.runTimer();
        assertEquals(DayOfWeek.FRIDAY, started.getTask().getDay());
        assertEquals(1, started.getTask().getDaySchedules().size());
        assertEquals(1, this.scheduler.syncTasks.size());

        this.scheduler.runAllSync();
        assertEquals(1, this.starter.starts.size());
        assertEquals("FridayKoth", this.starter.starts.get(0).eventName);
    }
}
