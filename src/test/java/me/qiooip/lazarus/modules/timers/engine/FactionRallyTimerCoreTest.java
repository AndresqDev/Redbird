package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.support.FakeTimersFaction;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FactionRallyTimerCoreTest {

    private TimersTestFixture fixture;
    private FactionRallyTimerCore core;
    private FakeTimersFaction faction;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.core = this.fixture.newService().factionRallyTimer();
        this.faction = new FakeTimersFaction(UUID.randomUUID(), 1.0D, 3.0D);
        this.fixture.factions.add(this.faction);
    }

    @Test
    void activateSchedulesDefaultDelayAndExpiryClearsRallyAndMessages() {
        this.core.activate(this.faction);

        assertTrue(this.core.isActive(this.faction));
        assertEquals(1, this.fixture.executor.tasks.size());
        assertEquals(40000L, this.fixture.executor.tasks.get(0).dueMillis);
        this.fixture.executor.advance(39999);
        assertFalse(this.faction.rallyCleared);
        this.fixture.executor.advance(1);

        assertFalse(this.core.isActive(this.faction));
        assertTrue(this.faction.rallyCleared);
        assertEquals(1, this.faction.messages.size());
        assertEquals("F:rally-expired", this.faction.messages.get(0));
        assertTrue(this.fixture.events.activations.isEmpty());
        assertTrue(this.fixture.events.cancels.isEmpty());
        assertTrue(this.fixture.events.expires.isEmpty());
    }

    @Test
    void activateFactionCancelsExistingAndRestarts() {
        this.core.activate(this.faction.id());
        this.core.activate(this.faction);
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertEquals(2, this.fixture.executor.tasks.size());
        assertTrue(this.core.isActive(this.faction.id()));
        this.core.activate(this.faction.id());
        assertEquals(2, this.fixture.executor.tasks.size());
    }

    @Test
    void activateWithNonPositiveDelayIsIgnored() {
        this.fixture.settings.factionRallyExpireAfter = 0;
        FactionRallyTimerCore zero = this.fixture.newService().factionRallyTimer();
        zero.activate(this.faction.id());
        assertFalse(zero.isActive(this.faction));
        assertEquals(0, this.fixture.executor.tasks.size());
    }

    @Test
    void expiryWithMissingFactionReturnsSilently() {
        this.core.activate(this.faction);
        this.fixture.factions.factions.remove(this.faction.id());
        this.fixture.executor.advance(40000);
        assertFalse(this.core.isActive(this.faction));
        assertTrue(this.faction.messages.isEmpty());
        assertFalse(this.faction.rallyCleared);
    }

    @Test
    void cancelDoesNotClearRallyOrMessage() {
        this.core.activate(this.faction);
        this.core.cancel(this.faction.id());
        assertFalse(this.core.isActive(this.faction));
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        this.fixture.executor.advance(40000);
        assertFalse(this.faction.rallyCleared);
        assertTrue(this.faction.messages.isEmpty());
    }

    @Test
    void disableCancelsAndClearsWithoutSaving() {
        this.core.activate(this.faction);
        this.core.disable();
        assertFalse(this.core.isActive(this.faction));
        assertTrue(this.fixture.executor.tasks.get(0).cancelled);
        assertEquals(null, this.fixture.persistence.fakeFile().value("FactionRallyTimer"));
        assertTrue(this.fixture.events.cancels.isEmpty());
    }
}
