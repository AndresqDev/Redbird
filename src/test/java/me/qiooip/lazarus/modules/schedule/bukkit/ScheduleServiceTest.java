package me.qiooip.lazarus.modules.schedule.bukkit;

import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleEvents;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleLog;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleMessages;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleRepository;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleSettings;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.support.ScheduleTestSupport;
import me.qiooip.lazarus.modules.schedule.support.TestConsoleSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleServiceTest {

    private FakeScheduleRepository repository;
    private FakeScheduleSettings settings;
    private FakeScheduleMessages messages;
    private FakeScheduleEvents events;
    private FakeScheduledEventStarter starter;
    private FakeScheduleScheduler scheduler;
    private FakeScheduleLog log;
    private Clock clock;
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
        this.clock = ScheduleTestSupport.fixed();
    }

    private ScheduleService startService() {
        this.service = new ScheduleService(this.repository, this.settings, this.messages, this.events,
            this.starter, this.scheduler, this.log, this.clock);
        this.service.start();
        this.events.bind(this.service::cacheNextEventSchedule);
        return this.service;
    }

    @Test
    void startLoadsAdvancesPastMutationCachesNextAndStartsTask() {
        LocalDateTime past = LocalDateTime.of(2026, 12, 24, 9, 0);
        LocalDateTime future = LocalDateTime.of(2026, 12, 25, 11, 0);
        this.repository.loaded.add(new ScheduleEntry(1, "Koth", "09:00", past));
        this.repository.loaded.add(new ScheduleEntry(2, "DTC", "11:00", future));

        ScheduleService started = this.startService();

        assertEquals(1, this.repository.loadCalls);
        List<ScheduleEntry> thursdays = started.getSchedulesByDay(DayOfWeek.THURSDAY);
        assertEquals(1, thursdays.size());
        assertEquals(LocalDateTime.of(2026, 12, 31, 9, 0), thursdays.get(0).getTime());
        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(0L, this.scheduler.delayTicks);
        assertEquals(20L, this.scheduler.periodTicks);
        assertNotNull(this.scheduler.timerTask);
        assertNotNull(started.getTask());
        assertEquals(DayOfWeek.THURSDAY, started.getTask().getDay());
        assertEquals(Collections.singletonList(thursdays.get(0)), started.getTask().getDaySchedules());

        ScheduledEvent next = started.getNextEventSchedule();
        assertNotNull(next);
        assertEquals("DTC", next.getEventName());
        assertEquals(ScheduleTestSupport.NOW.toEpochMilli() + 90000000L, next.getStartTime());
        assertTrue(this.repository.saved.isEmpty());
        assertEquals(1, this.events.bindCalls);
    }

    @Test
    void startWithEmptyRepositoryCachesNullAndDoesNotScheduleTask() {
        ScheduleService started = this.startService();

        assertNull(started.getNextEventSchedule());
        assertNull(started.getTask());
        assertEquals(0, this.scheduler.timerSchedules);
    }

    @Test
    void createScheduleStartsTaskSortsAddsCurrentDayAndFiresEventWithoutSaving() {
        ScheduleService started = this.startService();

        int firstId = started.createSchedule("Koth", DayOfWeek.FRIDAY, "11:30");

        assertEquals(1, firstId);
        assertEquals(1, this.scheduler.timerSchedules);
        assertNotNull(started.getTask());
        assertEquals(DayOfWeek.THURSDAY, started.getTask().getDay());
        assertTrue(started.getTask().getDaySchedules().isEmpty());
        ScheduleEntry friday = started.getScheduleById(1);
        assertNotNull(friday);
        assertEquals(LocalDateTime.of(2026, 12, 25, 11, 30), friday.getTime());
        assertEquals("11:30", friday.getTimeString());
        assertEquals(1, this.events.created.size());
        assertSame(friday, this.events.created.get(0));
        assertTrue(this.repository.saved.isEmpty());

        ScheduledEvent next = started.getNextEventSchedule();
        assertNotNull(next);
        assertEquals("Koth", next.getEventName());
        assertEquals(ScheduleTestSupport.NOW.toEpochMilli() + 91800000L, next.getStartTime());

        int secondId = started.createSchedule("DTC", DayOfWeek.THURSDAY, "12:00");

        assertEquals(2, secondId);
        ScheduleEntry thursday = started.getScheduleById(2);
        assertNotNull(thursday);
        assertEquals(LocalDateTime.of(2026, 12, 24, 12, 0), thursday.getTime());
        assertEquals(Collections.singletonList(thursday), started.getTask().getDaySchedules());
        assertEquals(2, this.events.created.size());
        assertSame(thursday, this.events.created.get(1));
        assertTrue(this.repository.saved.isEmpty());
        assertEquals("DTC", started.getNextEventSchedule().getEventName());
    }

    @Test
    void createPastTimeIsAdvancedByEventCacheRefresh() {
        ScheduleService started = this.startService();

        started.createSchedule("Past", DayOfWeek.THURSDAY, "09:00");

        ScheduleEntry entry = started.getScheduleById(1);
        assertEquals(LocalDateTime.of(2026, 12, 31, 9, 0), entry.getTime());
        ScheduledEvent next = started.getNextEventSchedule();
        assertNotNull(next);
        assertEquals("Past", next.getEventName());
        assertEquals(ScheduleTestSupport.NOW.toEpochMilli() + 601200000L, next.getStartTime());
        assertTrue(started.getTask().getDaySchedules().contains(entry));
        assertSame(entry, started.getTask().getDaySchedules().get(0));
    }

    @Test
    void removeScheduleRenumbersRemovesCurrentDaySnapshotSavesAndCancelsLast() {
        ScheduleService started = this.startService();
        started.createSchedule("A", DayOfWeek.THURSDAY, "11:00");
        started.createSchedule("B", DayOfWeek.THURSDAY, "12:00");
        started.createSchedule("C", DayOfWeek.THURSDAY, "13:00");
        ScheduleEntry a = started.getScheduleById(1);
        ScheduleEntry b = started.getScheduleById(2);
        ScheduleEntry c = started.getScheduleById(3);
        assertEquals(Arrays.asList(a, b, c), started.getTask().getDaySchedules());

        started.removeSchedule(b, true);

        assertEquals(1, this.repository.saved.size());
        List<ScheduleEntry> saved = this.repository.saved.get(0);
        assertEquals(2, saved.size());
        assertEquals("A", saved.get(0).getName());
        assertEquals(1, saved.get(0).getId());
        assertEquals("C", saved.get(1).getName());
        assertEquals(2, saved.get(1).getId());
        assertEquals(2, c.getId());
        assertNull(started.getScheduleById(3));
        assertSame(c, started.getScheduleById(2));
        assertEquals(Arrays.asList(a, c), started.getTask().getDaySchedules());
        assertEquals(1, this.events.deleted.size());
        assertEquals("B", this.events.deleted.get(0).getName());
        assertEquals("A", started.getNextEventSchedule().getEventName());

        started.removeSchedule(a, false);
        assertEquals(1, c.getId());
        started.removeSchedule(c, false);

        assertTrue(started.getSchedulesByDay(DayOfWeek.THURSDAY).isEmpty());
        assertNull(started.getTask());
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.repository.saved.size());
        assertNull(started.getNextEventSchedule());

        started.createSchedule("Again", DayOfWeek.THURSDAY, "14:00");
        assertEquals(2, this.scheduler.timerSchedules);
        assertNotNull(started.getTask());
    }

    @Test
    void removeScheduleByNameIsCaseSensitiveSavesOnceAndRenumbersMatchingEntries() {
        ScheduleService started = this.startService();
        started.createSchedule("Koth", DayOfWeek.THURSDAY, "11:00");
        started.createSchedule("koth", DayOfWeek.THURSDAY, "12:00");
        started.createSchedule("Koth", DayOfWeek.FRIDAY, "11:00");
        assertEquals(3, this.events.created.size());

        started.removeScheduleByName("Koth");

        assertEquals(1, this.repository.saved.size());
        List<ScheduleEntry> saved = this.repository.saved.get(0);
        assertEquals(1, saved.size());
        assertEquals("koth", saved.get(0).getName());
        assertEquals(1, saved.get(0).getId());
        assertEquals(2, this.events.deleted.size());
        assertEquals("Koth", this.events.deleted.get(0).getName());
        assertEquals("Koth", this.events.deleted.get(1).getName());
        assertEquals(2, this.events.deleted.get(1).getId());
        assertNotNull(started.getScheduleById(1));
        assertNull(started.getScheduleById(2));

        started.removeScheduleByName("Missing");

        assertEquals(2, this.repository.saved.size());
        assertEquals(1, this.repository.saved.get(1).size());
        assertEquals("koth", this.repository.saved.get(1).get(0).getName());
        assertEquals(2, this.events.deleted.size());
    }

    @Test
    void clearScheduleEmptySendsMessageWithoutSideEffects() {
        ScheduleService started = this.startService();
        TestConsoleSender sender = new TestConsoleSender();

        started.clearSchedule(sender);

        assertEquals(Collections.singletonList("PCLEAR_EMPTY"), sender.getMessages());
        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.messages.broadcasts.isEmpty());
        assertEquals(0, this.events.cleared);
        assertEquals(0, this.scheduler.cancelCalls);
    }

    @Test
    void clearScheduleSavesCancelsFiresEventBroadcastsAndClearsNextEvent() {
        ScheduleService started = this.startService();
        started.createSchedule("Koth", DayOfWeek.THURSDAY, "11:00");
        started.createSchedule("DTC", DayOfWeek.FRIDAY, "12:00");
        TestConsoleSender sender = new TestConsoleSender();

        started.clearSchedule(sender);

        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
        assertEquals(1, this.scheduler.cancelCalls);
        assertNull(started.getTask());
        assertEquals(1, this.events.cleared);
        assertEquals(1, this.messages.broadcasts.size());
        assertEquals("PCLEARED Console", this.messages.broadcasts.get(0).message);
        assertEquals("lazarus.staff", this.messages.broadcasts.get(0).permission);
        assertTrue(sender.getMessages().isEmpty());
        assertNull(started.getNextEventSchedule());

        started.clearSchedule(sender);
        assertEquals(Collections.singletonList("PCLEAR_EMPTY"), sender.getMessages());
        assertEquals(1, this.repository.saved.size());
    }

    @Test
    void listNextSchedulesUsesOffsetsPositionalIdsAndLiveAmount() {
        ScheduleService started = this.startService();
        TestConsoleSender sender = new TestConsoleSender();
        started.listNextSchedules(sender);
        assertEquals(Collections.singletonList("PLIST_EMPTY"), sender.getMessages());

        sender.clearMessages();
        started.createSchedule("Late", DayOfWeek.THURSDAY, "12:00");
        started.createSchedule("Early", DayOfWeek.THURSDAY, "11:00");
        started.createSchedule("Conquest", DayOfWeek.FRIDAY, "11:30");
        assertEquals("Late", started.getScheduleById(1).getName());
        assertEquals("Early", started.getScheduleById(2).getName());

        started.listNextSchedules(sender);
        assertEquals(Arrays.asList("H", "U 1 Early 1h", "U 2 Late 2h", "U 3 Conquest 1d 1h 30m", "F"),
            sender.getMessages());

        sender.clearMessages();
        this.settings.scheduleListEventAmount = 1;
        started.listNextSchedules(sender);
        assertEquals(Arrays.asList("H", "U 1 Early 1h", "F"), sender.getMessages());

        sender.clearMessages();
        this.settings.scheduleListEventAmount = -1;
        started.listNextSchedules(sender);
        assertEquals(Arrays.asList("H", "F"), sender.getMessages());
    }

    @Test
    void listAllSchedulesFormatsDaysAdminAndPlayerWithLiveZoneAndSnapshotFormatter() {
        ScheduleService started = this.startService();
        TestConsoleSender sender = new TestConsoleSender();
        started.listAllSchedules(sender);
        assertEquals(Collections.singletonList("PLIST_EMPTY"), sender.getMessages());

        started.createSchedule("Late", DayOfWeek.THURSDAY, "12:00");
        started.createSchedule("Early", DayOfWeek.THURSDAY, "11:00");
        started.createSchedule("Conquest", DayOfWeek.FRIDAY, "11:30");
        this.settings.dateFormat = "yyyy/MM/dd";

        TestConsoleSender admin = new TestConsoleSender("lazarus.schedule.admin");
        started.listAllSchedules(admin);
        assertEquals(Arrays.asList(
            "H",
            "TITLE",
            "",
            "NOW: Thursday, 24/12/2026",
            "",
            "DAY Thursday",
            "A 2 Early 11:00",
            "A 1 Late 12:00",
            "",
            "DAY Friday",
            "A 3 Conquest 11:30",
            "",
            "F"), admin.getMessages());

        TestConsoleSender player = new TestConsoleSender();
        started.listAllSchedules(player);
        assertEquals(Arrays.asList(
            "H",
            "TITLE",
            "",
            "NOW: Thursday, 24/12/2026",
            "",
            "DAY Thursday",
            "P Early 11:00",
            "P Late 12:00",
            "",
            "DAY Friday",
            "P Conquest 11:30",
            "",
            "F"), player.getMessages());

        this.settings.zoneId = ZoneId.of("Pacific/Kiritimati");
        admin.clearMessages();
        started.listAllSchedules(admin);
        assertEquals("NOW: Friday, 25/12/2026", admin.getMessages().get(3));
    }

    @Test
    void getSchedulesByDayAndEventsReflectCurrentMutations() {
        ScheduleService started = this.startService();
        started.createSchedule("A", DayOfWeek.THURSDAY, "11:00");
        ScheduleEntry a = started.getScheduleById(1);

        List<String> names = started.getSchedulesByDay(DayOfWeek.THURSDAY).stream()
            .map(ScheduleEntry::getName).collect(Collectors.toList());
        assertEquals(Collections.singletonList("A"), names);
        assertSame(a, started.getSchedulesByDay(DayOfWeek.THURSDAY).get(0));
        assertEquals(1, this.events.created.size());
    }
}
