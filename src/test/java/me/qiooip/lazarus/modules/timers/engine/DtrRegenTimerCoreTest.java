package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.support.FakeTimersFaction;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DtrRegenTimerCoreTest {

    private TimersTestFixture fixture;
    private DtrRegenTimerCore core;
    private FakeTimersFaction good;
    private FakeTimersFaction maxed;
    private FakeTimersFaction frozen;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.core = this.fixture.newService().dtrRegenTimer();
        this.good = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 3.0D);
        this.maxed = new FakeTimersFaction(UUID.randomUUID(), 3.0D, 3.0D);
        this.frozen = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 3.0D);
        this.frozen.setFrozen(true);
        this.fixture.factions.add(this.good);
        this.fixture.factions.add(this.maxed);
        this.fixture.factions.add(this.frozen);
    }

    @Test
    void startRegenTaskSchedulesFixedRateAndAddsOnlyRegeneratingFactions() {
        this.core.startRegenTask();

        assertTrue(this.core.isActive());
        assertEquals(1, this.fixture.executor.tasks.size());
        assertEquals(60000L, this.fixture.executor.tasks.get(0).dueMillis);
        assertEquals(60000L, this.fixture.executor.tasks.get(0).periodMillis);
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());

        this.fixture.executor.advance(59999);
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());
        this.fixture.executor.advance(1);
        assertEquals(1, this.fixture.scheduler.asyncTasks.size());
        this.fixture.scheduler.runAsyncAll();

        assertEquals(1.5D, this.good.dtr(), 0.0001D);
        assertEquals(3.0D, this.maxed.dtr(), 0.0001D);
        assertEquals(1.0D, this.frozen.dtr(), 0.0001D);
    }

    @Test
    void snapshotIsTakenInsideAsyncRunnable() {
        this.core.startRegenTask();
        this.fixture.executor.advance(60000);
        assertEquals(1, this.fixture.scheduler.asyncTasks.size());

        this.core.removeFaction(this.good);
        FakeTimersFaction added = new FakeTimersFaction(UUID.randomUUID(), 0.5D, 4.0D);
        this.fixture.factions.add(added);
        this.core.addFaction(added, 0.5D);

        this.fixture.scheduler.runAsyncAll();
        assertEquals(1.0D, this.good.dtr(), 0.0001D);
        assertEquals(1.0D, added.dtr(), 0.0001D);
    }

    @Test
    void regenValueIsReadLiveWhenAsyncRuns() {
        this.core.startRegenTask();
        this.fixture.settings.factionDtrRegenPerMinute = 2.0D;
        this.fixture.executor.advance(60000);
        this.fixture.scheduler.runAsyncAll();
        assertEquals(3.0D, this.good.dtr(), 0.0001D);
    }

    @Test
    void emptyRegeneratingSetSkipsAsyncTask() {
        this.core.startRegenTask();
        this.core.removeFaction(this.good);
        this.fixture.executor.advance(60000);
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());
    }

    @Test
    void tickRunsEveryMinute() {
        this.fixture.settings.factionDtrRegenPerMinute = 0.1D;
        this.core.startRegenTask();
        this.fixture.executor.advance(120000);
        assertEquals(2, this.fixture.scheduler.asyncTasks.size());
        this.fixture.scheduler.runAsyncAll();
        assertEquals(1.2D, this.good.dtr(), 0.0001D);
    }

    @Test
    void cancelClearsSetStopsFutureButLeavesTimerNonNull() {
        this.core.startRegenTask();
        FakeTimersExecutorTask task = new FakeTimersExecutorTask(this.fixture.executor.tasks.get(0));

        this.core.cancel();

        assertTrue(task.task.cancelled);
        assertTrue(this.core.isActive());
        this.fixture.executor.advance(60000);
        assertEquals(0, this.fixture.scheduler.asyncTasks.size());
        assertTrue(this.fixture.events.cancels.isEmpty());

        this.core.startRegenTask();
        assertTrue(this.core.isActive());
        this.fixture.executor.advance(60000);
        assertEquals(1, this.fixture.scheduler.asyncTasks.size());
    }

    @Test
    void disableCancelsAndClearsWithoutTimerCancelEventOrPersistence() {
        this.core.startRegenTask();
        this.core.disable();

        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertTrue(this.core.isActive());
        assertTrue(this.fixture.events.cancels.isEmpty());
        assertTrue(this.fixture.events.activations.isEmpty());
        assertEquals(null, this.fixture.persistence.fakeFile().value("DtrRegenTimer"));
    }

    @Test
    void addAndRemoveFactionOnlyAddsEligibleFactions() {
        this.fixture.factions.factions.clear();
        FakeTimersFaction eligible = new FakeTimersFaction(UUID.randomUUID(), 0.1D, 1.0D);
        FakeTimersFaction atMax = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 1.0D);
        FakeTimersFaction frozenEligible = new FakeTimersFaction(UUID.randomUUID(), 0.1D, 1.0D);
        frozenEligible.setFrozen(true);
        this.fixture.settings.factionDtrRegenPerMinute = 1.0D;

        this.core.addFaction(eligible, 0.1D);
        this.core.addFaction(atMax, 1.0D);
        this.core.addFaction(frozenEligible, 0.1D);
        this.core.removeFaction(eligible);
        this.core.addFaction(eligible, 0.1D);

        this.core.startRegenTask();
        this.fixture.executor.advance(60000);
        this.fixture.scheduler.runAsyncAll();

        assertEquals(1.1D, eligible.dtr(), 0.0001D);
        assertEquals(1.0D, atMax.dtr(), 0.0001D);
        assertEquals(0.1D, frozenEligible.dtr(), 0.0001D);
        assertFalse(eligible.frozen());
    }

    private static final class FakeTimersExecutorTask {

        private final me.qiooip.lazarus.modules.timers.support.FakeTimersExecutor.FakeTask task;

        private FakeTimersExecutorTask(me.qiooip.lazarus.modules.timers.support.FakeTimersExecutor.FakeTask task) {
            this.task = task;
        }
    }
}
