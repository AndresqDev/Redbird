package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FocusCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsFactions factions;
    private FakeTopCommandsServer server;
    private FocusCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.factions = new FakeTopCommandsFactions();
        this.server = new FakeTopCommandsServer();
        this.handler = new FocusCommandHandler(this.messages, this.scheduler, this.factions,
            this.server);
    }

    private FakeTopCommandsFactions.FakeFaction assign(TestPlayer player, TopCommandsRole role) {
        FakeTopCommandsFactions.FakeFaction faction = this.factions.faction().member(player.asPlayer(), role);
        this.factions.assign(player.asPlayer(), faction);
        return faction;
    }

    @Test
    void consoleIsRejectedBeforeUsageOrPermission() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console.asSender(), "focus", new String[0]));
        assertEquals(Collections.singletonList("PFOR_PLAYERS"), console.messages());
        assertEquals(0, this.factions.playerFactionCalls);
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void remoteSenderGetsUsageWithoutCastingButCastsWhenArgumentsExist() {
        TestSender remote = new TestSender();
        assertTrue(this.handler.execute(remote.asSender(), "focus", new String[0]));
        assertEquals(Collections.singletonList("FFOCUS_USAGE"), remote.messages());
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote.asSender(), "focus", new String[] {"Target"}));
    }

    @Test
    void playerWithoutFactionGetsNotInFactionMessage() {
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertEquals(Collections.singletonList("FNO_FACTION"), player.messages());
        assertEquals(0, this.server.playerLookups.size());
    }

    @Test
    void roleBelowCaptainIsDeniedWithCaptainRoleName() {
        TestPlayer player = new TestPlayer("Player");
        this.assign(player, TopCommandsRole.MEMBER);

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertEquals(Collections.singletonList("FROLE:Captain"), player.messages());
        assertEquals(1, this.factions.roleNameCalls);
        assertTrue(this.server.playerLookups.isEmpty());
    }

    @Test
    void missingMemberInFactionRaisesNpeLikeLegacyRoleChain() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.factions.faction();
        this.factions.assign(player.asPlayer(), faction);

        assertThrows(NullPointerException.class,
            () -> this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
    }

    @Test
    void offlineTargetSendsPlayerNotOnline() {
        TestPlayer player = new TestPlayer("Player");
        this.assign(player, TopCommandsRole.CAPTAIN);

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Ghost"}));
        assertEquals(Collections.singletonList("PNOT_ONLINE:Ghost"), player.messages());
        assertEquals(Collections.singletonList("Ghost"), this.server.playerLookups);
    }

    @Test
    void factionMemberTargetCannotBeFocused() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.CAPTAIN);
        TestPlayer target = new TestPlayer("Target");
        faction.member(target.asPlayer(), TopCommandsRole.MEMBER);
        this.server.players.put("Target", target.asPlayer());

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertEquals(Collections.singletonList("FFOCUS_CANNOT"), player.messages());
        assertEquals(1, faction.memberChecks);
        assertEquals(0, faction.focusCalls);
    }

    @Test
    void alreadyFocusedChecksReferenceEquality() {
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.CAPTAIN);
        TestPlayer target = new TestPlayer("Target");
        this.server.players.put("Target", target.asPlayer());
        faction.focusedPlayer = target.getUniqueId();

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertEquals(Collections.singletonList("FFOCUS_ALREADY:Target"), player.messages());
        assertEquals(0, faction.focusCalls);

        UUID equalButDifferent = new UUID(target.getUniqueId().getMostSignificantBits(),
            target.getUniqueId().getLeastSignificantBits());
        faction.focusedPlayer = equalButDifferent;
        player.clearMessages();
        faction.messages.clear();

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertTrue(player.messages().isEmpty());
        assertEquals(1, faction.focusCalls);
        assertEquals(Arrays.asList("FOCUSED:Target"), faction.messages);
    }

    @Test
    void successfulFocusReplacesTargetInEachFocusedLine() {
        this.messages.focusFocused = Arrays.asList("L1 <target>", "L2 <target>");
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.CAPTAIN);
        TestPlayer target = new TestPlayer("Target");
        this.server.players.put("Target", target.asPlayer());

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertEquals(1, faction.focusCalls);
        assertEquals(Arrays.asList("L1 Target", "L2 Target"), faction.messages);
        assertTrue(player.messages().isEmpty());
        assertEquals(1, faction.focusedPlayerCalls);
    }

    @Test
    void emptyFocusedLinesStillFocuses() {
        this.messages.focusFocused = Collections.emptyList();
        TestPlayer player = new TestPlayer("Player");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player, TopCommandsRole.LEADER);
        TestPlayer target = new TestPlayer("Target");
        this.server.players.put("Target", target.asPlayer());

        assertTrue(this.handler.execute(player.asPlayer(), "focus", new String[] {"Target"}));
        assertEquals(1, faction.focusCalls);
        assertTrue(faction.messages.isEmpty());
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(new TestConsoleSender().asSender(), "focus",
            new String[0]));
    }
}
