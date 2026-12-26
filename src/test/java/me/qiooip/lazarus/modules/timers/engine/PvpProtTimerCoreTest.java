package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFile;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PvpProtTimerCoreTest {

    private TimersTestFixture fixture;
    private PvpProtTimerCore core;
    private FakeTimersFile file;
    private UUID uuid;
    private Player player;
    private Location location;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.core = this.fixture.newService().pvpProtTimer();
        this.file = this.fixture.persistence.fakeFile();
        this.uuid = UUID.randomUUID();
        this.player = TimersTestFixture.player(this.uuid);
        this.location = mock(Location.class);
        when(this.player.getLocation()).thenReturn(this.location);
        this.fixture.players.online.put(this.uuid, this.player);
    }

    @Test
    void activateInSafezoneStoresPausedWithoutEventOrFuture() {
        this.fixture.claims.safezoneLocations = true;
        this.core.activate(this.player, 10, this.location);

        assertTrue(this.core.isActive(this.player));
        assertFalse(this.core.isActive(this.uuid));
        assertEquals(10000L, this.core.getCooldown(this.player));
        assertTrue(this.fixture.events.activations.isEmpty());
        assertEquals(0, this.fixture.executor.tasks.size());
    }

    @Test
    void activateOutsideSafezoneSchedulesAndClearsClaimWallOnExpiry() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 5, this.location);

        assertTrue(this.core.isActive(this.player));
        assertEquals(1, this.fixture.events.activations.size());
        assertEquals(5, this.fixture.events.activations.get(0).delay);
        this.fixture.executor.advance(5000);

        assertFalse(this.core.isActive(this.player));
        assertEquals(1, this.fixture.glass.calls.size());
        assertEquals(this.player, this.fixture.glass.calls.get(0).player);
        assertEquals(TimersGlassType.CLAIM_WALL, this.fixture.glass.calls.get(0).type);
    }

    @Test
    void activateWithoutDelayChecksZeroDelayAndEotwShortCircuit() {
        TimersTestFixture zeroFixture = new TimersTestFixture();
        zeroFixture.settings.pvpProtectionDuration = 0;
        PvpProtTimerCore zero = zeroFixture.newService().pvpProtTimer();
        zero.activate(this.player, this.location);
        assertFalse(zero.isActive(this.player));

        TimersTestFixture other = new TimersTestFixture();
        other.games.eotwActive = true;
        PvpProtTimerCore eotw = other.newService().pvpProtTimer();
        eotw.activate(this.player, this.location);
        assertFalse(eotw.isActive(this.player));
    }

    @Test
    void activateWithoutDelayUsesConfiguredDelay() {
        this.core.activate(this.player, this.location);
        assertEquals(120, this.fixture.events.activations.get(0).delay);
        assertTrue(this.core.isActive(this.player));
    }

    @Test
    void activateRejectsNonPositiveDelay() {
        this.core.activate(this.player, 0, this.location);
        this.core.activate(this.player, -5, this.location);
        assertFalse(this.core.isActive(this.player));
        assertTrue(this.fixture.events.activations.isEmpty());
    }

    @Test
    void pauseStoresRemainingAndResumeTruncatesToSeconds() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.fixture.executor.advance(2500);

        this.core.pause(this.player, true, this.location);
        assertTrue(this.core.isActive(this.player));
        assertFalse(this.core.isActive(this.uuid));
        assertEquals(7500L, this.core.getCooldown(this.player));
        assertEquals(1, this.fixture.events.cancels.size());

        this.core.pause(this.player, true, this.location);
        assertEquals(1, this.fixture.events.cancels.size());

        this.core.pause(this.player, false, this.location);
        assertTrue(this.core.isActive(this.player));
        assertEquals(2, this.fixture.events.activations.size());
        assertEquals(7, this.fixture.events.activations.get(1).delay);
        assertEquals(7000L, this.core.getCooldown(this.player));
        this.fixture.executor.advance(7000);
        assertFalse(this.core.isActive(this.player));
    }

    @Test
    void resumeInSafezoneKeepsTruncatedPausedValueWithoutEvent() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.fixture.executor.advance(2500);
        this.core.pause(this.player, true, this.location);

        this.fixture.claims.safezoneLocations = true;
        this.core.pause(this.player, false, this.location);
        assertTrue(this.core.isActive(this.player));
        assertEquals(7000L, this.core.getCooldown(this.player));
        assertEquals(1, this.fixture.events.activations.size());
    }

    @Test
    void resumeWhenActivationCancelledKeepsOriginalPausedValue() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.core.pause(this.player, true, this.location);
        this.fixture.events.cancelActivations = true;

        this.core.pause(this.player, false, this.location);
        assertTrue(this.core.isActive(this.player));
        assertEquals(10000L, this.core.getCooldown(this.player));
        assertEquals(2, this.fixture.events.activations.size());
    }

    @Test
    void resumeWithZeroSecondsKeepsPausedValue() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.fixture.executor.advance(9500);
        this.core.pause(this.player, true, this.location);
        this.core.pause(this.player, false, this.location);

        assertTrue(this.core.isActive(this.player));
        assertEquals(500L, this.core.getCooldown(this.player));
        assertEquals(1, this.fixture.events.activations.size());
    }

    @Test
    void pauseWithoutLocationEvaluatesPlayerLocationEvenWhenInactive() {
        this.core.pause(this.player, true);
        verify(this.player).getLocation();
        assertFalse(this.core.isActive(this.player));
    }

    @Test
    void pauseWhenBaseFutureAlreadyActiveDoesNotResumeAgain() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.core.pause(this.player, false, this.location);
        assertEquals(1, this.fixture.events.activations.size());
        assertTrue(this.core.isActive(this.player));
    }

    @Test
    void cancelPlayerClearsFuturePausedAndGlassButPausedOnlyHasNoCancelEvent() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.core.cancel(this.player);
        assertFalse(this.core.isActive(this.player));
        assertEquals(1, this.fixture.events.cancels.size());
        assertEquals(1, this.fixture.glass.calls.size());
        assertEquals(TimersGlassType.CLAIM_WALL, this.fixture.glass.calls.get(0).type);

        this.fixture.claims.safezoneLocations = true;
        this.core.activate(this.player, 10, this.location);
        this.core.cancel(this.player);
        assertFalse(this.core.isActive(this.player));
        assertEquals(1, this.fixture.events.cancels.size());
        assertEquals(2, this.fixture.glass.calls.size());
    }

    @Test
    void cancelUuidDoesNotClearPausedStateOrGlass() {
        this.fixture.claims.safezoneLocations = true;
        this.core.activate(this.player, 10, this.location);
        this.core.cancel(this.uuid);
        assertTrue(this.core.isActive(this.player));
        assertTrue(this.fixture.glass.calls.isEmpty());
        assertTrue(this.fixture.events.cancels.isEmpty());
    }

    @Test
    void clearPvpProtectionsClearsEverythingWithoutEvents() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        Player other = TimersTestFixture.player(UUID.randomUUID());
        Location otherLocation = mock(Location.class);
        this.fixture.claims.safezoneLocations = true;
        this.core.activate(other, 10, otherLocation);
        this.fixture.claims.safezoneLocations = false;

        this.core.clearPvpProtections();

        assertFalse(this.core.isActive(this.player));
        assertFalse(this.core.isActive(other));
        assertTrue(this.fixture.events.cancels.isEmpty());
        assertEquals(0, this.fixture.executor.activeTaskCount());
    }

    @Test
    void loadPausesAllThenReactivatesOnlineOutsideSafezone() {
        UUID offlineId = UUID.randomUUID();
        UUID safeId = UUID.randomUUID();
        UUID outsideId = UUID.randomUUID();
        Player safe = TimersTestFixture.player(safeId);
        Player outside = TimersTestFixture.player(outsideId);
        Location outsideLocation = mock(Location.class);
        when(outside.getLocation()).thenReturn(outsideLocation);
        this.fixture.players.online.put(safeId, safe);
        this.fixture.players.online.put(outsideId, outside);
        this.fixture.claims.playerResults.put(safeId, true);
        this.fixture.claims.playerResults.put(outsideId, false);
        this.fixture.claims.locationResults.put(outsideLocation, false);

        Map<String, Object> section = new LinkedHashMap<>();
        section.put(offlineId.toString(), 9500L);
        section.put(safeId.toString(), 8000L);
        section.put(outsideId.toString(), 12500L);
        this.file.putSection("PvpProtTimer", section);

        this.core.loadTimer();

        assertEquals(1, this.fixture.events.activations.size());
        assertEquals(outsideId, this.fixture.events.activations.get(0).uuid);
        assertEquals(12, this.fixture.events.activations.get(0).delay);
        assertTrue(this.core.isActive(outside));
        assertEquals(12000L, this.core.getCooldown(outside));
        assertTrue(this.core.isActive(safe));
        assertEquals(8000L, this.core.getCooldown(safe));
        Player offline = TimersTestFixture.player(offlineId);
        assertTrue(this.core.isActive(offline));
        assertEquals(9500L, this.core.getCooldown(offline));
    }

    @Test
    void saveTimerWritesActiveFuturesAndPausedValues() {
        this.fixture.claims.safezoneLocations = false;
        this.core.activate(this.player, 10, this.location);
        this.fixture.executor.advance(3000);

        UUID pausedId = UUID.randomUUID();
        Player paused = TimersTestFixture.player(pausedId);
        Location safeLocation = mock(Location.class);
        when(paused.getLocation()).thenReturn(safeLocation);
        this.fixture.claims.locationResults.put(safeLocation, true);
        this.core.activate(paused, 7, safeLocation);

        this.core.saveTimer();

        Map<String, Object> section = this.file.sectionValues("PvpProtTimer");
        assertEquals(7000L, section.get(this.uuid.toString()));
        assertEquals(7000L, section.get(pausedId.toString()));
    }

    @Test
    void timeLeftUsesMinuteAndHourThresholds() {
        this.fixture.claims.safezoneLocations = true;
        this.core.activate(this.player, 3600, this.location);
        assertEquals("MILLIS_TO_HOURS@3600000", this.core.getTimeLeft(this.player));
        this.core.activate(this.player, 3599, this.location);
        assertEquals("MILLIS_TO_MINUTES@3599000", this.core.getTimeLeft(this.player));
    }
}
