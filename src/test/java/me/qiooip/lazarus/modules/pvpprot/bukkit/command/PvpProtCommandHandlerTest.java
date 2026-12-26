package me.qiooip.lazarus.modules.pvpprot.bukkit.command;

import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtMessages;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PvpProtCommandHandlerTest {

    private FakePvpProtTimers timers;
    private FakePvpProtMessages messages;
    private PvpProtCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.timers = new FakePvpProtTimers();
        this.messages = new FakePvpProtMessages();
        this.handler = new PvpProtCommandHandler(this.timers, this.messages);
    }

    private void capture(CommandSender sender, List<String> sent) {
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(anyString());
    }

    private Player player(boolean permission, List<String> sent) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn("Player");
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.hasPermission("lazarus.pvp")).thenReturn(permission);
        this.capture(player, sent);
        return player;
    }

    @Test
    void consoleGetsPlayersOnlyBeforePermissionCheckForEveryArgumentShape() {
        List<String> sent = new ArrayList<>();
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        this.capture(console, sent);

        assertTrue(this.handler.execute(console, "pvp", new String[0]));
        assertTrue(this.handler.execute(console, "pvp", new String[] { "enable" }));

        assertEquals(Arrays.asList("Pplayers-only", "Pplayers-only"), sent);
        verify(console, never()).hasPermission(anyString());
        assertTrue(this.timers.calls.isEmpty());
    }

    @Test
    void nonPlayerSenderIsPermissionCheckedBeforeUsageAndCastOnlyWithArguments() {
        List<String> sent = new ArrayList<>();
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission("lazarus.pvp")).thenReturn(false);
        this.capture(sender, sent);

        assertTrue(this.handler.execute(sender, "pvp", new String[0]));
        assertEquals(Collections.singletonList("Pno-perm"), sent);

        sent.clear();
        when(sender.hasPermission("lazarus.pvp")).thenReturn(true);
        assertTrue(this.handler.execute(sender, "pvp", new String[0]));
        assertEquals(Arrays.asList("pvp1", "pvp2"), sent);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(sender, "pvp", new String[] { "enable" }));
    }

    @Test
    void deniedPlayerReceivesNoPermissionForEveryArgumentShape() {
        List<String> sent = new ArrayList<>();
        Player player = this.player(false, sent);

        assertTrue(this.handler.execute(player, "pvp", new String[0]));
        assertTrue(this.handler.execute(player, "pvp", new String[] { "enable" }));
        assertTrue(this.handler.execute(player, "pvp", new String[] { "time" }));

        assertEquals(Arrays.asList("Pno-perm", "Pno-perm", "Pno-perm"), sent);
        assertTrue(this.timers.calls.isEmpty());
    }

    @Test
    void usageIsSentForNoArgsUnknownAndExtraArguments() {
        List<String> sent = new ArrayList<>();
        Player player = this.player(true, sent);

        assertTrue(this.handler.execute(player, "pvp", new String[0]));
        assertTrue(this.handler.execute(player, "pvp", new String[] { "bogus" }));
        assertTrue(this.handler.execute(player, "pvp", new String[] { "BOGUS", "extra" }));

        assertEquals(Arrays.asList("pvp1", "pvp2", "pvp1", "pvp2", "pvp1", "pvp2"), sent);
        verify(player, org.mockito.Mockito.times(3)).hasPermission("lazarus.pvp");
    }

    @Test
    void enableChecksActiveCancelsAndSendsProtectionDisabled() {
        List<String> sent = new ArrayList<>();
        Player player = this.player(true, sent);

        assertTrue(this.handler.execute(player, "pvp", new String[] { "enable" }));
        assertEquals(Collections.singletonList("Pnot-active"), sent);
        assertTrue(this.timers.cancellations.isEmpty());

        sent.clear();
        this.timers.calls.clear();
        this.timers.active.add(player);
        assertTrue(this.handler.execute(player, "pvp", new String[] { "ENABLE", "extra" }));

        assertEquals(Collections.singletonList("Pprot-off"), sent);
        assertEquals(Collections.singletonList(player), this.timers.cancellations);
        assertEquals(Arrays.asList("active:Player", "cancel:Player"), this.timers.calls);
    }

    @Test
    void timeChecksActiveAndReplacesDynamicTimeLeft() {
        List<String> sent = new ArrayList<>();
        Player player = this.player(true, sent);

        assertTrue(this.handler.execute(player, "pvp", new String[] { "time" }));
        assertEquals(Collections.singletonList("Pnot-active"), sent);
        assertEquals(0, this.timers.dynamicTimeLeftCalls);

        sent.clear();
        this.timers.calls.clear();
        this.timers.active.add(player);
        this.timers.dynamicTimeLeft = "2 hours";
        assertTrue(this.handler.execute(player, "pvp", new String[] { "TIME", "extra" }));

        assertEquals(Collections.singletonList("Ptime 2 hours"), sent);
        assertEquals(1, this.timers.dynamicTimeLeftCalls);
        assertEquals(Arrays.asList("active:Player", "dynamic:Player"), this.timers.calls);
    }

    @Test
    void tabCompleteReturnsNull() {
        List<String> sent = new ArrayList<>();
        Player player = this.player(true, sent);

        assertNull(this.handler.tabComplete(player, "pvp", new String[0]));
        assertNull(this.handler.tabComplete(player, "pvp", new String[] { "enable" }));
    }
}
