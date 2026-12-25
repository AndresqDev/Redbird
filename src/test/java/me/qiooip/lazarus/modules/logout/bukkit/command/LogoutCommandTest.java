package me.qiooip.lazarus.modules.logout.bukkit.command;

import me.qiooip.lazarus.modules.logout.api.LogoutApi;
import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutMessages;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutServer;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutSettings;
import me.qiooip.lazarus.modules.logout.support.TestConsoleSender;
import me.qiooip.lazarus.modules.logout.support.TestLogoutPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class LogoutCommandTest {

    private LogoutApi api;
    private FakeLogoutMessages messages;
    private FakeLogoutSettings settings;
    private FakeLogoutServer server;
    private LogoutCommandHandler handler;
    private TestLogoutPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(LogoutApi.class);
        this.messages = new FakeLogoutMessages();
        this.settings = new FakeLogoutSettings();
        this.server = new FakeLogoutServer();
        this.handler = new LogoutCommandHandler(this.api, this.messages, this.settings, this.server);
        this.player = new TestLogoutPlayer("Player").permission("lazarus.logout");
    }

    @Test
    void consoleRejectedBeforePermission() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "logout", new String[0]));
        assertEquals(Collections.singletonList("P" + LogoutMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void nonConsoleNonPlayerDeniedWhenNoPermissionAndCastWhenPermitted() {
        CommandSender remote = mock(CommandSender.class);
        List<String> messages = new ArrayList<>();
        when(remote.hasPermission("lazarus.logout")).thenReturn(false);
        doAnswer(invocation -> {
            messages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(anyString());
        assertTrue(this.handler.execute(remote, "logout", new String[0]));
        assertEquals(Collections.singletonList("P" + LogoutMessage.COMMANDS_NO_PERMISSION), messages);
        verifyNoInteractions(this.api);

        CommandSender permittedRemote = mock(CommandSender.class);
        when(permittedRemote.hasPermission("lazarus.logout")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(permittedRemote, "logout", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void permissionDeniedBeforeTimerCheck() {
        TestLogoutPlayer denied = new TestLogoutPlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "logout", new String[0]));
        assertEquals(Collections.singletonList("P" + LogoutMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void activeTimerSendsAlreadyRunningWithoutActivating() {
        when(this.api.isActive(this.player.asPlayer())).thenReturn(true);
        assertTrue(this.handler.execute(this.player.asPlayer(), "logout", new String[0]));
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_ALREADY_RUNNING),
            this.player.messages());
        verify(this.api).isActive(this.player.asPlayer());
        verify(this.api, org.mockito.Mockito.never()).activate(this.player.asPlayer());
    }

    @Test
    void inactiveTimerActivatesAndFormatsDelay() {
        this.settings.delay(30);
        when(this.api.isActive(this.player.asPlayer())).thenReturn(false);
        assertTrue(this.handler.execute(this.player.asPlayer(), "logout", new String[]{"ignored"}));
        verify(this.api).activate(this.player.asPlayer());
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_START_MESSAGE.name().replace("<seconds>", "30")),
            this.player.messages());

        this.player.clearMessages();
        this.settings.delay(7);
        this.handler.execute(this.player.asPlayer(), "logout", new String[0]);
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_START_MESSAGE.name().replace("<seconds>", "7")),
            this.player.messages());
    }

    @Test
    void tabCompleteRequiresPermissionAndMatchesPlayerList() {
        TestLogoutPlayer viewer = new TestLogoutPlayer("Viewer").permission("lazarus.logout");
        TestLogoutPlayer denied = new TestLogoutPlayer("Denied");
        TestLogoutPlayer bob = new TestLogoutPlayer("bob");
        TestLogoutPlayer alice = new TestLogoutPlayer("Alice");
        TestLogoutPlayer hidden = new TestLogoutPlayer("alice2");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer(), hidden.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);
        assertTrue(this.handler.tabComplete(denied.asPlayer(), "logout", new String[]{""}).isEmpty());
        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "logout", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"),
            this.handler.tabComplete(viewer.asPlayer(), "logout", new String[]{""}));
        assertEquals(Collections.singletonList("Alice"),
            this.handler.tabComplete(viewer.asPlayer(), "logout", new String[]{"Al"}));
        assertEquals(Arrays.asList("Alice"), this.handler.tabComplete(viewer.asPlayer(), "logout",
            new String[]{"first", "al"}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(
            new TestConsoleSender("lazarus.logout"), "logout", new String[]{"B"}));
    }
}
