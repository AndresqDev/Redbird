package me.qiooip.lazarus.modules.reboot.bukkit;

import me.qiooip.lazarus.modules.reboot.support.FakeRebootBroadcasts;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootMessages;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootScheduler;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootServer;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootTime;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RebootServiceTest {

    private FakeRebootMessages messages;
    private FakeRebootTime time;
    private FakeRebootBroadcasts broadcasts;
    private FakeRebootScheduler scheduler;
    private FakeRebootServer server;
    private RebootService service;

    @BeforeEach
    void setUp() {
        this.messages = new FakeRebootMessages();
        this.time = new FakeRebootTime();
        this.broadcasts = new FakeRebootBroadcasts();
        this.scheduler = new FakeRebootScheduler();
        this.server = new FakeRebootServer();
        this.service = new RebootService(this.messages, this.time, this.broadcasts,
            this.scheduler, this.server);
    }

    @Test
    void startSchedulesAsyncTaskAtZeroDelayAndTwentyTickPeriodAndBroadcasts() {
        this.service.startReboot(60);

        assertTrue(this.service.isRebooting());
        assertEquals(Arrays.asList("broadcast-one:D60000", "broadcast-two:D60000"),
            this.broadcasts.sent);
        assertEquals(1, this.scheduler.scheduled.size());
        FakeRebootScheduler.Scheduled scheduled = this.scheduler.lastScheduled();
        assertEquals(0L, scheduled.delayTicks);
        assertEquals(20L, scheduled.periodTicks);
        assertFalse(scheduled.handle.canceled);
        assertEquals("S60", this.service.getScoreboardEntry());
    }

    @Test
    void tickDecrementsBroadcastsOnlyAtLegacyThresholdsAndCompletesAtZero() {
        this.messages.broadcast = Collections.singletonList("time:<time>");
        Player first = mock(Player.class);
        Player second = mock(Player.class);
        when(first.getName()).thenReturn("First");
        when(second.getName()).thenReturn("Second");
        this.server.addPlayers(first, second);
        this.service.startReboot(61);
        assertEquals(Collections.singletonList("time:D61000"), this.broadcasts.sent);

        for(int remaining = 60; remaining >= 1; remaining--) {
            this.scheduler.runAsync();
            assertEquals("S" + remaining, this.service.getScoreboardEntry());
        }

        assertEquals(Arrays.asList("time:D61000", "time:D60000", "time:D45000",
            "time:D30000", "time:D15000", "time:D10000", "time:D9000", "time:D8000",
            "time:D7000", "time:D6000", "time:D5000", "time:D4000", "time:D3000",
            "time:D2000", "time:D1000"), this.broadcasts.sent);
        assertFalse(this.scheduler.lastScheduled().handle.canceled);
        assertTrue(this.scheduler.syncActions.isEmpty());
        assertTrue(this.scheduler.syncLaterActions.isEmpty());

        this.scheduler.runAsync();

        assertTrue(this.scheduler.lastScheduled().handle.canceled);
        assertEquals("S0", this.service.getScoreboardEntry());
        assertTrue(this.service.isRebooting());
        assertEquals(1, this.scheduler.syncActions.size());
        assertEquals(1, this.scheduler.syncLaterActions.size());
        assertEquals(20L, this.scheduler.syncLaterActions.get(0).delayTicks);
        assertTrue(this.server.events.isEmpty());

        this.scheduler.runAllSync();
        assertEquals(Arrays.asList("kick:First:kick-reason", "kick:Second:kick-reason",
            "script"), this.server.events);
        this.scheduler.runAllSyncLater();
        assertEquals(Arrays.asList("kick:First:kick-reason", "kick:Second:kick-reason",
            "script", "shutdown"), this.server.events);
    }

    @Test
    void cancelCancelsHandleClearsStateBroadcastsCanceledAndLaterFailsLikeLegacy() {
        this.service.startReboot(120);
        this.broadcasts.sent.clear();
        FakeRebootScheduler.Handle handle = this.scheduler.lastScheduled().handle;

        this.service.cancelReboot();

        assertTrue(handle.canceled);
        assertEquals(1, handle.cancelCalls);
        assertFalse(this.service.isRebooting());
        assertEquals(Arrays.asList("canceled-one", "canceled-two"), this.broadcasts.sent);
        assertThrows(NullPointerException.class, () -> this.service.getScoreboardEntry());
        assertThrows(NullPointerException.class, this.service::cancelReboot);
        assertEquals(1, handle.cancelCalls);
    }

    @Test
    void tickBeforeThresholdDoesNotBroadcastAndMultipleRunsCountDown() {
        this.messages.broadcast = Collections.singletonList("time:<time>");
        this.service.startReboot(16);
        this.scheduler.runAsync();
        assertEquals(Arrays.asList("time:D16000", "time:D15000"), this.broadcasts.sent);
        this.scheduler.runAsync();
        assertEquals(2, this.broadcasts.sent.size());
        assertEquals("S14", this.service.getScoreboardEntry());
    }

    @Test
    void tickAtOneBroadcastsAndNextTickCompletes() {
        this.messages.broadcast = Collections.singletonList("time:<time>");
        this.service.startReboot(2);
        this.scheduler.runAsync();
        assertEquals(Arrays.asList("time:D2000", "time:D1000"), this.broadcasts.sent);
        this.scheduler.runAsync();
        assertEquals(Arrays.asList("time:D2000", "time:D1000"), this.broadcasts.sent);
        assertTrue(this.scheduler.lastScheduled().handle.canceled);
        assertEquals(1, this.scheduler.syncActions.size());
    }
}
