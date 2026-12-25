package me.qiooip.lazarus.modules.reclaim.bukkit.command;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimApi;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimMessages;
import me.qiooip.lazarus.modules.reclaim.support.FakeReclaimServer;
import me.qiooip.lazarus.modules.reclaim.support.TestConsoleSender;
import me.qiooip.lazarus.modules.reclaim.support.TestReclaimPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReclaimCommandTest {

    private ReclaimApi api;
    private FakeReclaimMessages messages;
    private FakeReclaimServer server;
    private ReclaimCommandHandler handler;
    private TestReclaimPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(ReclaimApi.class);
        this.messages = new FakeReclaimMessages();
        this.server = new FakeReclaimServer();
        this.handler = new ReclaimCommandHandler(this.api, this.messages, this.server);
        this.player = new TestReclaimPlayer("Player");
    }

    @Test
    void consoleRejectedBeforeApi() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "reclaim", new String[0]));
        assertEquals(Collections.singletonList("P" + ReclaimMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void nonConsoleNonPlayerReachesCast() {
        CommandSender remote = mock(CommandSender.class);
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote, "reclaim", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void playerDelegatesToApiIgnoringArgs() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "reclaim",
            new String[]{"ignored"}));
        verify(this.api).performCommand(this.player.asPlayer());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void tabCompletionHasNoCommandPermissionGateAndSkipsInvisiblePlayers() {
        TestReclaimPlayer viewer = this.player;
        TestReclaimPlayer bob = new TestReclaimPlayer("bob");
        TestReclaimPlayer alice = new TestReclaimPlayer("Alice");
        TestReclaimPlayer hidden = new TestReclaimPlayer("alice2");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer(),
            hidden.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "reclaim", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(viewer.asPlayer(),
            "reclaim", new String[]{""}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(viewer.asPlayer(),
            "reclaim", new String[]{"arg", "B"}));
        assertEquals(Arrays.asList("Alice", "alice2", "bob"), this.handler.tabComplete(
            new TestConsoleSender(), "reclaim", new String[]{""}));
    }
}
