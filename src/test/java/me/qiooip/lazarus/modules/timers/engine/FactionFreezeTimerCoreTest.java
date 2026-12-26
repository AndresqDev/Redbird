package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.TimersService;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFaction;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFile;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FactionFreezeTimerCoreTest {

    private TimersTestFixture fixture;
    private TimersService service;
    private FactionFreezeTimerCore core;
    private DtrRegenTimerCore dtr;
    private FakeTimersFile file;
    private FakeTimersFaction faction;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.service = this.fixture.newService();
        this.core = this.service.factionFreezeTimer();
        this.dtr = this.service.dtrRegenTimer();
        this.file = this.fixture.persistence.fakeFile();
        this.faction = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 3.0D);
        this.fixture.factions.add(this.faction);
    }

    @Test
    void activateSchedulesDefaultDelayRemovesFromDtrRegenAndFiresNoEvents() {
        this.dtr.startRegenTask();
        this.core.activate(this.faction);

        assertTrue(this.core.isActive(this.faction));
        assertEquals(120000L, this.core.getCooldown(this.faction));
        assertEquals(2, this.fixture.executor.activeTaskCount());
        assertTrue(this.fixture.events.activations.isEmpty());
        assertTrue(this.fixture.events.cancels.isEmpty());

        this.fixture.executor.advance(120000);
        assertEquals(1, this.faction.messages.size());
        assertEquals("no-longer-frozen", this.faction.messages.get(0));
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());
        this.fixture.executor.advance(60000);
        assertEquals(1, this.fixture.scheduler.asyncTasks.size());
        this.fixture.scheduler.runAsyncAll();
        assertEquals(1.5D, this.faction.dtr(), 0.0001D);
        assertTrue(this.fixture.events.expires.isEmpty());
    }

    @Test
    void activateRemovesFactionFromRegenUntilExpiry() {
        this.dtr.startRegenTask();
        this.core.activate(this.faction, 5);
        this.fixture.executor.advance(59999);
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());

        this.fixture.executor.advance(1);
        assertEquals(1, this.fixture.scheduler.asyncTasks.size());
        this.fixture.scheduler.runAsyncAll();
        assertEquals(1.5D, this.faction.dtr(), 0.0001D);
    }

    @Test
    void activateWithNonPositiveDelayOrAlreadyActiveIsIgnored() {
        this.core.activate(this.faction, 0);
        this.core.activate(this.faction, -2);
        assertFalse(this.core.isActive(this.faction.id()));
        assertEquals(0, this.fixture.executor.tasks.size());

        this.core.activate(this.faction, 10);
        long due = this.fixture.executor.tasks.get(0).dueMillis;
        this.core.activate(this.faction, 30);
        assertEquals(1, this.fixture.executor.tasks.size());
        assertEquals(due, this.fixture.executor.tasks.get(0).dueMillis);
    }

    @Test
    void activateFactionCancelsExistingAndRestartsWithDefaultDelay() {
        this.core.activate(this.faction, 5);
        this.core.activate(this.faction);
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertEquals(2, this.fixture.executor.tasks.size());
        assertTrue(this.core.isActive(this.faction));
        assertEquals(120000L, this.core.getCooldown(this.faction));
    }

    @Test
    void cancelRemovesFutureWithoutAddingRegenOrMessage() {
        this.dtr.startRegenTask();
        this.core.activate(this.faction, 5);
        this.core.cancel(this.faction);
        assertFalse(this.core.isActive(this.faction));
        assertTrue(this.faction.messages.isEmpty());
        this.fixture.executor.advance(60000);
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());
    }

    @Test
    void expiryWithMissingFactionReturnsSilently() {
        this.core.activate(this.faction, 5);
        this.fixture.factions.factions.remove(this.faction.id());
        this.fixture.executor.advance(5000);
        assertFalse(this.core.isActive(this.faction));
        assertTrue(this.faction.messages.isEmpty());
    }

    @Test
    void disableSavesFuturesCancelsAndClearsWithoutEvents() {
        this.core.activate(this.faction, 10);
        this.fixture.executor.advance(3000);
        this.core.disable();

        assertFalse(this.core.isActive(this.faction));
        Map<String, Object> section = this.file.sectionValues("FactionFreezeTimer");
        assertEquals(7000L, section.get(this.faction.id().toString()));
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertTrue(this.fixture.events.cancels.isEmpty());
        assertTrue(this.fixture.events.expires.isEmpty());
    }

    @Test
    void loadPersistsUsingCastBeforeDivisionAndSkipsMissingFactions() {
        UUID missingId = UUID.randomUUID();
        Map<String, Object> section = new LinkedHashMap<>();
        section.put(this.faction.id().toString(), 5500L);
        section.put(missingId.toString(), 9000L);
        this.file.putSection("FactionFreezeTimer", section);

        this.core.loadTimer();

        assertTrue(this.core.isActive(this.faction));
        assertEquals(5000L, this.core.getCooldown(this.faction));
        assertEquals(1, this.fixture.executor.tasks.size());
        this.fixture.executor.advance(5000);
        assertEquals(1, this.faction.messages.size());
        assertTrue(this.fixture.events.activations.isEmpty());
        assertTrue(this.fixture.events.cancels.isEmpty());
    }

    @Test
    void saveTimerWritesActiveFuturesAndCreatesSection() {
        this.core.saveTimer();
        assertTrue(this.file.sectionValues("FactionFreezeTimer").isEmpty());

        this.core.activate(this.faction, 10);
        this.fixture.executor.advance(2500);
        this.core.saveTimer();
        assertEquals(7500L, this.file.sectionValues("FactionFreezeTimer").get(this.faction.id().toString()));
    }
}
