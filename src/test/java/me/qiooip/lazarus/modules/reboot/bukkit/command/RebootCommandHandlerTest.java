package me.qiooip.lazarus.modules.reboot.bukkit.command;

import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.reboot.api.RebootMessage;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootMessages;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootTime;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RebootCommandHandlerTest {

    private RebootApi api;
    private FakeRebootMessages messages;
    private FakeRebootTime time;
    private RebootCommandHandler handler;
    private CommandSender sender;
    private List<String> sent;

    @BeforeEach
    void setUp() {
        this.api = mock(RebootApi.class);
        this.messages = new FakeRebootMessages();
        this.time = new FakeRebootTime();
        this.handler = new RebootCommandHandler(this.api, this.messages, this.time);
        this.sender = mock(CommandSender.class);
        this.sent = new ArrayList<>();
        doAnswer(invocation -> {
            this.sent.add(invocation.getArgument(0));
            return null;
        }).when(this.sender).sendMessage(anyString());
        when(this.sender.hasPermission("lazarus.reboot")).thenReturn(true);
    }

    @Test
    void missingPermissionSendsNoPermissionAndDoesNothing() {
        when(this.sender.hasPermission("lazarus.reboot")).thenReturn(false);
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "start", "60" }));
        assertEquals(Arrays.asList("PCOMMANDS_NO_PERMISSION"), this.sent);
        verify(this.api, never()).isRebooting();
        verify(this.api, never()).startReboot(60);
        verify(this.api, never()).cancelReboot();
        assertEquals(0, this.time.parseCalls);
    }

    @Test
    void usageIsSentForNoArgsUnknownAndMissingStartTime() {
        when(this.api.isRebooting()).thenReturn(true);
        assertTrue(this.handler.execute(this.sender, "reboot", new String[0]));
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "bogus", "x" }));
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "start" }));
        assertEquals(Arrays.asList("usage-one", "usage-two", "usage-one", "usage-two",
            "usage-one", "usage-two"), this.sent);
        verify(this.api, never()).startReboot(60);
        verify(this.api, never()).cancelReboot();
        assertEquals(0, this.time.parseCalls);
    }

    @Test
    void stopAndCancelRejectWhenNotRunning() {
        when(this.api.isRebooting()).thenReturn(false);
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "stop" }));
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "CANCEL", "extra" }));
        assertEquals(Arrays.asList("PNOT_RUNNING", "PNOT_RUNNING"), this.sent);
        verify(this.api, never()).cancelReboot();
        verify(this.api, times(2)).isRebooting();
    }

    @Test
    void stopAndCancelAliasesDelegateWhenRunning() {
        when(this.api.isRebooting()).thenReturn(true);
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "stop" }));
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "CaNcEl", "extra" }));
        assertEquals(0, this.sent.size());
        verify(this.api, times(2)).cancelReboot();
        verify(this.api, times(2)).isRebooting();
    }

    @Test
    void startWhileRunningSendsAlreadyRunningWithoutParsing() {
        when(this.api.isRebooting()).thenReturn(true);
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "START", "60", "extra" }));
        assertEquals(Arrays.asList("PALREADY_RUNNING"), this.sent);
        assertEquals(0, this.time.parseCalls);
        verify(this.api, never()).startReboot(60);
    }

    @Test
    void startWithInvalidDurationSendsInvalidDurationWithoutStarting() {
        when(this.api.isRebooting()).thenReturn(false);
        this.time.invalid = true;
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "start", "bad", "extra" }));
        assertEquals(Arrays.asList("PCOMMANDS_INVALID_DURATION"), this.sent);
        assertEquals("bad", this.time.lastParsed);
        assertEquals(1, this.time.parseCalls);
        verify(this.api, never()).startReboot(60);
    }

    @Test
    void startWithValidDurationStartsRebootAndIgnoresExtraArgs() {
        when(this.api.isRebooting()).thenReturn(false);
        this.time.parsedSeconds = 75;
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "START", "75", "extra" }));
        assertEquals(0, this.sent.size());
        assertEquals("75", this.time.lastParsed);
        assertEquals(1, this.time.parseCalls);
        verify(this.api).startReboot(75);
        verify(this.api, never()).cancelReboot();
    }

    @Test
    void restartingAfterCancelUsesFreshIsRebootingState() {
        when(this.api.isRebooting()).thenReturn(false);
        this.time.parsedSeconds = 30;
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "start", "30" }));
        verify(this.api).startReboot(30);
        when(this.api.isRebooting()).thenReturn(true);
        assertTrue(this.handler.execute(this.sender, "reboot", new String[] { "cancel" }));
        verify(this.api).cancelReboot();
    }

    @Test
    void tabCompleteReturnsNull() {
        assertNull(this.handler.tabComplete(this.sender, "reboot", new String[0]));
        assertNull(this.handler.tabComplete(this.sender, "reboot", new String[] { "start", "1" }));
    }
}
