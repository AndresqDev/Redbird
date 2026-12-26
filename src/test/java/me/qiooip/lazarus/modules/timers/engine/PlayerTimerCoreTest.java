package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.support.FakeTimersEvents;
import me.qiooip.lazarus.modules.timers.support.FakeTimersExecutor;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFile;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFormatting;
import me.qiooip.lazarus.modules.timers.support.FakeTimersPersistence;
import me.qiooip.lazarus.modules.timers.support.FakeTimersPlayers;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class PlayerTimerCoreTest {

    private FakeTimersExecutor executor;
    private FakeTimersEvents events;
    private FakeTimersPlayers players;
    private FakeTimersPersistence persistence;
    private FakeTimersFile file;
    private PlayerTimerCore timer;
    private UUID uuid;
    private Player player;

    @BeforeEach
    void setUp() {
        this.executor = new FakeTimersExecutor();
        this.events = new FakeTimersEvents();
        this.players = new FakeTimersPlayers();
        this.persistence = new FakeTimersPersistence();
        this.file = this.persistence.fakeFile();
        this.timer = new PlayerTimerCore(this.executor, this.events, this.players,
            new FakeTimersFormatting(), this.persistence, "TestTimer", 10, false);
        this.timer.expiryMessage("expired");
        this.uuid = UUID.randomUUID();
        this.player = TimersTestFixture.player(this.uuid);
        this.players.online.put(this.uuid, this.player);
    }

    @Test
    void activateIgnoresNonPositiveDelayAndDuplicateWithoutEvents() {
        this.timer.activate(this.player, 0);
        this.timer.activate(this.player, -1);
        assertFalse(this.timer.isActive(this.player));
        assertTrue(this.events.activations.isEmpty());
        assertEquals(0, this.executor.tasks.size());

        this.timer.activate(this.player);
        assertEquals(1, this.events.activations.size());
        assertEquals("TestTimer", this.events.activations.get(0).timerName);
        assertEquals(10, this.events.activations.get(0).delay);
        assertEquals(1, this.executor.tasks.size());

        this.timer.activate(this.player, 5);
        assertEquals(1, this.events.activations.size());
        assertEquals(1, this.executor.tasks.size());
    }

    @Test
    void activateFiresEventBeforeSchedulingAndHonorsCancellation() {
        this.events.cancelActivations = true;
        this.timer.activate(this.player);
        assertFalse(this.timer.isActive(this.player));
        assertEquals(1, this.events.activations.size());
        assertEquals(0, this.executor.tasks.size());
    }

    @Test
    void cancelOnlyActsWhenActiveAndFiresCancelEvent() {
        this.timer.cancel(this.uuid);
        assertTrue(this.events.cancels.isEmpty());

        this.timer.activate(this.player);
        this.timer.cancel(this.uuid);
        assertFalse(this.timer.isActive(this.uuid));
        assertEquals(1, this.events.cancels.size());
        assertEquals("TestTimer", this.events.cancels.get(0).timerName);
        assertTrue(this.executor.tasks.get(0).cancelled);
    }

    @Test
    void expiryFiresEventThenRemovesThenCallbackThenMessage() {
        List<String> trace = new ArrayList<>();
        this.events.onExpire = ignored -> {
            trace.add("event-active=" + this.timer.isActive(this.uuid));
            this.timer.cancel(UUID.randomUUID());
        };
        this.executor.tasks.clear();

        this.timer.activate(this.player, 5, () -> trace.add("callback-active=" + this.timer.isActive(this.uuid)));
        this.executor.advance(4999);
        assertTrue(trace.isEmpty());
        this.executor.advance(1);

        assertEquals("event-active=true", trace.get(0));
        assertEquals("callback-active=false", trace.get(1));
        assertFalse(this.timer.isActive(this.uuid));
        assertEquals(1, this.events.expires.size());
        verify(this.player).sendMessage("expired");
    }

    @Test
    void expiryWithoutCallbackRemovesAndSendsMessage() {
        this.timer.activate(this.player);
        this.executor.advance(10000);
        assertFalse(this.timer.isActive(this.uuid));
        assertEquals(1, this.events.expires.size());
        verify(this.player).sendMessage("expired");
        assertEquals("expire:TestTimer:" + this.uuid, this.events.order.get(1));
    }

    @Test
    void expireEventFailureIsCaughtAndLeavesTimerActive() {
        this.events.throwOnExpire = true;
        List<String> calls = new ArrayList<>();
        this.timer.activate(this.player, 5, () -> calls.add("called"));
        this.executor.advance(5000);
        assertTrue(this.timer.isActive(this.uuid));
        assertTrue(calls.isEmpty());
        verify(this.player, never()).sendMessage("expired");
    }

    @Test
    void callbackFailureIsCaughtAfterRemovalAndSkipsMessage() {
        this.timer.activate(this.player, 5, () -> {
            throw new IllegalStateException("boom");
        });
        this.executor.advance(5000);
        assertFalse(this.timer.isActive(this.uuid));
        verify(this.player, never()).sendMessage("expired");
    }

    @Test
    void messageIsSkippedWhenPlayerOffline() {
        this.timer.activate(this.player);
        this.players.online.remove(this.uuid);
        this.executor.advance(10000);
        assertFalse(this.timer.isActive(this.uuid));
        verify(this.player, never()).sendMessage("expired");
    }

    @Test
    void reactivateCancelsAndActivatesAgain() {
        this.timer.activate(this.player);
        this.timer.reactivate(this.player);
        assertEquals(2, this.events.activations.size());
        assertEquals(1, this.events.cancels.size());
        assertTrue(this.timer.isActive(this.uuid));
    }

    @Test
    void cooldownAndFormattingMatchRemainingDelay() {
        this.timer.format(me.qiooip.lazarus.modules.timers.api.TimersTimeFormat.MILLIS_TO_MINUTES);
        this.timer.activate(this.player);
        this.executor.advance(4000);

        assertEquals(6000L, this.timer.getCooldown(this.player));
        assertEquals("MILLIS_TO_MINUTES@6000", this.timer.getTimeLeft(this.player));
        assertEquals("MILLIS_TO_MINUTES@6000", this.timer.getDynamicTimeLeft(this.player));
        assertEquals(0L, this.timer.getCooldown(TimersTestFixture.player(UUID.randomUUID())));
    }

    @Test
    void loadTimerUsesCastBeforeDivisionAndIgnoresZero() {
        this.timer = new PlayerTimerCore(this.executor, this.events, this.players,
            new FakeTimersFormatting(), this.persistence, "TestTimer", 10, true);
        UUID negativeOverflow = UUID.randomUUID();
        UUID positiveOverflow = UUID.randomUUID();
        UUID zero = UUID.randomUUID();
        Map<String, Object> section = new LinkedHashMap<>();
        section.put(negativeOverflow.toString(), 3_000_000_000L);
        section.put(positiveOverflow.toString(), 5_000_000_000L);
        section.put(zero.toString(), 900L);
        this.file.putSection("TestTimer", section);

        this.timer.loadTimer();

        assertFalse(this.timer.isActive(negativeOverflow));
        assertTrue(this.timer.isActive(positiveOverflow));
        assertEquals(705032, this.events.activations.get(0).delay);
        assertFalse(this.timer.isActive(zero));
        assertEquals(1, this.events.activations.size());
        assertEquals(positiveOverflow, this.events.activations.get(0).uuid);
    }

    @Test
    void loadTimerMissingSectionIsNoOp() {
        this.timer = new PlayerTimerCore(this.executor, this.events, this.players,
            new FakeTimersFormatting(), this.persistence, "TestTimer", 10, true);
        this.timer.loadTimer();
        assertTrue(this.events.activations.isEmpty());
    }

    @Test
    void saveTimerWritesActiveDelaysAndKeepsInactiveKeys() {
        this.timer = new PlayerTimerCore(this.executor, this.events, this.players,
            new FakeTimersFormatting(), this.persistence, "TestTimer", 10, true);
        Map<String, Object> section = new LinkedHashMap<>();
        UUID stale = UUID.randomUUID();
        section.put(stale.toString(), 5000L);
        this.file.putSection("TestTimer", section);

        this.timer.activate(this.player, 20);
        this.executor.advance(4000);
        this.timer.saveTimer();

        Map<String, Object> saved = this.file.sectionValues("TestTimer");
        assertEquals(5000L, saved.get(stale.toString()));
        assertEquals(16000L, saved.get(this.uuid.toString()));
    }

    @Test
    void saveTimerIsNoOpWhenNotPersistable() {
        this.timer.activate(this.player);
        this.timer.saveTimer();
        assertEquals(null, this.file.sectionValues("TestTimer"));
    }

    @Test
    void disableSavesCancelsAndClearsWithoutEvents() {
        this.timer = new PlayerTimerCore(this.executor, this.events, this.players,
            new FakeTimersFormatting(), this.persistence, "TestTimer", 10, true);
        this.timer.activate(this.player);
        Map<String, Object> section = new LinkedHashMap<>();
        this.file.putSection("TestTimer", section);

        this.timer.disable();

        assertFalse(this.timer.isActive(this.uuid));
        assertTrue(this.events.cancels.isEmpty());
        assertEquals(10000L, this.file.sectionValues("TestTimer").get(this.uuid.toString()));
        assertTrue(this.executor.tasks.get(0).cancelled);
    }

    @Test
    void nullCallableFailsAtExpiryNotAtActivation() {
        this.timer.activate(this.player, 5, (Runnable) null);
        assertTrue(this.timer.isActive(this.uuid));
        this.executor.advance(5000);
        assertFalse(this.timer.isActive(this.uuid));
    }
}
