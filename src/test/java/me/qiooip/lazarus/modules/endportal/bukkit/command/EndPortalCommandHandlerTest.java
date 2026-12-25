package me.qiooip.lazarus.modules.endportal.bukkit.command;

import me.qiooip.lazarus.modules.endportal.api.EndPortalApi;
import me.qiooip.lazarus.modules.endportal.support.FakeEndPortalMessages;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EndPortalCommandHandlerTest {

    private EndPortalApi api;
    private FakeEndPortalMessages messages;
    private EndPortalCommandHandler handler;
    private Player player;

    @BeforeEach
    void setUp() {
        this.api = mock(EndPortalApi.class);
        this.messages = new FakeEndPortalMessages();
        this.handler = new EndPortalCommandHandler(this.api, this.messages);
        this.player = mock(Player.class);
    }

    @Test
    void consoleGetsPlayersOnlyBeforePermissionAndNoSelectionStarts() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        when(console.hasPermission("lazarus.endportal")).thenReturn(false);
        assertTrue(this.handler.execute(console, "endportal", new String[0]));
        verify(console).sendMessage("PCOMMANDS_FOR_PLAYERS_ONLY");
        verify(console, never()).hasPermission(anyString());
        verify(this.api, never()).startSelection(this.player);
    }

    @Test
    void playerWithoutPermissionGetsNoPermissionAndNoSelectionStarts() {
        when(this.player.hasPermission("lazarus.endportal")).thenReturn(false);
        assertTrue(this.handler.execute(this.player, "endportal", new String[0]));
        verify(this.player).sendMessage("PCOMMANDS_NO_PERMISSION");
        verify(this.api, never()).startSelection(this.player);
    }

    @Test
    void permittedPlayerStartsSelectionThenGetsSelectorMessage() {
        List<String> events = new ArrayList<>();
        EndPortalCommandHandler local = new EndPortalCommandHandler(player -> events.add("api"),
            this.messages);
        when(this.player.hasPermission("lazarus.endportal")).thenReturn(true);
        doAnswer(invocation -> {
            events.add("message:" + invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());

        assertTrue(local.execute(this.player, "alias", new String[] { "ignored" }));

        assertEquals(Arrays.asList("api",
            "message:PENDPORTAL_SELECTOR_ADDED_TO_INVENTORY"), events);
    }

    @Test
    void tabCompleteReturnsNull() {
        CommandSender sender = mock(CommandSender.class);
        assertNull(this.handler.tabComplete(sender, "endportal", new String[0]));
        assertNull(this.handler.tabComplete(sender, "endportal", new String[] { "x" }));
    }

    @Test
    void nonPlayerSenderChecksPermissionBeforeCasting() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission("lazarus.endportal")).thenReturn(false);
        assertTrue(this.handler.execute(sender, "endportal", new String[0]));
        verify(sender).sendMessage("PCOMMANDS_NO_PERMISSION");
        when(sender.hasPermission("lazarus.endportal")).thenReturn(true);
        org.junit.jupiter.api.Assertions.assertThrows(ClassCastException.class,
            () -> this.handler.execute(sender, "endportal", new String[0]));
    }
}
