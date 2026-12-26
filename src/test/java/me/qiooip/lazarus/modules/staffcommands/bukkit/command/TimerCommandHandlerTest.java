package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffPlayerTimer;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffPlayerTimers;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimerCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffPlayerTimers timers = new FakeStaffPlayerTimers();
    private final TimerCommandHandler handler = new TimerCommandHandler(this.messages, this.server,
        this.formatting, this.timers);

    private TestSender addSender(String... permissions) {
        return TestSender.player("Admin", permissions);
    }

    private TestSender addTarget() {
        TestSender target = TestSender.player("Target");
        this.server.playersByName.put("Target", target.player());
        return target;
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = this.addSender();
        assertTrue(this.handler.execute(sender.sender(), "timer", new String[] { "Target", "APPLE", "30" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void fewerThanThreeArgumentsSendUsage() {
        TestSender sender = this.addSender("lazarus.timer");
        this.handler.execute(sender.sender(), "timer", new String[0]);
        this.handler.execute(sender.sender(), "timer", new String[] { "Target" });
        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "APPLE" });
        assertEquals(Arrays.asList("P:TIMER_USAGE", "P:TIMER_USAGE", "P:TIMER_USAGE"), sender.messages());
    }

    @Test
    void unknownTargetSendsOfflineMessage() {
        TestSender sender = this.addSender("lazarus.timer");
        this.handler.execute(sender.sender(), "timer", new String[] { "Ghost", "APPLE", "30" });
        assertEquals(Arrays.asList("P:NOT_ONLINE:Ghost"), sender.messages());
        assertTrue(this.timers.lookups.isEmpty());
    }

    @Test
    void unknownTimerNameSendsNotChangeableWithoutParsingDuration() {
        TestSender sender = this.addSender("lazarus.timer");
        this.addTarget();
        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "BOGUS", "30" });
        assertEquals(Arrays.asList("P:TIMER_NOT_CHANGEABLE"), sender.messages());
        assertEquals(Arrays.asList("BOGUS"), this.timers.lookups);
        assertTrue(this.formatting.parseInputs.isEmpty());
    }

    @Test
    void invalidDurationSendsInvalidDurationBeforeCheckingTimerState() {
        TestSender sender = this.addSender("lazarus.timer");
        this.addTarget();
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        this.timers.timers.put("APPLE", timer);
        this.formatting.seconds.put("bad", -1);
        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "APPLE", "bad" });
        assertEquals(Arrays.asList("P:INVALID_DURATION"), sender.messages());
        assertTrue(timer.trace.isEmpty());
        assertEquals(Arrays.asList("bad"), this.formatting.parseInputs);
    }

    @Test
    void validNonPvpTimerActivatesAndSendsBothMessages() {
        TestSender sender = this.addSender("lazarus.timer");
        TestSender target = this.addTarget();
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        this.timers.timers.put("APPLE", timer);
        this.formatting.seconds.put("30", 30);

        assertTrue(this.handler.execute(sender.sender(), "timer", new String[] { "Target", "APPLE", "30" }));

        assertEquals(Arrays.asList("isActive:Target", "activate:Target:30"), timer.trace);
        assertEquals(1, timer.activateCount);
        assertEquals(30, timer.duration);
        assertEquals(Arrays.asList("P:TIMER_CHANGED_SENDER:Target:apple:30"), sender.messages());
        assertEquals(Arrays.asList("P:TIMER_CHANGED:apple:30:Admin"), target.messages());
        assertEquals(0, timer.activatePvpProtCount);
    }

    @Test
    void activeTimerIsCancelledBeforeReactivating() {
        TestSender sender = this.addSender("lazarus.timer");
        this.addTarget();
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        timer.active = true;
        this.timers.timers.put("APPLE", timer);
        this.formatting.seconds.put("30", 30);

        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "APPLE", "30" });

        assertEquals(Arrays.asList("isActive:Target", "cancel:Target", "activate:Target:30"), timer.trace);
        assertEquals(1, timer.activateCount);
    }

    @Test
    void zeroDurationCancelsActiveTimerWithoutActivatingAndStillSendsMessages() {
        TestSender sender = this.addSender("lazarus.timer");
        TestSender target = this.addTarget();
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        timer.active = true;
        this.timers.timers.put("COMBAT", timer);
        this.formatting.seconds.put("0", 0);

        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "COMBAT", "0" });

        assertEquals(Arrays.asList("isActive:Target", "cancel:Target"), timer.trace);
        assertEquals(0, timer.activateCount);
        assertEquals(Arrays.asList("P:TIMER_CHANGED_SENDER:Target:combat:0"), sender.messages());
        assertEquals(Arrays.asList("P:TIMER_CHANGED:combat:0:Admin"), target.messages());
    }

    @Test
    void pvpProtTimerUsesLocationActivationAndCancelsFirstWhenActive() {
        TestSender sender = this.addSender("lazarus.timer");
        TestSender target = this.addTarget();
        Location location = mock(Location.class);
        when(target.player().getLocation()).thenReturn(location);
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        timer.pvpProt = true;
        timer.active = true;
        this.timers.timers.put("PVPPROT", timer);
        this.formatting.seconds.put("45", 45);

        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "PVPPROT", "45" });

        assertEquals(Arrays.asList("isActive:Target", "cancel:Target", "activatePvpProt:Target:45"), timer.trace);
        assertEquals(1, timer.activatePvpProtCount);
        assertEquals(0, timer.activateCount);
        assertEquals(45, timer.duration);
        assertEquals(location, timer.location);
    }

    @Test
    void mixedCaseNameAndTimeArePassedRawAndLowercasedInMessages() {
        TestSender sender = this.addSender("lazarus.timer");
        TestSender target = this.addTarget();
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        this.timers.timers.put("ApPlE", timer);
        this.formatting.seconds.put("5M", 300);

        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "ApPlE", "5M" });

        assertEquals(Arrays.asList("ApPlE"), this.timers.lookups);
        assertEquals(Arrays.asList("5M"), this.formatting.parseInputs);
        assertEquals(Arrays.asList("P:TIMER_CHANGED_SENDER:Target:apple:5m"), sender.messages());
        assertEquals(Arrays.asList("P:TIMER_CHANGED:apple:5m:Admin"), target.messages());
    }

    @Test
    void emptyTargetChangedMessageSkipsNotification() {
        TestSender sender = this.addSender("lazarus.timer");
        TestSender target = this.addTarget();
        FakeStaffPlayerTimer timer = new FakeStaffPlayerTimer();
        this.timers.timers.put("GAPPLE", timer);
        this.formatting.seconds.put("10", 10);
        this.messages.timerChanged = "";

        this.handler.execute(sender.sender(), "timer", new String[] { "Target", "GAPPLE", "10" });

        assertEquals(Arrays.asList("P:TIMER_CHANGED_SENDER:Target:gapple:10"), sender.messages());
        assertTrue(target.messages().isEmpty());
    }

    @Test
    void tabCompletionReturnsTimerNamesOnlyForTwoArgumentsAndPermission() {
        TestSender allowed = TestSender.player("Admin", "lazarus.timer");
        assertEquals(Arrays.asList("APPLE", "COMBAT", "ENDERPEARL", "GAPPLE", "PVPPROT"),
            this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "" }));
        assertEquals(Collections.singletonList("APPLE"),
            this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "a" }));
        assertEquals(Collections.singletonList("PVPPROT"),
            this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "P" }));
        assertEquals(Collections.singletonList("GAPPLE"),
            this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "g" }));
        assertEquals(Collections.singletonList("ENDERPEARL"),
            this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "ender" }));
        assertTrue(this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "z" }).isEmpty());
    }

    @Test
    void tabCompletionFallsBackToDefaultForOtherShapesOrMissingPermission() {
        TestSender allowed = TestSender.player("Admin", "lazarus.timer");
        TestSender denied = TestSender.player("Player");
        assertNull(this.handler.tabComplete(allowed.sender(), "timer", new String[0]));
        assertNull(this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target" }));
        assertNull(this.handler.tabComplete(allowed.sender(), "timer", new String[] { "Target", "APPLE", "x" }));
        assertTrue(this.handler.tabComplete(denied.sender(), "timer", new String[] { "Target", "A" }).isEmpty());
    }
}
