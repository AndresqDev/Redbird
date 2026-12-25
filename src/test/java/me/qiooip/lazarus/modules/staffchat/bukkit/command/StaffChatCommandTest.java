package me.qiooip.lazarus.modules.staffchat.bukkit.command;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatApi;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatFormatter;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatMessages;
import me.qiooip.lazarus.modules.staffchat.support.TestConsoleSender;
import me.qiooip.lazarus.modules.staffchat.support.TestStaffChatPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class StaffChatCommandTest {

    private StaffChatApi api;
    private FakeStaffChatMessages messages;
    private FakeStaffChatFormatter formatter;
    private StaffChatCommandHandler handler;
    private TestStaffChatPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(StaffChatApi.class);
        this.messages = new FakeStaffChatMessages();
        this.formatter = new FakeStaffChatFormatter();
        this.handler = new StaffChatCommandHandler(this.api, this.messages, this.formatter);
        this.player = new TestStaffChatPlayer("Player");
    }

    @Test
    void consoleSenderIsRejectedBeforePermission() {
        this.messages.prefix = "LIVE";
        TestConsoleSender console = new TestConsoleSender();

        this.handler.execute(console, "staffchat", new String[]{"hello"});

        assertEquals(Collections.singletonList("LIVEPLAYERS_ONLY"), console.getMessages());
        verifyNoInteractions(this.api);
        assertTrue(this.formatter.calls.isEmpty());
    }

    @Test
    void permissionDeniedReturnsLiveMessage() {
        this.messages.prefix = "LIVE";
        this.messages.commandsNoPermission = "DENIED";

        this.handler.execute(this.player.asPlayer(), "sc", new String[]{"hello"});

        assertEquals(Collections.singletonList("LIVEDENIED"), this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void noArgumentsTogglesStaffChat() {
        this.player.permission("lazarus.staffchat");

        this.handler.execute(this.player.asPlayer(), "staffchat", new String[0]);

        verify(this.api).toggleStaffChat(this.player.asPlayer());
        assertTrue(this.formatter.calls.isEmpty());
    }

    @Test
    void argumentsJoinFromStartOneAndDelegate() {
        this.player.permission("lazarus.staffchat");
        String[] args = {"hello", "big", "world"};

        this.handler.execute(this.player.asPlayer(), "schat", args);

        assertEquals(1, this.formatter.calls.size());
        assertEquals(args, this.formatter.calls.get(0).args);
        assertEquals(" ", this.formatter.calls.get(0).delimiter);
        assertEquals(1, this.formatter.calls.get(0).start);
        verify(this.api).sendStaffChat(this.player.asPlayer(), "hello big world");
    }

    @Test
    void nonConsoleNonPlayerCastsLikeLegacyBaseCommand() {
        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission("lazarus.staffchat")).thenReturn(true);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote, "staffchat", new String[]{"hello"}));
        verifyNoInteractions(this.api);
    }

    @Test
    void tabCompletionRequiresPermissionAndHandlesNoArguments() {
        TestConsoleSender denied = new TestConsoleSender();
        assertTrue(this.handler.tabComplete(denied, "staffchat", new String[]{""}).isEmpty());
        this.player.permission("lazarus.staffchat");
        assertTrue(this.handler.tabComplete(this.player.asPlayer(), "staffchat", new String[0]).isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }
}
