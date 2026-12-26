package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffSaleTimers;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SaleCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffSaleTimers timers = new FakeStaffSaleTimers();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffBroadcasts broadcasts = new FakeStaffBroadcasts();
    private final SaleCommandHandler handler = new SaleCommandHandler(this.messages, this.timers,
        this.formatting, this.broadcasts);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "sale", new String[0]));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void fewerThanTwoArgumentsSendUsage() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.handler.execute(sender.sender(), "sale", new String[0]);
        this.handler.execute(sender.sender(), "sale", new String[] { "start" });
        assertEquals(Arrays.asList("SALE_USAGE_1", "SALE_USAGE_2", "SALE_USAGE_1", "SALE_USAGE_2"),
            sender.messages());
    }

    @Test
    void stopWithUnknownTypeSendsUsage() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.handler.execute(sender.sender(), "sale", new String[] { "stop", "bogus" });
        assertEquals(Arrays.asList("SALE_USAGE_1", "SALE_USAGE_2"), sender.messages());
        assertTrue(this.timers.trace.isEmpty());
    }

    @Test
    void startWithUnknownTypeSendsUsage() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.handler.execute(sender.sender(), "sale", new String[] { "start", "bogus", "10" });
        assertEquals(Arrays.asList("SALE_USAGE_1", "SALE_USAGE_2"), sender.messages());
        assertTrue(this.timers.trace.isEmpty());
    }

    @Test
    void unmatchedArgumentShapesFallThroughSilently() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.handler.execute(sender.sender(), "sale", new String[] { "start", "STORE" });
        this.handler.execute(sender.sender(), "sale", new String[] { "stop", "STORE", "extra" });
        this.handler.execute(sender.sender(), "sale", new String[] { "other", "value" });
        this.handler.execute(sender.sender(), "sale", new String[] { "stop", "STORE", "extra", "more" });
        assertTrue(sender.messages().isEmpty());
        assertTrue(this.timers.trace.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void startingWhenActiveSendsAlreadyRunning() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.timers.active.put("Store", true);
        this.handler.execute(sender.sender(), "sale", new String[] { "START", "store", "10" });

        assertEquals(Arrays.asList("P:SALE_RUNNING:Store"), sender.messages());
        assertEquals(Arrays.asList("isActive:Store"), this.timers.trace);
        assertTrue(this.formatting.parseInputs.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void startingWithInvalidDurationSendsInvalidDuration() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.formatting.seconds.put("bad", -1);
        this.handler.execute(sender.sender(), "sale", new String[] { "start", "KEY", "bad" });

        assertEquals(Arrays.asList("P:INVALID_DURATION"), sender.messages());
        assertEquals(Arrays.asList("isActive:Key"), this.timers.trace);
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void startActivatesTimerThenBroadcastsStartedWithoutPrefix() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.formatting.seconds.put("10m", 600);
        this.timers.timeLefts.put("Store", "00:10");
        this.handler.execute(sender.sender(), "sale", new String[] { "START", "STORE", "10m" });

        assertEquals(Arrays.asList("isActive:Store", "activate:Store:600", "timeLeft:Store"),
            this.timers.trace);
        assertEquals(Arrays.asList("SALE_STARTED:Store:00:10"), this.broadcasts.messages);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void startKeySaleUsesKeyNames() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.formatting.seconds.put("5", 5);
        this.handler.execute(sender.sender(), "sale", new String[] { "start", "KEY", "5" });

        assertEquals(Arrays.asList("isActive:Key", "activate:Key:5", "timeLeft:Key"), this.timers.trace);
        assertEquals(Collections.singletonList("SALE_STARTED:Key:TIME(Key)"), this.broadcasts.messages);
    }

    @Test
    void stopWhenNotRunningSendsNotRunning() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.handler.execute(sender.sender(), "sale", new String[] { "STOP", "key" });

        assertEquals(Arrays.asList("P:SALE_NOT_RUNNING:Key"), sender.messages());
        assertEquals(Arrays.asList("isActive:Key"), this.timers.trace);
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void stopCancelsTimerAndBroadcastsWithPrefix() {
        TestSender sender = TestSender.player("Admin", "lazarus.sale");
        this.timers.active.put("Store", true);
        this.handler.execute(sender.sender(), "sale", new String[] { "stop", "STORE" });

        assertEquals(Arrays.asList("isActive:Store", "cancel:Store"), this.timers.trace);
        assertEquals(Arrays.asList("P:SALE_STOPPED:Store:Admin"), this.broadcasts.messages);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Admin", "lazarus.sale").sender(), "sale", new String[] { "" }));
    }
}
