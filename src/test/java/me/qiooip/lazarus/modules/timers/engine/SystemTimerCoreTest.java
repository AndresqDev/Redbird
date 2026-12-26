package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import me.qiooip.lazarus.modules.timers.support.FakeTimersBroadcasts;
import me.qiooip.lazarus.modules.timers.support.FakeTimersEvents;
import me.qiooip.lazarus.modules.timers.support.FakeTimersExecutor;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFile;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFormatting;
import me.qiooip.lazarus.modules.timers.support.FakeTimersPersistence;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SystemTimerCoreTest {

    private FakeTimersExecutor executor;
    private FakeTimersEvents events;
    private FakeTimersBroadcasts broadcasts;
    private FakeTimersPersistence persistence;
    private FakeTimersFile file;
    private SystemTimerCore timer;

    @BeforeEach
    void setUp() {
        this.executor = new FakeTimersExecutor();
        this.events = new FakeTimersEvents();
        this.broadcasts = new FakeTimersBroadcasts();
        this.persistence = new FakeTimersPersistence();
        this.file = this.persistence.fakeFile();
        this.timer = new SystemTimerCore(this.executor, this.events, new FakeTimersFormatting(),
            this.persistence, this.broadcasts, "TestTimer", 10, false);
        this.timer.expiryMessage("finished");
    }

    @Test
    void activateIgnoresNonPositiveDelayAndCancelledEvent() {
        this.timer.activate(0);
        this.timer.activate(-3);
        assertFalse(this.timer.isActive());
        assertTrue(this.events.activations.isEmpty());

        this.events.cancelActivations = true;
        this.timer.activate(5);
        assertFalse(this.timer.isActive());
        assertEquals(1, this.events.activations.size());
        assertEquals(null, this.events.activations.get(0).uuid);
        assertEquals(5, this.events.activations.get(0).delay);
        assertTrue(this.executor.tasks.isEmpty());
    }

    @Test
    void activateDoesNotCheckExistingFutureAndFiresEventsInOrder() {
        this.timer.activate(10);
        this.executor.advance(1000);
        this.timer.activate(5);
        assertEquals(2, this.executor.activeTaskCount());

        this.executor.advance(5000);
        assertFalse(this.timer.isActive());
        assertEquals(1, this.events.expires.size());
        assertEquals(1, this.broadcasts.messages.size());
        assertEquals("finished", this.broadcasts.messages.get(0));

        this.executor.advance(4000);
        assertEquals(2, this.events.expires.size());
        assertEquals(2, this.broadcasts.messages.size());
        assertEquals("expire:TestTimer:null", this.events.order.get(2));
    }

    @Test
    void expirySetsInactiveBeforeBroadcastAndSupportsCallbackWithoutMessage() {
        List<String> trace = new ArrayList<>();
        this.events.onExpire = ignored -> trace.add("event-active=" + this.timer.isActive());
        this.timer.activate(5, () -> trace.add("callback-active=" + this.timer.isActive()));
        this.executor.advance(5000);

        assertEquals("event-active=true", trace.get(0));
        assertEquals("callback-active=false", trace.get(1));
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void cancelOnlyActsWhenActiveAndFiresCancelEvent() {
        this.timer.cancel();
        assertTrue(this.events.cancels.isEmpty());

        this.timer.activate(10);
        this.timer.cancel();
        assertFalse(this.timer.isActive());
        assertEquals(1, this.events.cancels.size());
        assertEquals(null, this.events.cancels.get(0).uuid);
        assertTrue(this.executor.tasks.get(0).cancelled);
    }

    @Test
    void cooldownAndFormattingUseFutureDelay() {
        this.timer.format(TimersTimeFormat.MILLIS_TO_MINUTES);
        this.timer.activate(10);
        this.executor.advance(4000);

        assertEquals(6000L, this.timer.getCooldown(TimeUnit.MILLISECONDS));
        assertEquals(6L, this.timer.getCooldown(TimeUnit.SECONDS));
        assertEquals("MILLIS_TO_MINUTES@6000", this.timer.getTimeLeft());
        assertEquals("MILLIS_TO_MINUTES@6000", this.timer.getDynamicTimeLeft());
        this.timer.cancel();
        assertEquals(0L, this.timer.getCooldown(TimeUnit.MILLISECONDS));
    }

    @Test
    void loadTimerReadsIntegerSecondsAndZeroIsIgnored() {
        this.timer = new SystemTimerCore(this.executor, this.events, new FakeTimersFormatting(),
            this.persistence, this.broadcasts, "TestTimer", 10, true);
        this.file.putValue("TestTimer", 0);
        this.timer.loadTimer();
        assertFalse(this.timer.isActive());

        this.file.putValue("TestTimer", 7);
        this.timer.loadTimer();
        assertTrue(this.timer.isActive());
        assertEquals(7, this.events.activations.get(0).delay);
        assertEquals(7000L, this.timer.getCooldown(TimeUnit.MILLISECONDS));
    }

    @Test
    void saveTimerWritesTruncatedSecondsWhenActiveAndRemovesWhenInactive() {
        this.timer = new SystemTimerCore(this.executor, this.events, new FakeTimersFormatting(),
            this.persistence, this.broadcasts, "TestTimer", 10, true);
        this.file.putValue("TestTimer", 99);

        this.timer.saveTimer();
        assertEquals(null, this.file.value("TestTimer"));

        this.timer.activate(10);
        this.executor.advance(2500);
        this.timer.saveTimer();
        assertEquals(7L, this.file.value("TestTimer"));
    }

    @Test
    void disableSavesThenCancelsFiringCancelEvent() {
        this.timer = new SystemTimerCore(this.executor, this.events, new FakeTimersFormatting(),
            this.persistence, this.broadcasts, "TestTimer", 10, true);
        this.timer.activate(10);
        this.executor.advance(3000);
        this.timer.disable();

        assertFalse(this.timer.isActive());
        assertEquals(7L, this.file.value("TestTimer"));
        assertEquals(1, this.events.cancels.size());
        assertTrue(this.executor.tasks.get(0).cancelled);
    }

    @Test
    void expireEventFailureIsCaughtAndLeavesTimerActive() {
        this.events.throwOnExpire = true;
        this.timer.activate(5);
        this.executor.advance(5000);
        assertTrue(this.timer.isActive());
        assertTrue(this.broadcasts.messages.isEmpty());
    }
}
