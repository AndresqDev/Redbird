package me.qiooip.lazarus.modules.goldenapple.bukkit.command;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleMessages;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleServer;
import me.qiooip.lazarus.modules.goldenapple.support.TestConsoleSender;
import me.qiooip.lazarus.modules.goldenapple.support.TestGoldenApplePlayer;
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

class GoldenAppleCommandTest {

    private GoldenAppleTimers timers;
    private FakeGoldenAppleMessages messages;
    private FakeGoldenAppleServer server;
    private GoldenAppleCommandHandler handler;
    private TestGoldenApplePlayer player;

    @BeforeEach
    void setUp() {
        this.timers = mock(GoldenAppleTimers.class);
        this.messages = new FakeGoldenAppleMessages()
            .put(GoldenAppleMessage.NORMAL_APPLE_COMMAND_MESSAGE, "NCMD <time>")
            .put(GoldenAppleMessage.ENCHANTED_APPLE_COMMAND_MESSAGE, "ECMD <time>");
        this.server = new FakeGoldenAppleServer();
        this.handler = new GoldenAppleCommandHandler(this.messages, this.timers, this.server);
        this.player = new TestGoldenApplePlayer("Player").permission("lazarus.goldenapple");
    }

    @Test
    void consoleRejectedBeforePermission() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "goldenapple", new String[0]));
        assertEquals(Collections.singletonList("P" + GoldenAppleMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.timers);
    }

    @Test
    void nonConsoleNonPlayerDeniedWithoutPermissionAndCastWithPermission() {
        CommandSender remote = mock(CommandSender.class);
        List<String> remoteMessages = new ArrayList<>();
        when(remote.hasPermission("lazarus.goldenapple")).thenReturn(false);
        doAnswer(invocation -> {
            remoteMessages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(anyString());
        assertTrue(this.handler.execute(remote, "goldenapple", new String[0]));
        assertEquals(Collections.singletonList("P" + GoldenAppleMessage.COMMANDS_NO_PERMISSION),
            remoteMessages);
        verifyNoInteractions(this.timers);

        CommandSender permittedRemote = mock(CommandSender.class);
        when(permittedRemote.hasPermission("lazarus.goldenapple")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(permittedRemote, "goldenapple", new String[0]));
        verifyNoInteractions(this.timers);
    }

    @Test
    void playerWithoutPermissionDeniedBeforeTimerChecks() {
        TestGoldenApplePlayer denied = new TestGoldenApplePlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "goldenapple", new String[0]));
        assertEquals(Collections.singletonList("P" + GoldenAppleMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        verifyNoInteractions(this.timers);
    }

    @Test
    void playerWithNoCooldownsGetsNoCooldownsMessage() {
        when(this.timers.isNormalActive(this.player.asPlayer())).thenReturn(false);
        when(this.timers.isEnchantedActive(this.player.asPlayer())).thenReturn(false);

        assertTrue(this.handler.execute(this.player.asPlayer(), "goldenapple", new String[]{"extra"}));

        assertEquals(Collections.singletonList("P" + GoldenAppleMessage.GOLDEN_APPLE_NO_COOLDOWNS),
            this.player.messages());
    }

    @Test
    void normalCooldownMessageUsesNormalTimeLeft() {
        when(this.timers.isNormalActive(this.player.asPlayer())).thenReturn(true);
        when(this.timers.isEnchantedActive(this.player.asPlayer())).thenReturn(false);
        when(this.timers.normalTimeLeft(this.player.asPlayer())).thenReturn("NTL");

        assertTrue(this.handler.execute(this.player.asPlayer(), "goldenapple", new String[0]));

        assertEquals(Collections.singletonList("PNCMD NTL"), this.player.messages());
        verify(this.timers).normalTimeLeft(this.player.asPlayer());
    }

    @Test
    void enchantedCooldownMessageUsesEnchantedDynamicTimeLeft() {
        when(this.timers.isNormalActive(this.player.asPlayer())).thenReturn(false);
        when(this.timers.isEnchantedActive(this.player.asPlayer())).thenReturn(true);
        when(this.timers.enchantedDynamicTimeLeft(this.player.asPlayer())).thenReturn("EDT");

        assertTrue(this.handler.execute(this.player.asPlayer(), "goldenapple", new String[0]));

        assertEquals(Collections.singletonList("PECMD EDT"), this.player.messages());
        verify(this.timers).enchantedDynamicTimeLeft(this.player.asPlayer());
    }

    @Test
    void bothCooldownsPrintBothMessagesInOrder() {
        when(this.timers.isNormalActive(this.player.asPlayer())).thenReturn(true);
        when(this.timers.isEnchantedActive(this.player.asPlayer())).thenReturn(true);
        when(this.timers.normalTimeLeft(this.player.asPlayer())).thenReturn("NTL");
        when(this.timers.enchantedDynamicTimeLeft(this.player.asPlayer())).thenReturn("EDT");

        this.handler.execute(this.player.asPlayer(), "goldenapple", new String[0]);

        assertEquals(Arrays.asList("PNCMD NTL", "PECMD EDT"), this.player.messages());
    }

    @Test
    void tabCompletionRequiresPermissionAndListsOnlinePlayers() {
        TestGoldenApplePlayer viewer = this.player;
        TestGoldenApplePlayer alice = new TestGoldenApplePlayer("Alice");
        TestGoldenApplePlayer bob = new TestGoldenApplePlayer("bob");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);

        assertTrue(this.handler.tabComplete(new TestGoldenApplePlayer("Denied").asPlayer(),
            "goldenapple", new String[]{""}).isEmpty());
        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "goldenapple", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(viewer.asPlayer(),
            "goldenapple", new String[]{""}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(viewer.asPlayer(),
            "goldenapple", new String[]{"first", "B"}));
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(
            new TestConsoleSender("lazarus.goldenapple"), "goldenapple", new String[]{""}));
    }
}
