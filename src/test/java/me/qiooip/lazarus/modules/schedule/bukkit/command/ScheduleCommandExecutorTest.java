package me.qiooip.lazarus.modules.schedule.bukkit.command;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.bukkit.ScheduleService;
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

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleCommandExecutorTest {

    private FakeScheduleRepository repository;
    private FakeScheduleSettings settings;
    private FakeScheduleMessages messages;
    private FakeScheduleEvents events;
    private FakeScheduledEventStarter starter;
    private FakeScheduleScheduler scheduler;
    private FakeScheduleLog log;
    private ScheduleService service;
    private ScheduleCommandExecutor executor;

    @BeforeEach
    void setUp() {
        this.repository = new FakeScheduleRepository();
        this.settings = ScheduleTestSupport.settings();
        this.messages = ScheduleTestSupport.messages();
        this.events = new FakeScheduleEvents();
        this.starter = new FakeScheduledEventStarter();
        this.scheduler = new FakeScheduleScheduler();
        this.log = new FakeScheduleLog();
        this.service = new ScheduleService(this.repository, this.settings, this.messages, this.events,
            this.starter, this.scheduler, this.log, ScheduleTestSupport.fixed());
        this.service.start();
        this.events.bind(this.service::cacheNextEventSchedule);
        this.executor = new ScheduleCommandExecutor(this.service, this.messages, this.scheduler, this.starter);
    }

    @Test
    void noArgumentsShowsAdminUsageOrRunsAsyncNextList() {
        TestConsoleSender admin = new TestConsoleSender("lazarus.schedule.admin");

        assertTrue(this.executor.execute(admin, "schedule", new String[0]));
        assertEquals(Arrays.asList("u1", "u2"), admin.getMessages());
        assertTrue(this.scheduler.asyncTasks.isEmpty());

        admin.clearMessages();
        this.messages.adminUsage = new ArrayList<>(Collections.singletonList("live"));
        assertTrue(this.executor.execute(admin, "schedule", new String[0]));
        assertEquals(Collections.singletonList("live"), admin.getMessages());

        TestConsoleSender player = new TestConsoleSender();
        assertTrue(this.executor.execute(player, "schedule", new String[0]));
        assertTrue(player.getMessages().isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());

        this.scheduler.runAllAsync();
        assertEquals(Collections.singletonList("PLIST_EMPTY"), player.getMessages());
    }

    @Test
    void subcommandDispatchHandlesUnknownPermissionsAliasesAndCase() {
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"missing"}));
        assertEquals(Collections.singletonList("PNOTFOUND missing"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PNOPERM"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"CLEAR"}));
        assertEquals(Collections.singletonList("PNOPERM"), sender.getMessages());

        TestConsoleSender permitted = new TestConsoleSender("lazarus.schedule.clear",
            "lazarus.schedule.create", "lazarus.schedule.delete");

        assertTrue(this.executor.execute(permitted, "schedule", new String[] {"CLEAR"}));
        assertEquals(Collections.singletonList("PCLEAR_EMPTY"), permitted.getMessages());

        permitted.clearMessages();
        assertTrue(this.executor.execute(permitted, "schedule", new String[] {"NEW"}));
        assertEquals(Collections.singletonList("PCREATE_USAGE"), permitted.getMessages());
        assertTrue(this.starter.kothLookups.isEmpty());

        permitted.clearMessages();
        assertTrue(this.executor.execute(permitted, "schedule", new String[] {"remove"}));
        assertEquals(Collections.singletonList("PDELETE_USAGE"), permitted.getMessages());

        permitted.clearMessages();
        assertTrue(this.executor.execute(permitted, "schedule", new String[] {"LIST"}));
        assertTrue(permitted.getMessages().isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAllAsync();
        assertEquals(Collections.singletonList("PLIST_EMPTY"), permitted.getMessages());

        permitted.clearMessages();
        assertTrue(this.executor.execute(permitted, "schedule", new String[] {"next"}));
        assertTrue(permitted.getMessages().isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAllAsync();
        assertEquals(Collections.singletonList("PLIST_EMPTY"), permitted.getMessages());
    }

    @Test
    void createValidatesUsageEventBeforeDayAndTimeAndAcceptsExistingKoth() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.schedule.create");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Koth", "Monday"}));
        assertEquals(Collections.singletonList("PCREATE_USAGE"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Missing", "Monday", "12:00"}));
        assertEquals(Collections.singletonList("PNOEVENT Missing"), sender.getMessages());
        assertEquals(Collections.singletonList("Missing"), this.starter.kothLookups);

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Missing", "Bad", "99:99"}));
        assertEquals(Collections.singletonList("PNOEVENT Missing"), sender.getMessages());
        assertEquals(2, this.starter.kothLookups.size());

        sender.clearMessages();
        this.starter.kothLookups.clear();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Conquest", "Friday", "11"}));
        assertEquals(Collections.singletonList("PCREATED 1"), sender.getMessages());
        assertEquals(Collections.singletonList("Conquest"), this.starter.kothLookups);
        ScheduleEntry conquest = this.service.getScheduleById(1);
        assertNotNull(conquest);
        assertEquals("Conquest", conquest.getName());
        assertEquals("11:00", conquest.getTimeString());
        assertEquals(LocalDateTime.of(2026, 12, 25, 11, 0), conquest.getTime());
        assertTrue(this.repository.saved.isEmpty());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Conquest", "Funday", "12:00"}));
        assertEquals(Collections.singletonList("PBADDAY"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Conquest", "Friday", "24:00"}));
        assertEquals(Collections.singletonList("PBADTIME"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Conquest", "Friday", "12:60"}));
        assertEquals(Collections.singletonList("PBADTIME"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Conquest", "Friday", "abc"}));
        assertEquals(Collections.singletonList("PBADTIME"), sender.getMessages());
        assertEquals(1, this.service.getSchedulesByDay(DayOfWeek.FRIDAY).size());

        this.starter.koths.add("Koth");
        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"new", "koth", "Friday", "11:30"}));
        assertEquals(Collections.singletonList("PCREATED 2"), sender.getMessages());
        assertTrue(this.starter.kothLookups.contains("koth"));
        ScheduleEntry koth = this.service.getScheduleById(2);
        assertNotNull(koth);
        assertEquals("koth", koth.getName());
        assertEquals("11:30", koth.getTimeString());
        assertEquals(LocalDateTime.of(2026, 12, 25, 11, 30), koth.getTime());
    }

    @Test
    void specialEventNamesAreAcceptedIgnoringCaseWithoutKoth() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.schedule.create");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "dtc", "Friday", "10"}));
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "enderdragon", "Friday", "10:05"}));
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "CONQUEST", "Friday", "10:10"}));

        assertEquals(Arrays.asList("PCREATED 1", "PCREATED 2", "PCREATED 3"), sender.getMessages());
        assertEquals(Arrays.asList("dtc", "enderdragon", "CONQUEST"), this.starter.kothLookups);
        assertEquals(3, this.service.getSchedulesByDay(DayOfWeek.FRIDAY).size());
        assertEquals("10:00", this.service.getScheduleById(1).getTimeString());
        assertEquals("10:05", this.service.getScheduleById(2).getTimeString());
        assertEquals("10:10", this.service.getScheduleById(3).getTimeString());
    }

    @Test
    void createAllCreatesSevenEntriesWithSingleKothLookup() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.schedule.create");
        this.starter.koths.add("Koth");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Koth", "ALL", "9"}));

        assertEquals(Arrays.asList("PCREATED 1", "PCREATED 2", "PCREATED 3", "PCREATED 4",
            "PCREATED 5", "PCREATED 6", "PCREATED 7"), sender.getMessages());
        assertEquals(Collections.singletonList("Koth"), this.starter.kothLookups);
        for(DayOfWeek day : DayOfWeek.values()) {
            assertEquals(1, this.service.getSchedulesByDay(day).size());
            assertEquals("9:00", this.service.getSchedulesByDay(day).get(0).getTimeString());
        }
        assertEquals(LocalDateTime.of(2026, 12, 28, 9, 0), this.service.getScheduleById(1).getTime());
        assertEquals(LocalDateTime.of(2026, 12, 25, 9, 0), this.service.getScheduleById(5).getTime());
    }

    @Test
    void createDailyCreatesSevenEntriesWithSingleKothLookup() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.schedule.create");
        this.starter.koths.add("Koth");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"create", "Koth", "daily", "23"}));

        assertEquals(Arrays.asList("PCREATED 1", "PCREATED 2", "PCREATED 3", "PCREATED 4",
            "PCREATED 5", "PCREATED 6", "PCREATED 7"), sender.getMessages());
        assertEquals(Collections.singletonList("Koth"), this.starter.kothLookups);
        for(DayOfWeek day : DayOfWeek.values()) {
            assertEquals(1, this.service.getSchedulesByDay(day).size());
            assertEquals("23:00", this.service.getSchedulesByDay(day).get(0).getTimeString());
        }
    }

    @Test
    void deleteValidatesNumberUsesNullSubcommandPrefixAndRenumbers() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.schedule.delete");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"delete"}));
        assertEquals(Collections.singletonList("PDELETE_USAGE"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"delete", "abc"}));
        assertEquals(Collections.singletonList("nullINVALIDNUM"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"delete", "-1"}));
        assertEquals(Collections.singletonList("PNOID -1"), sender.getMessages());

        int first = this.service.createSchedule("Koth", DayOfWeek.THURSDAY, "11:00");
        int second = this.service.createSchedule("DTC", DayOfWeek.FRIDAY, "12:00");
        assertEquals(1, first);
        assertEquals(2, second);

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"delete", "1"}));
        assertEquals(Collections.singletonList("PDELETED 1"), sender.getMessages());
        assertEquals(1, this.repository.saved.size());
        assertEquals("DTC", this.repository.saved.get(0).get(0).getName());
        assertEquals(1, this.repository.saved.get(0).get(0).getId());
        assertEquals(1, this.events.deleted.size());
        assertEquals("Koth", this.events.deleted.get(0).getName());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"delete", "2"}));
        assertEquals(Collections.singletonList("PNOID 2"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"remove", "+1"}));
        assertEquals(Collections.singletonList("PDELETED 1"), sender.getMessages());
        assertEquals(2, this.repository.saved.size());
        assertTrue(this.repository.saved.get(1).isEmpty());
        assertNull(this.service.getScheduleById(1));
        assertNull(this.service.getTask());
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(2, this.events.deleted.size());
    }

    @Test
    void clearHandlesEmptyAndBroadcastsClearedWithStaffPermission() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.schedule.clear");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PCLEAR_EMPTY"), sender.getMessages());
        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.messages.broadcasts.isEmpty());

        this.service.createSchedule("Koth", DayOfWeek.THURSDAY, "11:00");
        this.service.createSchedule("DTC", DayOfWeek.FRIDAY, "12:00");
        sender.clearMessages();

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"clear", "ignored"}));

        assertTrue(sender.getMessages().isEmpty());
        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
        assertEquals(1, this.events.cleared);
        assertEquals(1, this.messages.broadcasts.size());
        assertEquals("PCLEARED Console", this.messages.broadcasts.get(0).message);
        assertEquals("lazarus.staff", this.messages.broadcasts.get(0).permission);
        assertEquals(1, this.scheduler.cancelCalls);
        assertNull(this.service.getTask());
        assertNull(this.service.getNextEventSchedule());
    }

    @Test
    void listAndNextExecuteAsynchronouslyAndFormatResponses() {
        TestConsoleSender sender = new TestConsoleSender();
        this.service.createSchedule("Early", DayOfWeek.THURSDAY, "11:00");
        this.service.createSchedule("Late", DayOfWeek.THURSDAY, "12:00");

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"next"}));
        assertTrue(sender.getMessages().isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAllAsync();
        assertEquals(Arrays.asList("H", "U 1 Early 1h", "U 2 Late 2h", "F"), sender.getMessages());

        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"list", "ignored"}));
        assertTrue(sender.getMessages().isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAllAsync();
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
            "F"), sender.getMessages());
    }

    @Test
    void messagesAndPrefixAreReadLiveAtExecutionTime() {
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(this.executor.execute(sender, "schedule", new String[] {"missing"}));
        assertEquals(Collections.singletonList("PNOTFOUND missing"), sender.getMessages());

        this.messages.prefix = "X";
        this.messages.put(ScheduleMessage.COMMANDS_COMMAND_NOT_FOUND, "MISS <command>");
        sender.clearMessages();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"missing"}));
        assertEquals(Collections.singletonList("XMISS missing"), sender.getMessages());

        TestConsoleSender admin = new TestConsoleSender("lazarus.schedule.admin");
        this.messages.adminUsage = new ArrayList<>(Collections.singletonList("a1"));
        assertTrue(this.executor.execute(admin, "schedule", new String[0]));
        assertEquals(Collections.singletonList("a1"), admin.getMessages());

        admin.clearMessages();
        this.messages.adminUsage = new ArrayList<>(Arrays.asList("b1", "b2"));
        assertTrue(this.executor.execute(admin, "schedule", new String[0]));
        assertEquals(Arrays.asList("b1", "b2"), admin.getMessages());
    }

    @Test
    void tabCompletionFiltersByPrefixPermissionAndDisableClearsSubcommands() {
        TestConsoleSender none = new TestConsoleSender();
        assertNull(this.executor.tabComplete(none, "schedule", new String[0]));
        assertNull(this.executor.tabComplete(none, "schedule", new String[] {"clear", "x"}));
        assertEquals(Arrays.asList("list", "next"),
            this.executor.tabComplete(none, "schedule", new String[] {""}));

        TestConsoleSender all = new TestConsoleSender("lazarus.schedule.clear",
            "lazarus.schedule.create", "lazarus.schedule.delete");
        assertEquals(Arrays.asList("clear", "create", "delete", "list", "next"),
            this.executor.tabComplete(all, "schedule", new String[] {""}));
        assertEquals(Arrays.asList("clear", "create"),
            this.executor.tabComplete(all, "schedule", new String[] {"C"}));
        assertEquals(Collections.singletonList("next"),
            this.executor.tabComplete(all, "schedule", new String[] {"n"}));
        assertTrue(this.executor.tabComplete(all, "schedule", new String[] {"new"}).isEmpty());

        TestConsoleSender limited = new TestConsoleSender("lazarus.schedule.clear", "lazarus.schedule.delete");
        assertEquals(Arrays.asList("clear", "delete", "list", "next"),
            this.executor.tabComplete(limited, "schedule", new String[] {""}));

        this.executor.disable();

        assertTrue(this.executor.tabComplete(all, "schedule", new String[] {""}).isEmpty());
        TestConsoleSender sender = new TestConsoleSender();
        assertTrue(this.executor.execute(sender, "schedule", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PNOTFOUND clear"), sender.getMessages());
    }
}
