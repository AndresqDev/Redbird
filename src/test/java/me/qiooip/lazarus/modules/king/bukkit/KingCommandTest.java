package me.qiooip.lazarus.modules.king.bukkit;

import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.bukkit.command.KillTheKingCommandExecutor;
import me.qiooip.lazarus.modules.king.support.FakeKingBroadcasts;
import me.qiooip.lazarus.modules.king.support.FakeKingMessages;
import me.qiooip.lazarus.modules.king.support.FakeKingPlayers;
import me.qiooip.lazarus.modules.king.support.TestConsoleSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KingCommandTest {

    private KingApi api;
    private FakeKingMessages messages;
    private FakeKingPlayers players;
    private FakeKingBroadcasts broadcasts;
    private KillTheKingCommandExecutor executor;
    private Player player;
    private List<String> playerMessages;
    private Set<String> playerPermissions;
    private TestConsoleSender console;

    @BeforeEach
    void setUp() {
        this.api = mock(KingApi.class);
        when(this.api.getKingLocationString()).thenReturn("PCAPTURED_NOT_RUNNING");
        this.messages = new FakeKingMessages();
        this.players = new FakeKingPlayers();
        this.broadcasts = new FakeKingBroadcasts();
        this.executor = new KillTheKingCommandExecutor(this.api, this.messages, this.players, this.broadcasts);
        this.player = mock(Player.class);
        this.playerMessages = new ArrayList<>();
        this.playerPermissions = new HashSet<>();
        when(this.player.getName()).thenReturn("Player");
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.playerPermissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.playerMessages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        this.console = new TestConsoleSender("lazarus.killtheking.admin", "lazarus.killtheking.start",
            "lazarus.killtheking.stop");
    }

    private void execute(CommandSender sender, String... args) {
        this.executor.execute(sender, "killtheking", args);
    }

    private void allow(String... permissions) {
        Collections.addAll(this.playerPermissions, permissions);
    }

    @Test
    void usageDependsOnAdminPermissionAndCapturesPlayerUsage() {
        this.execute(this.player);

        assertEquals(Collections.singletonList("PCAPTURED_NOT_RUNNING"), this.playerMessages);

        this.allow("lazarus.killtheking.admin");
        this.playerMessages.clear();
        this.execute(this.player);

        assertEquals(Arrays.asList("AU1", "AU2"), this.playerMessages);

        this.messages.adminUsage = new ArrayList<>(Collections.singletonList("LIVE_ADMIN"));
        this.playerMessages.clear();
        this.execute(this.player);

        assertEquals(Collections.singletonList("LIVE_ADMIN"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "bogus");

        assertEquals(Collections.singletonList("PNOT_FOUND bogus"), this.playerMessages);

        this.playerMessages.clear();
        this.allow("lazarus.killtheking.start");
        this.messages.prefix = "LIVE";
        this.execute(this.player, "start");

        assertEquals(Collections.singletonList("LIVESTART_USAGE"), this.playerMessages);
    }

    @Test
    void subcommandsCheckPermissionsCaseInsensitivelyAndDelegate() {
        this.execute(this.player, "start", "Target");
        this.execute(this.player, "stop");

        assertEquals(Arrays.asList("PCOMMANDS_NO_PERMISSION", "PCOMMANDS_NO_PERMISSION"), this.playerMessages);
        verify(this.api, never()).startKillTheKing(org.mockito.ArgumentMatchers.any());
        verify(this.api, never()).stopKillTheKing(org.mockito.ArgumentMatchers.anyBoolean());

        Player target = mock(Player.class);
        this.players.online.put("Target", target);
        this.allow("lazarus.killtheking.start", "lazarus.killtheking.stop");
        this.playerMessages.clear();
        this.execute(this.player, "START", "Target");

        verify(this.api).startKillTheKing(target);

        when(this.api.isActive()).thenReturn(true);
        this.execute(this.player, "STOP", "ignored");

        verify(this.api).stopKillTheKing(false);
        assertEquals(Collections.singletonList("PSTOPPED Player"), this.broadcasts.messages);
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void startCommandChecksUsageThenActiveThenLookupWithCapturedPrefix() {
        this.allow("lazarus.killtheking.start");
        this.messages.prefix = "LIVE";
        when(this.api.isActive()).thenReturn(true);

        this.execute(this.player, "start");

        assertEquals(Collections.singletonList("LIVESTART_USAGE"), this.playerMessages);
        verify(this.api, never()).startKillTheKing(org.mockito.ArgumentMatchers.any());

        this.playerMessages.clear();
        this.execute(this.player, "start", "Ghost");

        assertEquals(Collections.singletonList("LIVEEXCEPTION_ALREADY_RUNNING"), this.playerMessages);
        verify(this.api, never()).startKillTheKing(org.mockito.ArgumentMatchers.any());

        when(this.api.isActive()).thenReturn(false);
        this.playerMessages.clear();
        this.execute(this.player, "start", "Ghost");

        assertEquals(Collections.singletonList("PONLINE Ghost"), this.playerMessages);

        Player target = mock(Player.class);
        this.players.online.put("Target", target);
        this.playerMessages.clear();
        this.execute(this.player, "start", "Target", "ignored");

        verify(this.api).startKillTheKing(target);
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void stopCommandChecksActiveAndBroadcastsStopped() {
        this.allow("lazarus.killtheking.stop");
        this.messages.prefix = "LIVE";
        this.execute(this.player, "stop", "ignored");

        assertEquals(Collections.singletonList("LIVEEXCEPTION_NOT_RUNNING"), this.playerMessages);
        verify(this.api, never()).stopKillTheKing(org.mockito.ArgumentMatchers.anyBoolean());

        when(this.api.isActive()).thenReturn(true);
        this.playerMessages.clear();
        this.execute(this.player, "stop");

        verify(this.api).stopKillTheKing(false);
        assertEquals(Collections.singletonList("LIVESTOPPED Player"), this.broadcasts.messages);
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void consoleCanRunSubcommandsWithoutPlayersOnlyRestriction() {
        Player target = mock(Player.class);
        this.players.online.put("Target", target);

        this.execute(this.console, "start", "Ghost");
        this.execute(this.console, "start", "Target");
        this.execute(this.console, "stop");
        when(this.api.isActive()).thenReturn(true);
        this.execute(this.console, "stop");

        verify(this.api).startKillTheKing(target);
        verify(this.api).stopKillTheKing(false);
        assertEquals(Arrays.asList("PONLINE Ghost", "PEXCEPTION_NOT_RUNNING"), this.console.getMessages());
        assertEquals(Collections.singletonList("PSTOPPED Console"), this.broadcasts.messages);
    }

    @Test
    void tabCompleteFiltersByNameAndPermissionAndDisableClears() {
        assertEquals(null, this.executor.tabComplete(this.player, "king", new String[0]));
        assertEquals(null, this.executor.tabComplete(this.player, "king", new String[] {"s", "x"}));
        assertEquals(Collections.emptyList(), this.executor.tabComplete(this.player, "king", new String[] {""}));

        this.allow("lazarus.killtheking.start", "lazarus.killtheking.stop");
        assertEquals(Arrays.asList("start", "stop"),
            this.executor.tabComplete(this.player, "king", new String[] {""}));
        assertEquals(Arrays.asList("start", "stop"),
            this.executor.tabComplete(this.player, "king", new String[] {"S"}));
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player, "king", new String[] {"x"}));

        Player partial = mock(Player.class);
        when(partial.hasPermission(anyString()))
            .thenAnswer(invocation -> "lazarus.killtheking.stop".equals(invocation.getArgument(0)));
        assertEquals(Collections.singletonList("stop"),
            this.executor.tabComplete(partial, "king", new String[] {"s"}));

        this.executor.disable();

        this.execute(this.player, "stop");
        assertEquals(Collections.singletonList("PNOT_FOUND stop"), this.playerMessages);
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player, "king", new String[] {""}));
    }
}
