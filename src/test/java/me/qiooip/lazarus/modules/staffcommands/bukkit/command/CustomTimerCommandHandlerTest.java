package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffCustomTimers;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomTimerCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffCustomTimers timers = new FakeStaffCustomTimers();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final CustomTimerCommandHandler handler = new CustomTimerCommandHandler(this.messages,
        this.timers, this.formatting);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "customtimer", new String[0]));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void noArgumentsSendUsageLines() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        assertTrue(this.handler.execute(sender.sender(), "customtimer", new String[0]));
        assertEquals(Arrays.asList("CT_USAGE_1", "CT_USAGE_2"), sender.messages());
    }

    @Test
    void listWithoutExtraArgumentsDelegatesToTimerManager() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        assertTrue(this.handler.execute(sender.sender(), "customtimer", new String[] { "LIST" }));
        assertEquals(Arrays.asList("list"), this.timers.trace);
        assertSame(sender.sender(), this.timers.listedBy);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void listWithThreeArgumentsStillDelegates() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        this.handler.execute(sender.sender(), "customtimer", new String[] { "list", "a", "b" });
        assertEquals(Arrays.asList("list"), this.timers.trace);
    }

    @Test
    void cancelAndStopDelegateAndReportWhenMissing() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        this.timers.cancelResult = true;
        this.handler.execute(sender.sender(), "customtimer", new String[] { "cancel", "Alpha" });
        this.handler.execute(sender.sender(), "customtimer", new String[] { "STOP", "Beta", "ignored" });
        this.timers.cancelResult = false;
        this.handler.execute(sender.sender(), "customtimer", new String[] { "cancel", "Gamma" });

        assertEquals(Arrays.asList("cancel:Alpha", "cancel:Beta", "cancel:Gamma"), this.timers.trace);
        assertEquals(Arrays.asList("P:CT_NOT_RUNNING:Gamma"), sender.messages());
    }

    @Test
    void cancelWithoutNameSendsUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        this.handler.execute(sender.sender(), "customtimer", new String[] { "cancel" });
        assertEquals(Arrays.asList("CT_USAGE_1", "CT_USAGE_2"), sender.messages());
        assertTrue(this.timers.trace.isEmpty());
    }

    @Test
    void startWithInvalidDurationSendsInvalidDuration() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        this.formatting.seconds.put("bad", -1);
        String[] args = new String[] { "start", "Alpha", "Placeholder", "bad" };
        this.handler.execute(sender.sender(), "customtimer", args);
        assertEquals(Arrays.asList("P:INVALID_DURATION"), sender.messages());
        assertEquals(Arrays.asList("bad"), this.formatting.parseInputs);
        assertTrue(this.timers.trace.isEmpty());
    }

    @Test
    void startParsesLastArgumentAndDelegatesOriginalArgs() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        this.formatting.seconds.put("5m", 300);
        String[] args = new String[] { "START", "Alpha", "&cPlaceholder", "with", "space", "5M" };
        this.formatting.seconds.put("5M", 300);
        this.handler.execute(sender.sender(), "customtimer", args);

        assertEquals(Arrays.asList("activate:300"), this.timers.trace);
        assertSame(sender.sender(), this.timers.activatedBy);
        assertSame(args, this.timers.activatedArgs);
        assertEquals(300, this.timers.activatedDuration);
        assertEquals(Arrays.asList("5M"), this.formatting.parseInputs);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void nonStartWithFourArgumentsSendsUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.customtimer");
        this.handler.execute(sender.sender(), "customtimer", new String[] { "other", "a", "b", "c" });
        assertEquals(Arrays.asList("CT_USAGE_1", "CT_USAGE_2"), sender.messages());
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.customtimer").sender(), "customtimer", new String[] { "x" }));
    }
}
