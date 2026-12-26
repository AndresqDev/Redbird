package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffScheduler;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;

class ViewDistanceCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffScheduler scheduler = new FakeStaffScheduler();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final ViewDistanceCommandHandler handler = new ViewDistanceCommandHandler(this.messages, this.server,
        this.scheduler, this.formatting);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "viewdistance", new String[] { "5" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void noArgumentsSendUsageWithCurrentViewDistance() {
        this.server.viewDistance = 7;
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        assertTrue(this.handler.execute(sender.sender(), "viewdistance", new String[0]));
        assertEquals(Arrays.asList("VD_USAGE:7", "VD_USAGE_2"), sender.messages());
        assertTrue(this.server.serverViewDistances.isEmpty());
        assertTrue(this.scheduler.schedules.isEmpty());
    }

    @Test
    void invalidNumberSendsInvalidNumber() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        assertTrue(this.handler.execute(sender.sender(), "viewdistance", new String[] { "5x" }));
        assertEquals(Arrays.asList("P:INVALID_NUMBER"), sender.messages());
        assertTrue(this.server.serverViewDistances.isEmpty());
    }

    @Test
    void taskAppliesViewDistanceToServerAndEachOnlinePlayerThenFinishes() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        TestSender first = TestSender.player("First");
        TestSender second = TestSender.player("Second");
        this.server.online.addAll(Arrays.asList(first.player(), second.player()));
        this.server.playersByUuid.put(first.uuid(), first.player());
        this.server.playersByUuid.put(second.uuid(), second.player());

        assertTrue(this.handler.execute(sender.sender(), "viewdistance", new String[] { "-6" }));

        assertEquals(Collections.singletonList(6), this.server.serverViewDistances);
        assertEquals(3, this.server.onlineCalls);
        assertEquals(1, this.scheduler.schedules.size());
        FakeStaffScheduler.Schedule schedule = this.scheduler.schedules.get(0);
        assertEquals(0L, schedule.delayTicks);
        assertEquals(1L, schedule.periodTicks);
        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2"), sender.messages());
        assertTrue(this.server.playerViewDistances.isEmpty());

        this.scheduler.runTick();
        assertEquals(Collections.singletonList("First:6"), this.server.playerViewDistances);
        assertFalse(schedule.cancelled);

        this.scheduler.runTick();
        assertEquals(Arrays.asList("First:6", "Second:6"), this.server.playerViewDistances);
        assertFalse(schedule.cancelled);

        this.scheduler.runTick();
        assertTrue(schedule.cancelled);
        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2", "P:VD_FINISHED"), sender.messages());
    }

    @Test
    void runningTaskRejectsAnotherExecutionUntilFinished() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        TestSender online = TestSender.player("Online");
        this.server.online.add(online.player());
        this.server.playersByUuid.put(online.uuid(), online.player());

        this.handler.execute(sender.sender(), "viewdistance", new String[] { "6" });
        this.handler.execute(sender.sender(), "viewdistance", new String[] { "4" });

        assertEquals(Collections.singletonList(6), this.server.serverViewDistances);
        assertEquals(1, this.scheduler.schedules.size());
        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2", "P:VD_RUNNING"), sender.messages());

        this.scheduler.runTick();
        this.scheduler.runTick();

        this.handler.execute(sender.sender(), "viewdistance", new String[] { "4" });
        assertEquals(Arrays.asList(6, 4), this.server.serverViewDistances);
        assertEquals(2, this.scheduler.schedules.size());
        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2", "P:VD_RUNNING", "P:VD_FINISHED",
            "VD_STARTED:0", "VD_STARTED_2"), sender.messages());
    }

    @Test
    void offlinePlayersAreSkippedWhenApplyingViewDistance() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        TestSender online = TestSender.player("Online");
        TestSender offline = TestSender.player("Offline");
        this.server.online.addAll(Arrays.asList(online.player(), offline.player()));
        this.server.playersByUuid.put(online.uuid(), online.player());

        this.handler.execute(sender.sender(), "viewdistance", new String[] { "5" });
        this.scheduler.runTick();
        this.scheduler.runTick();
        this.scheduler.runTick();

        assertEquals(Collections.singletonList("Online:5"), this.server.playerViewDistances);
        assertTrue(this.scheduler.schedules.get(0).cancelled);
    }

    @Test
    void emptyOnlineListFinishesOnFirstTickAndEstimatesZeroSeconds() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        this.handler.execute(sender.sender(), "viewdistance", new String[] { "5" });

        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2"), sender.messages());
        assertEquals(1, this.scheduler.schedules.size());

        this.scheduler.runTick();

        assertTrue(this.scheduler.schedules.get(0).cancelled);
        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2", "P:VD_FINISHED"), sender.messages());
        assertTrue(this.server.playerViewDistances.isEmpty());
    }

    @Test
    void estimatedSecondsUsesIntegerDivisionByTwenty() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        TestSender online = TestSender.player("Online");
        this.server.online.addAll(Collections.nCopies(39, online.player()));

        this.handler.execute(sender.sender(), "viewdistance", new String[] { "5" });

        assertEquals(Arrays.asList("VD_STARTED:1", "VD_STARTED_2"), sender.messages());
    }

    @Test
    void failureToSendFinishedMessageLeavesTaskMarkedRunning() {
        TestSender sender = TestSender.player("Admin", "lazarus.viewdistance");
        doAnswer(invocation -> {
            String message = invocation.getArgument(0);
            if("P:VD_FINISHED".equals(message)) {
                throw new IllegalStateException("boom");
            }
            sender.messages().add(message);
            return null;
        }).when(sender.player()).sendMessage(anyString());

        this.handler.execute(sender.sender(), "viewdistance", new String[] { "5" });
        assertThrows(IllegalStateException.class, this.scheduler::runTick);
        assertTrue(this.scheduler.schedules.get(0).cancelled);

        this.handler.execute(sender.sender(), "viewdistance", new String[] { "3" });
        assertEquals(1, this.scheduler.schedules.size());
        assertEquals(Collections.singletonList(5), this.server.serverViewDistances);
        assertEquals(Arrays.asList("VD_STARTED:0", "VD_STARTED_2", "P:VD_RUNNING"), sender.messages());
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Admin", "lazarus.viewdistance").sender(), "viewdistance",
            new String[] { "" }));
    }
}
