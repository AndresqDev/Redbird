package me.qiooip.lazarus.modules.sotw.bukkit.command;

import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwMessages;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwScheduler;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwSettings;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwTime;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class SotwCommandHandlerTest {

    private SotwApi api;
    private FakeSotwTimers timers;
    private FakeSotwSettings settings;
    private FakeSotwScheduler scheduler;
    private FakeSotwMessages messages;
    private FakeSotwTime time;
    private SotwCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.api = mock(SotwApi.class);
        this.timers = new FakeSotwTimers();
        this.settings = new FakeSotwSettings();
        this.scheduler = new FakeSotwScheduler();
        this.messages = new FakeSotwMessages();
        this.time = new FakeSotwTime();
        this.handler = new SotwCommandHandler(this.api, this.timers, this.settings,
            this.scheduler, this.messages, this.time);
    }

    private CommandSender sender(boolean admin, List<String> sent) {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission("lazarus.sotw")).thenReturn(admin);
        this.capture(sender, sent);
        return sender;
    }

    private Player player(boolean admin, boolean enable, List<String> sent) {
        Player player = mock(Player.class);
        when(player.hasPermission("lazarus.sotw")).thenReturn(admin);
        when(player.hasPermission("lazarus.sotw.enable")).thenReturn(enable);
        this.capture(player, sent);
        return player;
    }

    private void capture(CommandSender sender, List<String> sent) {
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(anyString());
    }

    private ConsoleCommandSender console() {
        return mock(ConsoleCommandSender.class);
    }

    @Test
    void usageDependsOnAdminPermissionForNoArgsUnknownAndExtraNonStart() {
        List<String> adminSent = new ArrayList<>();
        CommandSender admin = this.sender(true, adminSent);

        assertTrue(this.handler.execute(admin, "sotw", new String[0]));
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "unknown" }));
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "stop", "extra" }));
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "STOP", "extra" }));

        assertEquals(Arrays.asList("admin1", "admin2", "admin1", "admin2",
            "admin1", "admin2", "admin1", "admin2"), adminSent);
        verify(this.api, never()).stopSotwTimer(admin);
        assertEquals(0, this.time.parseCalls);

        List<String> playerSent = new ArrayList<>();
        CommandSender player = this.sender(false, playerSent);

        assertTrue(this.handler.execute(player, "sotw", new String[0]));
        assertTrue(this.handler.execute(player, "sotw", new String[] { "unknown" }));
        assertTrue(this.handler.execute(player, "sotw", new String[] { "start" }));
        assertTrue(this.handler.execute(player, "sotw", new String[] { "stop" }));
        assertTrue(this.handler.execute(player, "sotw", new String[] { "hideplayers" }));
        assertTrue(this.handler.execute(player, "sotw", new String[] { "start", "5" }));

        assertEquals(Arrays.asList("player1", "player2", "player1", "player2",
            "Pno-perm", "Pno-perm", "Pno-perm", "Pno-perm"), playerSent);
        assertTrue(this.timers.activations.isEmpty());
        assertTrue(this.scheduler.tasks.isEmpty());
        verify(this.api, never()).startSotwTimer(any(CommandSender.class), org.mockito.ArgumentMatchers.anyInt());
    }

    @Test
    void extraArgumentsForNonStartSendAdminUsage() {
        List<String> sent = new ArrayList<>();
        CommandSender admin = this.sender(true, sent);

        assertTrue(this.handler.execute(admin, "sotw", new String[] { "bogus", "argument" }));
        assertEquals(Arrays.asList("admin1", "admin2"), sent);
        assertEquals(0, this.time.parseCalls);
    }

    @Test
    void singleArgStartUsesLiveDefaultMinutesAndStopDelegates() {
        List<String> sent = new ArrayList<>();
        CommandSender admin = this.sender(true, sent);

        this.settings.defaultMinutes = 3;
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "start" }));
        verify(this.api).startSotwTimer(admin, 180);

        this.settings.defaultMinutes = 0;
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "START" }));
        verify(this.api).startSotwTimer(admin, 0);

        assertTrue(this.handler.execute(admin, "sotw", new String[] { "stop" }));
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "STOP" }));
        verify(this.api, org.mockito.Mockito.times(2)).stopSotwTimer(admin);
        assertTrue(sent.isEmpty());
        assertEquals(0, this.time.parseCalls);
    }

    @Test
    void hideplayersSchedulesAsyncToggleWithoutCallingApiImmediately() {
        List<String> sent = new ArrayList<>();
        CommandSender admin = this.sender(true, sent);

        assertTrue(this.handler.execute(admin, "sotw", new String[] { "hideplayers" }));
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "HIDEPLAYERS" }));

        assertEquals(2, this.scheduler.tasks.size());
        verify(this.api, never()).toggleSotwInvisibility(admin, null);

        this.scheduler.runAll();

        verify(this.api, org.mockito.Mockito.times(2)).toggleSotwInvisibility(admin, null);
        assertTrue(sent.isEmpty());
    }

    @Test
    void enableChecksConsoleBeforePermissionAndRequiresEnableNode() {
        List<String> consoleSent = new ArrayList<>();
        ConsoleCommandSender console = this.console();
        this.capture(console, consoleSent);

        assertTrue(this.handler.execute(console, "sotw", new String[] { "enable" }));

        assertEquals(Collections.singletonList("Pplayers-only"), consoleSent);
        verify(console, never()).hasPermission(anyString());
        verify(this.api, never()).enableSotwForPlayer(org.mockito.ArgumentMatchers.any(Player.class));

        List<String> deniedSent = new ArrayList<>();
        Player denied = this.player(true, false, deniedSent);
        assertTrue(this.handler.execute(denied, "sotw", new String[] { "enable" }));
        assertEquals(Collections.singletonList("Pno-perm"), deniedSent);
        verify(this.api, never()).enableSotwForPlayer(denied);

        List<String> allowedSent = new ArrayList<>();
        Player allowed = this.player(false, true, allowedSent);
        assertTrue(this.handler.execute(allowed, "sotw", new String[] { "ENABLE" }));
        verify(this.api).enableSotwForPlayer(allowed);
        assertTrue(allowedSent.isEmpty());
    }

    @Test
    void timeSubcommandChecksTimerAndFormatsDynamicTimeWithoutPermission() {
        List<String> sent = new ArrayList<>();
        CommandSender sender = this.sender(false, sent);
        this.timers.active = false;

        assertTrue(this.handler.execute(sender, "sotw", new String[] { "time" }));
        assertEquals(Collections.singletonList("Pnot-running"), sent);
        assertEquals(0, this.timers.dynamicTimeLeftCalls);

        sent.clear();
        this.timers.active = true;
        this.timers.dynamicTimeLeft = "2 hours";
        assertTrue(this.handler.execute(sender, "sotw", new String[] { "TIME" }));
        assertEquals(Collections.singletonList("Ptime 2 hours"), sent);
        assertEquals(1, this.timers.dynamicTimeLeftCalls);

        sent.clear();
        this.timers.dynamicTimeLeft = "0 seconds";
        assertTrue(this.handler.execute(sender, "sotw", new String[] { "time" }));
        assertEquals(Collections.singletonList("Ptime 0 seconds"), sent);
    }

    @Test
    void twoArgStartParsesSecondsReportsInvalidAndDelegatesIncludingZero() {
        List<String> sent = new ArrayList<>();
        CommandSender denied = this.sender(false, sent);
        assertTrue(this.handler.execute(denied, "sotw", new String[] { "start", "5" }));
        assertEquals(Collections.singletonList("Pno-perm"), sent);
        assertEquals(0, this.time.parseCalls);
        verifyNoMoreInteractions(this.api);

        sent.clear();
        CommandSender admin = this.sender(true, sent);
        this.time.invalid = true;
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "start", "bad" }));
        assertEquals(Collections.singletonList("Kinvalid-duration"), sent);
        assertEquals("bad", this.time.lastValue);
        assertEquals(1, this.time.parseCalls);
        verify(this.api, never()).startSotwTimer(admin, 0);

        sent.clear();
        this.time.invalid = false;
        this.time.parsed = 0;
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "start", "0" }));
        verify(this.api).startSotwTimer(admin, 0);
        assertEquals("0", this.time.lastValue);

        this.time.parsed = 75;
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "START", "1m15s", "extra" }));
        verify(this.api).startSotwTimer(admin, 75);
        assertEquals("1m15s", this.time.lastValue);
        assertEquals(3, this.time.parseCalls);
        assertTrue(sent.isEmpty());
    }

    @Test
    void tabCompleteReturnsNullAndExecuteAlwaysHandlesCommand() {
        List<String> sent = new ArrayList<>();
        CommandSender admin = this.sender(true, sent);

        assertNull(this.handler.tabComplete(admin, "sotw", new String[0]));
        assertNull(this.handler.tabComplete(admin, "sotw", new String[] { "start" }));
        assertTrue(this.handler.execute(admin, "sotw", new String[] { "stop" }));
        assertTrue(this.handler.execute(admin, "alias", new String[] { "time" }));
    }
}
