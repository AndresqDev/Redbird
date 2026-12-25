package me.qiooip.lazarus.modules.rankrevive.bukkit.command;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveApi;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveMessages;
import me.qiooip.lazarus.modules.rankrevive.support.FakeRankReviveServer;
import me.qiooip.lazarus.modules.rankrevive.support.TestConsoleSender;
import me.qiooip.lazarus.modules.rankrevive.support.TestRankRevivePlayer;
import org.bukkit.OfflinePlayer;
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

class RankReviveCommandTest {

    private RankReviveApi api;
    private FakeRankReviveMessages messages;
    private FakeRankReviveServer server;
    private RankReviveCommandHandler handler;
    private TestRankRevivePlayer player;
    private OfflinePlayer target;

    @BeforeEach
    void setUp() {
        this.api = mock(RankReviveApi.class);
        this.messages = new FakeRankReviveMessages();
        this.server = new FakeRankReviveServer();
        this.handler = new RankReviveCommandHandler(this.api, this.messages, this.server);
        this.player = new TestRankRevivePlayer("Player");
        this.target = mock(OfflinePlayer.class);
        when(this.target.hasPlayedBefore()).thenReturn(true);
        when(this.target.isOnline()).thenReturn(false);
        this.server.offlinePlayers.put("Target", this.target);
    }

    @Test
    void consoleRejectedSynchronouslyBeforeAsyncScheduling() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "rankrevive", new String[]{"Target"}));
        assertEquals(Collections.singletonList("P" + RankReviveMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        assertTrue(this.server.asyncTasks.isEmpty());
        assertTrue(this.server.lookups.isEmpty());
        verifyNoInteractions(this.api);
    }

    @Test
    void nonPlayerWithNoArgumentsReceivesUsageOnAsyncTask() {
        CommandSender remote = mock(CommandSender.class);
        List<String> remoteMessages = new ArrayList<>();
        doAnswer(invocation -> {
            remoteMessages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(anyString());

        assertTrue(this.handler.execute(remote, "rankrevive", new String[0]));
        assertEquals(1, this.server.asyncTasks.size());
        assertTrue(remoteMessages.isEmpty());
        this.server.runPending();
        assertEquals(Collections.singletonList("P" + RankReviveMessage.RANK_REVIVE_USAGE),
            remoteMessages);
        assertTrue(this.server.lookups.isEmpty());
    }

    @Test
    void nonPlayerWithArgumentsThrowsClassCastExceptionInAsyncBody() {
        CommandSender remote = mock(CommandSender.class);
        this.handler.execute(remote, "rankrevive", new String[]{"Target"});
        assertThrows(ClassCastException.class, this.server::runPending);
        verifyNoInteractions(this.api);
    }

    @Test
    void playerWithoutArgumentsReceivesUsageAfterAsyncTaskWithoutLookup() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "rankrevive", new String[0]));
        assertEquals(1, this.server.asyncTasks.size());
        assertTrue(this.player.messages().isEmpty());
        this.server.runPending();
        assertEquals(Collections.singletonList("P" + RankReviveMessage.RANK_REVIVE_USAGE),
            this.player.messages());
        assertTrue(this.server.lookups.isEmpty());
        verifyNoInteractions(this.api);
    }

    @Test
    void unknownOfflinePlayerReceivesNotFoundMessageWithArgumentName() {
        OfflinePlayer ghost = mock(OfflinePlayer.class);
        when(ghost.hasPlayedBefore()).thenReturn(false);
        when(ghost.isOnline()).thenReturn(false);
        this.server.offlinePlayers.put("Ghost", ghost);

        this.handler.execute(this.player.asPlayer(), "rankrevive", new String[]{"Ghost"});
        this.server.runPending();

        assertEquals(Collections.singletonList("P" + RankReviveMessage.COMMANDS_PLAYER_NOT_FOUND),
            this.player.messages());
        assertEquals(Collections.singletonList("Ghost"), this.server.lookups);
        verifyNoInteractions(this.api);
    }

    @Test
    void onlineOrPlayedBeforeTargetDelegatesToApiIgnoringExtraArgumentsAndRankPermission() {
        this.handler.execute(this.player.asPlayer(), "rankrevive",
            new String[]{"Target", "extra"});
        this.server.runPending();

        verify(this.api).performCommand(this.player.asPlayer(), this.target);
        assertTrue(this.player.messages().isEmpty());
        assertEquals(Collections.singletonList("Target"), this.server.lookups);

        OfflinePlayer online = mock(OfflinePlayer.class);
        when(online.hasPlayedBefore()).thenReturn(false);
        when(online.isOnline()).thenReturn(true);
        this.server.offlinePlayers.put("Online", online);
        this.handler.execute(this.player.asPlayer(), "rankrevive", new String[]{"Online"});
        this.server.runPending();
        verify(this.api).performCommand(this.player.asPlayer(), online);
    }

    @Test
    void tabCompletionListsVisiblePlayersWithoutPermissionAndSortsCaseInsensitively() {
        TestRankRevivePlayer viewer = this.player;
        TestRankRevivePlayer bob = new TestRankRevivePlayer("bob");
        TestRankRevivePlayer alice = new TestRankRevivePlayer("Alice");
        TestRankRevivePlayer hidden = new TestRankRevivePlayer("Aaron");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer(),
            hidden.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "rankrevive", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(viewer.asPlayer(),
            "rankrevive", new String[]{""}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(viewer.asPlayer(),
            "rankrevive", new String[]{"arg", "B"}));
        assertEquals(Arrays.asList("Aaron", "Alice", "bob"), this.handler.tabComplete(
            new TestConsoleSender(), "rankrevive", new String[]{""}));
    }
}
