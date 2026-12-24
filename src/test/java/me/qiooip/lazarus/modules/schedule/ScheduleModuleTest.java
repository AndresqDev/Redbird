package me.qiooip.lazarus.modules.schedule;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEvent;
import me.qiooip.lazarus.modules.schedule.bukkit.command.ScheduleCommandExecutor;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleEvents;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleLog;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleMessages;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleRepository;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleScheduler;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduleSettings;
import me.qiooip.lazarus.modules.schedule.support.FakeScheduledEventStarter;
import me.qiooip.lazarus.modules.schedule.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.schedule.support.ScheduleTestSupport;
import me.qiooip.lazarus.modules.schedule.support.TestConsoleSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleModuleTest {

    private FakeScheduleRepository repository;
    private FakeScheduleSettings settings;
    private FakeScheduleMessages messages;
    private FakeScheduleEvents events;
    private FakeScheduledEventStarter starter;
    private FakeScheduleScheduler scheduler;
    private FakeScheduleLog log;
    private RecordingCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.repository = new FakeScheduleRepository();
        this.settings = ScheduleTestSupport.settings();
        this.messages = ScheduleTestSupport.messages();
        this.events = new FakeScheduleEvents();
        this.starter = new FakeScheduledEventStarter();
        this.scheduler = new FakeScheduleScheduler();
        this.log = new FakeScheduleLog();
        this.commands = new RecordingCommandRegistrar();
    }

    private ScheduleModule newModule() {
        return new ScheduleModule(this.repository, this.settings, this.messages, this.events, this.starter,
            this.scheduler, this.log, ScheduleTestSupport.fixed(), this.commands);
    }

    @Test
    void nameIsSchedule() {
        assertEquals("schedule", this.newModule().name());
    }

    @Test
    void startLoadsCachesCreatesTaskBindsEventsAndRegistersCommand() {
        this.repository.loaded.add(new ScheduleEntry(1, "Koth", "10:00", LocalDateTime.of(2026, 12, 24, 10, 0)));
        ScheduleModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(0L, this.scheduler.delayTicks);
        assertEquals(20L, this.scheduler.periodTicks);
        assertEquals(1, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertNotNull(this.events.onScheduleChange);
        assertEquals(Collections.singletonList("bind"), this.events.trace);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("schedule", this.commands.registrations.get(0).name);
        assertTrue(this.commands.registrations.get(0).aliases.isEmpty());
        assertTrue(this.commands.registrations.get(0).handler instanceof ScheduleCommandExecutor);

        ScheduledEvent next = module.getNextEventSchedule();
        assertNotNull(next);
        assertEquals("Koth", next.getEventName());
        assertEquals(ScheduleTestSupport.NOW.toEpochMilli(), next.getStartTime());

        TestConsoleSender admin = new TestConsoleSender("lazarus.schedule.admin");
        assertTrue(this.commands.registrations.get(0).handler.execute(admin, "schedule", new String[0]));
        assertEquals(java.util.Arrays.asList("u1", "u2"), admin.getMessages());
    }

    @Test
    void startWithEmptyRepositorySkipsTaskAndStopSavesEmptyList() {
        ScheduleModule module = this.newModule();

        module.start();

        assertEquals(0, this.scheduler.timerSchedules);
        assertNull(module.getNextEventSchedule());
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.commands.registrations.size());

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(0, this.scheduler.cancelCalls);
    }

    @Test
    void stopSavesCancelsClearsUnbindsAndDisablesCommandOnce() {
        this.repository.loaded.add(new ScheduleEntry(1, "Koth", "11:30",
            LocalDateTime.of(2026, 12, 25, 11, 30)));
        ScheduleModule module = this.newModule();
        module.start();

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.repository.saved.get(0).size());
        assertEquals("Koth", this.repository.saved.get(0).get(0).getName());
        assertEquals(LocalDateTime.of(2026, 12, 25, 11, 30), this.repository.saved.get(0).get(0).getTime());
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.events.onScheduleChange);
        assertTrue(this.commands.registrations.get(0).handler
            .tabComplete(new TestConsoleSender(), "schedule", new String[] {""}).isEmpty());
        TestConsoleSender sender = new TestConsoleSender();
        assertTrue(this.commands.registrations.get(0).handler.execute(sender, "schedule", new String[] {"clear"}));
        assertEquals(Collections.singletonList("PNOTFOUND clear"), sender.getMessages());

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void removeScheduleByNameDelegatesToServiceAndUpdatesNextEvent() {
        this.repository.loaded.add(new ScheduleEntry(1, "Koth", "11:00",
            LocalDateTime.of(2026, 12, 24, 11, 0)));
        this.repository.loaded.add(new ScheduleEntry(2, "koth", "12:00",
            LocalDateTime.of(2026, 12, 24, 12, 0)));
        ScheduleModule module = this.newModule();
        module.start();

        module.removeScheduleByName("Koth");

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.repository.saved.get(0).size());
        assertEquals("koth", this.repository.saved.get(0).get(0).getName());
        assertEquals(1, this.events.deleted.size());
        assertEquals("Koth", this.events.deleted.get(0).getName());
        assertEquals("koth", module.getNextEventSchedule().getEventName());
    }

    @Test
    void commandRegistrationFailureRollsBackThroughCoreWithoutSaving() {
        this.repository.loaded.add(new ScheduleEntry(1, "Koth", "11:30",
            LocalDateTime.of(2026, 12, 25, 11, 30)));
        this.commands.failOnName = "schedule";
        ScheduleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.events.unbindCalls);
        assertTrue(this.repository.saved.isEmpty());
        assertEquals(1, this.commands.registrations.size());
        assertTrue(this.commands.registrations.get(0).handler
            .tabComplete(new TestConsoleSender(), "schedule", new String[] {""}).isEmpty());
    }

    @Test
    void loadFailureDuringStartRegistersNothingAndDoesNotSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        ScheduleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.loadCalls);
        assertEquals(0, this.scheduler.timerSchedules);
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void eventBindFailureDuringStartCancelsTaskWithoutSaving() {
        this.repository.loaded.add(new ScheduleEntry(1, "Koth", "11:30",
            LocalDateTime.of(2026, 12, 25, 11, 30)));
        this.events.failOnBind = true;
        ScheduleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }
}
