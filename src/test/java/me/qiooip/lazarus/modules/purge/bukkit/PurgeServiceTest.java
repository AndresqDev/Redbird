package me.qiooip.lazarus.modules.purge.bukkit;

import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import me.qiooip.lazarus.modules.purge.support.FakePurgeBroadcasts;
import me.qiooip.lazarus.modules.purge.support.FakePurgeFormatter;
import me.qiooip.lazarus.modules.purge.support.FakePurgeMessages;
import me.qiooip.lazarus.modules.purge.support.FakePurgeTimers;
import me.qiooip.lazarus.modules.purge.support.TestPurgePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PurgeServiceTest {

    private FakePurgeMessages messages;
    private FakePurgeFormatter formatter;
    private FakePurgeTimers timers;
    private FakePurgeBroadcasts broadcasts;
    private PurgeService service;
    private TestPurgePlayer sender;

    @BeforeEach
    void setUp() {
        this.messages = new FakePurgeMessages();
        this.formatter = new FakePurgeFormatter();
        this.timers = new FakePurgeTimers();
        this.broadcasts = new FakePurgeBroadcasts();
        this.service = new PurgeService(this.messages, this.formatter, this.timers, this.broadcasts);
        this.sender = new TestPurgePlayer("Admin");
    }

    @Test
    void isActiveDelegatesToPurgeTimerCheck() {
        assertFalse(this.service.isActive());
        this.timers.purgeActive = true;
        assertTrue(this.service.isActive());
        assertEquals(2, this.timers.purgeActiveChecks);
    }

    @Test
    void startPrePurgeWhenActiveSendsAlreadyRunningAndDoesNothing() {
        this.timers.preTaskOrActive = true;

        this.service.startPrePurgeTask(this.sender.asPlayer(), 10, 20);

        assertEquals(Collections.singletonList("P" + PurgeMessage.PURGE_ALREADY_RUNNING),
            this.sender.messages());
        assertEquals(0, this.timers.activateInitialDelayCalls);
        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(0, this.formatter.calls);
    }

    @Test
    void startPrePurgeActivatesTimerAndBroadcastsFormattedTime() {
        this.service.startPrePurgeTask(this.sender.asPlayer(), 3600, 120);

        assertEquals(1, this.timers.activateInitialDelayCalls);
        assertEquals(3600, this.timers.initialDelay);
        assertEquals(120, this.timers.initialPurgeDuration);
        assertEquals(1, this.formatter.calls);
        assertEquals(Collections.singletonList(PurgeMessage.PURGE_STARTED.name()
            .replace("<time>", "F:3600")), this.broadcasts.messages);
        assertTrue(this.sender.messages().isEmpty());
    }

    @Test
    void startPurgeActivatesPurgeTimerAndBroadcastsFormattedTime() {
        this.service.startPurge(60);

        assertEquals(1, this.timers.activatePurgeCalls);
        assertEquals(60, this.timers.purgeDelay);
        assertEquals(1, this.formatter.calls);
        assertEquals(Collections.singletonList(PurgeMessage.PURGE_BROADCAST_START.name()
            .replace("<time>", "F:60")), this.broadcasts.messages);
        assertTrue(this.sender.messages().isEmpty());
    }

    @Test
    void stopPurgeWhenNotRunningSendsMessageAndDoesNotCancelOrBroadcast() {
        this.service.stopPurge(this.sender.asPlayer());

        assertEquals(Collections.singletonList("P" + PurgeMessage.PURGE_NOT_RUNNING),
            this.sender.messages());
        assertEquals(0, this.timers.cancelCalls);
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void stopPurgeActiveCancelsAndBroadcastsStop() {
        this.timers.preTaskOrActive = true;

        this.service.stopPurge(this.sender.asPlayer());

        assertEquals(1, this.timers.cancelCalls);
        assertEquals(Collections.singletonList(PurgeMessage.PURGE_BROADCAST_STOP.name()),
            this.broadcasts.messages);
        assertTrue(this.sender.messages().isEmpty());

        this.timers.preTaskOrActive = false;
        this.service.stopPurge(this.sender.asPlayer());
        assertEquals(Collections.singletonList("P" + PurgeMessage.PURGE_NOT_RUNNING),
            this.sender.messages());
        assertEquals(1, this.timers.cancelCalls);
    }

    @Test
    void messagesAndFormatterAreReadLive() {
        this.messages.prefix = "X";
        this.messages.put(PurgeMessage.PURGE_ALREADY_RUNNING, "busy");
        this.timers.preTaskOrActive = true;
        this.service.startPrePurgeTask(this.sender.asPlayer(), 5, 10);
        assertEquals(Collections.singletonList("Xbusy"), this.sender.messages());

        this.timers.preTaskOrActive = false;
        this.messages.put(PurgeMessage.PURGE_STARTED, "start <time>");
        this.formatter.prefix = "G:";
        this.service.startPrePurgeTask(this.sender.asPlayer(), 5, 10);
        assertEquals(Collections.singletonList("start G:5"), this.broadcasts.messages);
    }
}
