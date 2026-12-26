package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestOfflinePlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnfocusCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsFactions factions;
    private FakeTopCommandsServer server;
    private UnfocusCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.factions = new FakeTopCommandsFactions();
        this.server = new FakeTopCommandsServer();
        this.handler = new UnfocusCommandHandler(this.messages, this.scheduler, this.factions,
            this.server);
    }

    private FakeTopCommandsFactions.FakeFaction assign(TestPlayer player, TopCommandsRole role) {
        FakeTopCommandsFactions.FakeFaction faction = this.factions.faction().member(player.asPlayer(), role);
        this.factions.assign(player.asPlayer(), faction);
        return faction;
    }

    @Test
    void consoleIsRejectedSynchronouslyWithoutScheduling() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console.asSender(), "unfocus", new String[0]));
        assertEquals(Collections.singletonList("PFOR_PLAYERS"), console.messages());
        assertEquals(0, this.scheduler.calls);
        assertEquals(0, this.factions.playerFactionCalls);
    }

    @Test
    void playerExecutionIsScheduledAsynchronously() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.CAPTAIN);
        faction.focusedPlayer = UUID.randomUUID();
        TestOfflinePlayer target = new TestOfflinePlayer("Target", faction.focusedPlayer);
        this.server.offlinePlayers.put(faction.focusedPlayer, target.asPlayer());

        assertTrue(this.handler.execute(player.asPlayer(), "unfocus", new String[0]));
        assertEquals(1, this.scheduler.calls);
        assertEquals(1, this.scheduler.tasks.size());
        assertEquals(0, this.factions.playerFactionCalls);
        assertTrue(player.messages().isEmpty());

        this.scheduler.runNext();
        assertEquals(0, this.scheduler.tasks.size());
        assertEquals(1, this.factions.playerFactionCalls);
        assertEquals(Collections.singletonList("FUNFOCUSED:Target"), player.messages());
    }

    @Test
    void remoteSenderReachesCastWhenScheduledTaskRuns() {
        TestSender remote = new TestSender();
        assertTrue(this.handler.execute(remote.asSender(), "unfocus", new String[0]));
        assertEquals(1, this.scheduler.tasks.size());
        assertThrows(ClassCastException.class, this.scheduler::runNext);
    }

    @Test
    void noFactionAndInsufficientRoleMessages() {
        TestPlayer player = new TestPlayer("Player");
        this.scheduler.immediate = true;

        assertTrue(this.handler.execute(player.asPlayer(), "unfocus", new String[0]));
        assertEquals(Collections.singletonList("FNO_FACTION"), player.messages());

        player.clearMessages();
        this.assign(player, TopCommandsRole.MEMBER);
        assertTrue(this.handler.execute(player.asPlayer(), "unfocus", new String[0]));
        assertEquals(Collections.singletonList("FROLE:Captain"), player.messages());
        assertEquals(1, this.factions.roleNameCalls);
    }

    @Test
    void missingMemberRaisesNpeDuringRoleCheck() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.factions.faction();
        this.factions.assign(player.asPlayer(), faction);
        this.scheduler.immediate = true;

        assertThrows(NullPointerException.class,
            () -> this.handler.execute(player.asPlayer(), "unfocus", new String[0]));
    }

    @Test
    void noFocusedPlayerSendsNotFocusingAfterSingleFocusedLookup() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.CAPTAIN);
        this.scheduler.immediate = true;

        assertTrue(this.handler.execute(player.asPlayer(), "unfocus", new String[0]));
        assertEquals(Collections.singletonList("FNOT_FOCUSING"), player.messages());
        assertEquals(1, faction.focusedPlayerCalls);
        assertTrue(this.server.offlineLookups.isEmpty());
        assertEquals(0, faction.unfocusCalls);
    }

    @Test
    void focusedPlayerIsFetchedTwicePassedToUnfocusAndReported() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.LEADER);
        UUID focused = UUID.randomUUID();
        faction.focusedPlayer = focused;
        TestOfflinePlayer target = new TestOfflinePlayer("Target", focused);
        this.server.offlinePlayers.put(focused, target.asPlayer());
        this.scheduler.immediate = true;

        assertTrue(this.handler.execute(player.asPlayer(), "unfocus", new String[0]));

        assertEquals(2, faction.focusedPlayerCalls);
        assertEquals(Collections.singletonList(focused), this.server.offlineLookups);
        assertEquals(1, faction.unfocusCalls);
        assertSame(target.asPlayer(), faction.unfocusedTarget);
        assertEquals(Collections.singletonList("FUNFOCUSED:Target"), player.messages());
        assertNull(faction.focusedPlayer);
    }

    @Test
    void nullOfflinePlayerNameRaisesNpeOnReplacement() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.CAPTAIN);
        UUID focused = UUID.randomUUID();
        faction.focusedPlayer = focused;
        TestOfflinePlayer target = new TestOfflinePlayer(null, focused);
        this.server.offlinePlayers.put(focused, target.asPlayer());
        this.scheduler.immediate = true;

        assertThrows(NullPointerException.class,
            () -> this.handler.execute(player.asPlayer(), "unfocus", new String[0]));
        assertEquals(1, faction.unfocusCalls);
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(new TestConsoleSender().asSender(), "unfocus",
            new String[0]));
    }
}
