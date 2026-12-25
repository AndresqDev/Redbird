package me.qiooip.lazarus.modules.eotw.bukkit.command;

import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwMessages;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwTime;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EotwCommandHandlerTest {

    private EotwApi api;
    private FakeEotwMessages messages;
    private FakeEotwTime time;
    private EotwCommandHandler handler;
    private CommandSender sender;
    private List<String> sent;

    @BeforeEach
    void setUp() {
        this.api = mock(EotwApi.class);
        this.messages = new FakeEotwMessages();
        this.time = new FakeEotwTime();
        this.handler = new EotwCommandHandler(this.api, this.messages, this.time);
        this.sender = mock(CommandSender.class);
        this.sent = new ArrayList<>();
        when(this.sender.hasPermission("lazarus.eotw")).thenReturn(true);
        doAnswer(invocation -> {
            this.sent.add(invocation.getArgument(0));
            return null;
        }).when(this.sender).sendMessage(anyString());
    }

    private ConsoleCommandSender console() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        when(console.hasPermission("lazarus.eotw")).thenReturn(true);
        return console;
    }

    @Test
    void missingPermissionSendsNoPermissionForEveryArgumentShape() {
        when(this.sender.hasPermission("lazarus.eotw")).thenReturn(false);

        assertTrue(this.handler.execute(this.sender, "eotw", new String[0]));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "stop" }));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "start", "5" }));

        assertEquals(Arrays.asList("PNO_PERM", "PNO_PERM", "PNO_PERM"), this.sent);
        assertEquals(0, this.time.calls);
        verify(this.api, never()).stopEotw(this.sender);
        verify(this.api, never()).startPreEotwTask(this.sender, 5);
    }

    @Test
    void usageIsSentForEmptyUnknownMissingStartValueAndExtraArguments() {
        assertTrue(this.handler.execute(this.sender, "eotw", new String[0]));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "bogus" }));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "start" }));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "stop", "extra" }));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "start", "5", "extra" }));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "STOP", "extra" }));

        assertEquals(Arrays.asList("u1", "u2", "u1", "u2", "u1", "u2", "u1", "u2", "u1", "u2",
            "u1", "u2"), this.sent);
        assertEquals(0, this.time.calls);
        verify(this.api, never()).stopEotw(this.sender);
        verify(this.api, never()).startPreEotwTask(this.sender, 5);
    }

    @Test
    void stopDelegatesCaseInsensitivelyWithPermission() {
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "stop" }));
        assertTrue(this.handler.execute(this.sender, "eotw", new String[] { "STOP" }));

        verify(this.api, org.mockito.Mockito.times(2)).stopEotw(this.sender);
        assertEquals(0, this.sent.size());
        assertEquals(0, this.time.calls);
    }

    @Test
    void startFromPlayerSendsConsoleOnlyWithoutParsing() {
        Player player = mock(Player.class);
        when(player.hasPermission("lazarus.eotw")).thenReturn(true);
        List<String> playerMessages = new ArrayList<>();
        doAnswer(invocation -> {
            playerMessages.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(anyString());

        assertTrue(this.handler.execute(player, "eotw", new String[] { "start", "5" }));
        assertTrue(this.handler.execute(player, "eotw", new String[] { "START", "5" }));

        assertEquals(Arrays.asList("PCONSOLE", "PCONSOLE"), playerMessages);
        assertEquals(0, this.time.calls);
        verify(this.api, never()).startPreEotwTask(player, 5);
    }

    @Test
    void startFromConsoleWithInvalidDurationUsesKitPrefixAndDoesNotDelegate() {
        ConsoleCommandSender console = this.console();
        this.time.invalid = true;

        assertTrue(this.handler.execute(console, "eotw", new String[] { "start", "bad" }));

        verify(console).sendMessage("KINVALID");
        assertEquals("bad", this.time.lastValue);
        assertEquals(1, this.time.calls);
        verify(this.api, never()).startPreEotwTask(console, 30);
    }

    @Test
    void startFromConsoleParsesSecondsAndDelegatesIncludingZero() {
        ConsoleCommandSender console = this.console();
        this.time.parsed = 75;

        assertTrue(this.handler.execute(console, "eotw", new String[] { "START", "75" }));
        this.time.parsed = 0;
        assertTrue(this.handler.execute(console, "eotw", new String[] { "start", "0" }));

        verify(this.api).startPreEotwTask(console, 75);
        verify(this.api).startPreEotwTask(console, 0);
        assertEquals(2, this.time.calls);
        assertEquals(0, this.sent.size());
        verify(console, never()).sendMessage(anyString());
    }

    @Test
    void tabCompleteReturnsNull() {
        assertNull(this.handler.tabComplete(this.sender, "eotw", new String[0]));
        assertNull(this.handler.tabComplete(this.sender, "eotw", new String[] { "start" }));
    }
}
