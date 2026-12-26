package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport.FakeLeaderboard;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SettingsInfoCommandsTest extends CommandsTestBase {

    @Test
    void openCoversRoleCooldownAndToggleBroadcasts() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsMustBeLeader = "leader";
        this.support.messages.factionsOpenCooldown = "cooldown <time>";
        this.support.messages.factionsOpenOpened = "opened <name>";
        this.support.messages.factionsOpenClosed = "closed <name>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("open", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        member.messages.clear();
        this.run("open", member);
        assertEquals(Collections.singletonList("PFleader"), member.messages);

        when(faction.getOpenChangeCooldown()).thenReturn(System.currentTimeMillis() + 1000L);
        leader.messages.clear();
        this.run("open", leader);
        assertEquals(1, leader.messages.size());
        assertTrue(leader.messages.get(0).startsWith("PFcooldown duration("));
        assertTrue(this.support.server.broadcasts.isEmpty());

        when(faction.getOpenChangeCooldown()).thenReturn(System.currentTimeMillis() - 1000L);
        when(faction.isOpen()).thenReturn(false, true);
        this.support.server.broadcasts.clear();
        leader.messages.clear();
        this.run("open", leader);
        verify(faction).setOpenStatus(true);
        assertEquals(Collections.singletonList("opened Team"), this.support.server.broadcasts);

        when(faction.isOpen()).thenReturn(true, false);
        this.support.server.broadcasts.clear();
        this.run("open", leader);
        verify(faction).setOpenStatus(false);
        assertEquals(Collections.singletonList("closed Team"), this.support.server.broadcasts);
    }

    @Test
    void friendlyFireTogglesWithRoleAndMessages() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsFriendlyFireToggledOn = "on";
        this.support.messages.factionsFriendlyFireToggledOff = "off";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("friendlyfire", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor officer = playerWithFaction("Officer", faction, Role.CO_LEADER);
        member.messages.clear();
        this.run("ff", member);
        assertEquals(Collections.singletonList("PFperm CoLeader"), member.messages);

        when(faction.isFriendlyFire()).thenReturn(false, true);
        this.messagesOf(faction).clear();
        this.run("ff", officer);
        verify(faction).setFriendlyFire(true);
        assertEquals(Collections.singletonList("PFon"), this.messagesOf(faction));

        when(faction.isFriendlyFire()).thenReturn(true, false);
        this.messagesOf(faction).clear();
        this.run("friendlyfire", officer);
        verify(faction).setFriendlyFire(false);
        assertEquals(Collections.singletonList("PFoff"), this.messagesOf(faction));
    }

    @Test
    void autoReviveTogglesWithRoleAndPlayerPlaceholder() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsAutoReviveEnabled = "on <player>";
        this.support.messages.factionsAutoReviveDisabled = "off <player>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("autorevive", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor officer = playerWithFaction("Officer", faction, Role.CO_LEADER);
        when(faction.isAutoRevive()).thenReturn(false, true);
        this.messagesOf(faction).clear();
        this.run("autorevive", officer);
        verify(faction).setAutoRevive(true);
        assertEquals(Collections.singletonList("PFon Officer"), this.messagesOf(faction));

        when(faction.isAutoRevive()).thenReturn(true, false);
        this.messagesOf(faction).clear();
        this.run("autorevive", officer);
        verify(faction).setAutoRevive(false);
        assertEquals(Collections.singletonList("PFoff Officer"), this.messagesOf(faction));
    }

    @Test
    void helpPagesValidateNumberAndMissingPages() {
        this.support.messages.factionsHelpPages.put(2, Arrays.asList("page2-a", "page2-b"));
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsHelpPageNotFound = "no-page <page>";
        CommandsTestSupport.Actor player = this.support.player("Player");

        this.run("help", player);
        assertEquals(Collections.singletonList("help:1"), player.messages);

        player.messages.clear();
        this.run("help", player, "2");
        assertEquals(Arrays.asList("page2-a", "page2-b"), player.messages);

        player.messages.clear();
        this.run("help", player, "abc");
        assertEquals(Collections.singletonList("PFbad-number"), player.messages);

        player.messages.clear();
        this.run("help", player, "99");
        assertEquals(Collections.singletonList("PFno-page 99"), player.messages);

        player.messages.clear();
        this.run("help", player, "-1");
        assertEquals(Collections.singletonList("PFno-page -1"), player.messages);
    }

    @Test
    void listAggregatesOnlineCountsSortsAndSendsComponents() {
        this.support.messages.factionsListPageNotFound = "no-page <number>";
        this.support.messages.factionsListHeader = Collections.singletonList("H <page> <pageTotal>");
        this.support.messages.factionsListFooter = Collections.singletonList("F");
        this.support.messages.factionsListFactionFormat = "R <number>|<name>|<online-count>|<faction-size>|<dtr>|<maxDtr>";
        this.support.messages.factionsShowHoverText = "hover <faction>";

        CommandsTestSupport.Actor viewer = this.support.player("Viewer");
        PlayerFaction alpha = this.playerFaction("Alpha");
        PlayerFaction beta = this.playerFaction("Beta");
        PlayerFaction gamma = this.playerFaction("Gamma");
        CommandsTestSupport.Actor a1 = this.support.player("A1");
        CommandsTestSupport.Actor a2 = this.support.player("A2");
        CommandsTestSupport.Actor b1 = this.support.player("B1");
        CommandsTestSupport.Actor c1 = this.support.player("C1");
        this.support.api.assignPlayer(a1.player, alpha);
        this.support.api.assignPlayer(a2.player, alpha);
        this.support.api.assignPlayer(b1.player, beta);
        this.support.api.assignPlayer(c1.player, gamma);
        when(alpha.getMembers()).thenReturn(new HashMap<>(java.util.Collections.singletonMap(
            UUID.randomUUID(), mockMember())));
        when(beta.getMembers()).thenReturn(new HashMap<>(java.util.Collections.singletonMap(
            UUID.randomUUID(), mockMember())));
        when(alpha.getDtrString()).thenReturn("D1");
        when(alpha.getMaxDtrString()).thenReturn("M1");
        when(beta.getDtrString()).thenReturn("D2");
        when(beta.getMaxDtrString()).thenReturn("M2");
        this.support.vanish.vanished.add(c1.player);
        when(viewer.player.canSee(c1.player)).thenReturn(false);

        this.run("list", viewer);

        assertEquals(Arrays.asList("H 1 1", "F"), viewer.messages);
        assertEquals(2, this.support.server.components.size());
        String first = this.support.server.components.get(0).component[0].toPlainText();
        String second = this.support.server.components.get(1).component[0].toPlainText();
        assertTrue(first.contains("R 1|Alpha|2|1|D1|M1"));
        assertTrue(second.contains("R 2|Beta|1|1|D2|M2"));
        assertEquals(viewer.player, this.support.server.components.get(0).player);

        viewer.messages.clear();
        this.support.server.components.clear();
        this.run("list", viewer, "99");
        assertEquals(Collections.singletonList("PFno-page 1"), viewer.messages);
        assertTrue(this.support.server.components.isEmpty());

        viewer.messages.clear();
        this.run("list", viewer, "not-a-page");
        assertEquals(Arrays.asList("H 1 1", "F"), viewer.messages);
    }

    private static me.qiooip.lazarus.factions.FactionPlayer mockMember() {
        return org.mockito.Mockito.mock(me.qiooip.lazarus.factions.FactionPlayer.class);
    }

    @Test
    void showHandlesConsoleSelfFactionAndLookupFallbacks() {
        this.support.messages.commandsForPlayersOnly = "players-only";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";

        CommandsTestSupport.Actor console = this.support.console();
        this.run("show", console);
        assertEquals(Collections.singletonList("PFplayers-only"), console.messages);

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("show", player);
        assertEquals(Collections.singletonList("PFnot-in"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(player.player, faction);
        player.messages.clear();
        this.run("show", player);
        verify(faction).showInformation(player.player);

        player.messages.clear();
        this.run("show", player, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), player.messages);

        PlayerFaction target = this.playerFaction("Target");
        this.support.api.playerFactionsByName.put("Target", target);
        this.run("show", player, "Target");
        verify(target, times(2)).showInformation(player.player);

        PlayerFaction both = this.playerFaction("Both");
        this.support.api.playerFactionsByName.put("Both", both);
        this.run("show", player, "Both");
        verify(both, times(2)).showInformation(player.player);

        Faction unknown = org.mockito.Mockito.mock(Faction.class);
        UUID unknownId = UUID.randomUUID();
        this.support.api.factions.put(unknownId, unknown);
        this.support.api.factionNames.put("Unknown", unknownId);
        when(unknown.getName(any())).thenReturn("Unknown");
        player.messages.clear();
        this.run("show", player, "Unknown");
        verify(unknown).showInformation(player.player);
    }

    @Test
    void topHandlesUsageUnknownEmptyAndRendersLeaderboard() {
        this.support.messages.prefix = "P";
        this.support.messages.leaderboardsFactionCommandUsage = "usage";
        this.support.messages.leaderboardsTypeDoesntExist = "no-type <type>";
        this.support.messages.leaderboardsNoLeaderboards = "empty";
        this.support.messages.leaderboardsCommandHeader = "header";
        this.support.messages.leaderboardsCommandFooter = "footer";
        this.support.messages.factionsShowHoverText = "hover <faction>";

        CommandsTestSupport.Actor console = this.support.console();
        this.run("top", console);
        assertEquals(Collections.singletonList("Pusage"), console.messages);

        console.messages.clear();
        this.run("top", console, "missing");
        assertEquals(Collections.singletonList("Pno-type missing"), console.messages);

        FakeLeaderboard empty = new FakeLeaderboard();
        this.support.leaderboards.boards.put("kills", empty);
        console.messages.clear();
        this.run("top", console, "kills");
        assertEquals(Collections.singletonList("Pempty"), console.messages);

        FakeLeaderboard board = new FakeLeaderboard();
        board.title = "Top Kills";
        board.lineFormat = "ROW <number>|<faction>|<value>";
        CommandsTestSupport.Actor player = this.support.player("Viewer");
        PlayerFaction top = this.playerFaction("TopFaction");
        board.entries.add(new me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards.Entry(
            top.getId(), 12));
        this.support.leaderboards.boards.put("kills", board);
        this.run("top", player, "kills");
        assertEquals(Arrays.asList("header", "Top Kills", "footer"), player.messages);
        assertEquals(1, this.support.server.components.size());
        String text = this.support.server.components.get(0).component[0].toPlainText();
        assertTrue(text.contains("ROW 1|TopFaction|12"));
    }
}
