package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport.FakeClaim;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelection;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ForceClaimUtilityAdminCommandsTest extends CommandsTestBase {

    private void grantForce(CommandsTestSupport.Actor console) {
        console.grant("lazarus.factions.forcedemote");
        console.grant("lazarus.factions.forcejoin");
        console.grant("lazarus.factions.forcekick");
        console.grant("lazarus.factions.forceleader");
        console.grant("lazarus.factions.forcepromote");
        console.grant("lazarus.factions.forcerename");
    }

    @Test
    void forceDemoteCoversGuardsAndSuccess() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsForceDemoteUsage = "usage";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsNotInFaction = "not-in <player>";
        this.support.messages.factionsForceDemoteCannotDemoteLeader = "leader";
        this.support.messages.factionsForceDemoteMinDemote = "min";
        this.support.messages.factionsForceDemotedSender = "sender <player>|<role>";
        this.support.messages.factionsForceDemotedFaction = "faction <player>|<role>";

        this.run("forcedemote", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        this.support.offline("Ghost", false, false);
        console.messages.clear();
        this.run("forcedemote", console, "Ghost");
        assertEquals(Collections.singletonList("PFnot-found Ghost"), console.messages);

        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        console.messages.clear();
        this.run("forcedemote", console, "Target");
        assertEquals(Collections.singletonList("PFnot-in Target"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(target.player, faction);
        FactionPlayer leader = this.member(faction, target, Role.LEADER);
        console.messages.clear();
        this.run("forcedemote", console, "Target");
        assertEquals(Collections.singletonList("PFleader"), console.messages);

        FactionPlayer min = this.member(faction, target, Role.MEMBER);
        console.messages.clear();
        this.run("forcedemote", console, "Target");
        assertEquals(Collections.singletonList("PFmin"), console.messages);

        FactionPlayer captain = this.member(faction, target, Role.CAPTAIN);
        this.support.settings.tabEnabled = true;
        console.messages.clear();
        this.run("forcedemote", console, "Target");
        verify(captain).setRole(Role.MEMBER);
        assertEquals(Collections.singletonList(faction), this.support.tab.updates);
        assertEquals(Collections.singletonList("PFsender Target|Member"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Target|Member"), this.messagesOf(faction));
    }

    @Test
    void forceJoinCoversGuardsAndSuccess() {
        CommandsTestSupport.Actor console = this.support.console();
        CommandsTestSupport.Actor player = this.support.player("Player");
        this.support.messages.factionsForceJoinUsage = "usage";
        this.support.messages.factionsAlreadyInFactionSelf = "already";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsForceJoined = "joined <player>";

        this.run("forcejoin", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction own = this.playerFaction("Own");
        this.support.api.assignPlayer(player.player, own);
        console.messages.clear();
        this.run("forcejoin", player, "Target");
        assertEquals(Collections.singletonList("PFalready"), player.messages);

        this.support.api.assignPlayer(player.player, null);
        player.messages.clear();
        this.run("forcejoin", player, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), player.messages);

        PlayerFaction target = this.playerFaction("Target");
        this.support.api.joinResult = false;
        player.messages.clear();
        this.run("forcejoin", player, "Target");
        assertTrue(this.support.api.joinedCalls.contains("Player->Target"));
        assertTrue(this.messagesOf(target).isEmpty());

        this.support.api.joinResult = true;
        this.support.api.joinedCalls.clear();
        this.run("forcejoin", player, "Target");
        assertEquals(Collections.singletonList("Player->Target"), this.support.api.joinedCalls);
        assertEquals(Collections.singletonList("PFjoined Player"), this.messagesOf(target));

    }

    @Test
    void forceKickCoversGuardsAndNotifiesOnlineTargetAndFaction() {
        CommandsTestSupport.Actor console = this.support.console();
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.messages.factionsForceKickUsage = "usage";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsNotInFaction = "not-in <player>";
        this.support.messages.factionsForceKickCannotKickLeader = "leader";
        this.support.messages.factionsForceKickedSender = "sender <player>|<faction>";
        this.support.messages.factionsForceKickedSelf = "self <name>";
        this.support.messages.factionsForceKickedOthers = "others <player>";

        this.run("forcekick", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        this.support.offline("Ghost", false, false);
        console.messages.clear();
        this.run("forcekick", console, "Ghost");
        assertEquals(Collections.singletonList("PFnot-found Ghost"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(target.player, faction);
        FactionPlayer leader = this.member(faction, target, Role.LEADER);
        console.messages.clear();
        this.run("forcekick", console, "Target");
        assertEquals(Collections.singletonList("PFleader"), console.messages);

        FactionPlayer member = this.member(faction, target, Role.MEMBER);
        this.support.api.kickResult = false;
        console.messages.clear();
        this.run("forcekick", console, "Target");
        assertTrue(console.messages.isEmpty());
        assertEquals(1, this.support.api.kickedCalls.size());

        this.support.api.kickResult = true;
        this.messagesOf(faction).clear();
        target.messages.clear();
        console.messages.clear();
        this.run("forcekick", console, "Target");
        assertEquals(Collections.singletonList("PFsender Target|Team"), console.messages);
        assertEquals(Collections.singletonList("PFself Team"), target.messages);
        assertEquals(Collections.singletonList("PFothers Target"), this.messagesOf(faction));
        verify(member, never()).setRole(any(Role.class));
    }

    @Test
    void forceLeaderTransfersLeadershipAndUpdatesTab() {
        CommandsTestSupport.Actor console = this.support.console();
        CommandsTestSupport.Actor target = this.support.player("Target");
        CommandsTestSupport.Actor oldLeaderActor = this.support.player("OldLeader");
        this.support.offline(target);
        this.support.messages.factionsForceLeaderUsage = "usage";
        this.support.messages.factionsNotInFaction = "not-in <player>";
        this.support.messages.factionsForceLeaderAlreadyLeader = "already <player>";
        this.support.messages.factionsForceLeaderChangedSender = "sender <player>|<faction>";
        this.support.messages.factionsForceLeaderChangedFaction = "faction <sender>|<player>";

        this.run("forceleader", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(target.player, faction);
        FactionPlayer leader = this.member(faction, target, Role.LEADER);
        console.messages.clear();
        this.run("forceleader", console, "Target");
        assertEquals(Collections.singletonList("PFalready Target"), console.messages);

        FactionPlayer oldLeader = this.member(faction, oldLeaderActor, Role.LEADER);
        FactionPlayer member = this.member(faction, target, Role.MEMBER);
        when(faction.getLeader()).thenReturn(oldLeader);
        this.support.settings.tabEnabled = true;
        this.support.tab.updates.clear();
        console.messages.clear();
        this.run("forceleader", console, "Target");
        verify(oldLeader).setRole(Role.CO_LEADER);
        verify(member).setRole(Role.LEADER);
        assertEquals(Collections.singletonList(faction), this.support.tab.updates);
        assertEquals(Collections.singletonList("PFsender Target|Team"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|Target"), this.messagesOf(faction));
    }

    @Test
    void forcePromotePromotesRoleOrReportsMaximum() {
        CommandsTestSupport.Actor console = this.support.console();
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.messages.factionsForcePromoteUsage = "usage";
        this.support.messages.factionsNotInFaction = "not-in <player>";
        this.support.messages.factionsForcePromoteMaxPromote = "max";
        this.support.messages.factionsForcePromotedSender = "sender <player>|<role>";
        this.support.messages.factionsForcePromotedFaction = "faction <player>|<role>";

        this.run("forcepromote", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(target.player, faction);
        FactionPlayer leader = this.member(faction, target, Role.LEADER);
        console.messages.clear();
        this.run("forcepromote", console, "Target");
        assertEquals(Collections.singletonList("PFmax"), console.messages);

        FactionPlayer member = this.member(faction, target, Role.MEMBER);
        this.support.settings.tabEnabled = true;
        console.messages.clear();
        this.run("forcepromote", console, "Target");
        verify(member).setRole(Role.CAPTAIN);
        assertEquals(Collections.singletonList(faction), this.support.tab.updates);
        assertEquals(Collections.singletonList("PFsender Target|Captain"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Target|Captain"), this.messagesOf(faction));
    }

    @Test
    void forceRenameValidatesNameAndBroadcasts() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsForceRenameUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsForceRenameSameName = "same <name>";
        this.support.messages.factionsBlockedFactionName = "blocked";
        this.support.messages.factionsNameTooShort = "short";
        this.support.messages.factionsNameTooBig = "big";
        this.support.messages.factionsNameNotAlphanumeric = "alnum";
        this.support.messages.factionsFactionAlreadyExists = "exists <name>";
        this.support.messages.factionsForceRenamed = "renamed <name>|<newName>";

        this.run("forcerename", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        console.messages.clear();
        this.run("forcerename", console, "Missing", "New");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        console.messages.clear();
        this.run("forcerename", console, "Team", "team");
        assertEquals(Collections.singletonList("PFsame team"), console.messages);

        this.support.settings.factionNameDisallowedNames.add("bad");
        console.messages.clear();
        this.run("forcerename", console, "Team", "BAD");
        assertEquals(Collections.singletonList("PFblocked"), console.messages);

        console.messages.clear();
        this.run("forcerename", console, "Team", "ab");
        assertEquals(Collections.singletonList("PFshort"), console.messages);

        console.messages.clear();
        this.run("forcerename", console, "Team", "abcdefghijklmnopq");
        assertEquals(Collections.singletonList("PFbig"), console.messages);

        console.messages.clear();
        this.run("forcerename", console, "Team", "Bad!");
        assertEquals(Collections.singletonList("PFalnum"), console.messages);

        PlayerFaction other = this.playerFaction("Other");
        console.messages.clear();
        this.run("forcerename", console, "Team", "Other");
        assertEquals(Collections.singletonList("PFexists Other"), console.messages);

        when(faction.setName(console.sender(), "Better", true)).thenReturn(false);
        console.messages.clear();
        this.support.server.broadcasts.clear();
        this.run("forcerename", console, "Team", "Better");
        assertTrue(this.support.server.broadcasts.isEmpty());

        when(faction.setName(console.sender(), "Better", true)).thenReturn(true);
        this.run("forcerename", console, "Team", "Better");
        verify(faction, times(2)).setName(console.sender(), "Better", true);
        assertEquals(Collections.singletonList("renamed Team|Better"), this.support.server.broadcasts);

        this.run("forcerename", this.support.console(), "Missing", "X");
    }

    @Test
    void claimForCoversSelectionFlowAndBroadcastsStaff() {
        CommandsTestSupport.Actor player = this.support.player("Player");
        this.support.offline(player);
        this.support.messages.factionsClaimForUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsClaimForNotSystemFaction = "not-system";
        this.support.messages.factionsClaimForMakeASelection = "make";
        this.support.messages.factionsClaimForSetBothPositions = "both";
        this.support.messages.factionsClaimForClaimOverlapping = "overlap";
        this.support.messages.factionsClaimForClaimClaimed = "claimed <player>|<faction>";

        this.run("claimfor", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        player.messages.clear();
        this.run("claimfor", player, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), player.messages);

        this.playerFaction("Team");
        player.messages.clear();
        this.run("claimfor", player, "Team");
        assertEquals(Collections.singletonList("PFnot-system"), player.messages);

        SystemFaction system = this.systemFaction("Spawn");
        player.messages.clear();
        this.run("claimfor", player, "Spawn");
        assertEquals(Collections.singletonList("PFmake"), player.messages);
        assertEquals(Collections.singletonList(FactionsSelectionType.SYSTEM_CLAIM), this.support.selections.toggled);
        assertTrue(this.support.selections.removed.isEmpty());

        this.support.selections.toggled.clear();
        player.messages.clear();
        this.support.selections.selection = new FactionsSelection(FactionsSelectionType.CLAIM, false, null, null);
        this.run("claimfor", player, "Spawn");
        assertEquals(Collections.singletonList("PFmake"), player.messages);
        assertEquals(Collections.singletonList(FactionsSelectionType.SYSTEM_CLAIM), this.support.selections.toggled);

        Location posOne = new Location(player.world, 10D, 64D, 20D);
        Location posTwo = new Location(player.world, 15D, 64D, 25D);
        this.support.selections.toggled.clear();
        this.support.selections.selection = new FactionsSelection(FactionsSelectionType.SYSTEM_CLAIM, false,
            posOne, posTwo);
        player.messages.clear();
        this.run("claimfor", player, "Spawn");
        assertEquals(Collections.singletonList("PFboth"), player.messages);

        this.support.selections.selection = new FactionsSelection(FactionsSelectionType.SYSTEM_CLAIM, true,
            posOne, posTwo);
        this.support.claims.claimsInSelection.add(new FakeClaim(system, player.world, 0, 1, 0, 1));
        player.messages.clear();
        this.run("claimfor", player, "Spawn");
        assertEquals(Collections.singletonList("PFoverlap"), player.messages);

        this.support.claims.claimsInSelection.clear();
        this.support.claims.addClaimResult = false;
        player.messages.clear();
        this.run("claimfor", player, "Spawn");
        assertTrue(player.messages.isEmpty());
        assertTrue(this.support.claims.created.size() >= 1);
        assertTrue(this.support.selections.removed.isEmpty());

        this.support.claims.addClaimResult = true;
        this.support.selections.removed.clear();
        player.messages.clear();
        this.support.server.permissionBroadcasts.clear();
        this.run("claimfor", player, "Spawn");
        assertEquals(1, this.support.claims.added.size());
        assertEquals(Collections.singletonList(player.player), this.support.selections.removed);
        assertEquals(1, this.support.server.permissionBroadcasts.size());
        assertEquals("lazarus.staff", this.support.server.permissionBroadcasts.get(0).permission);
        assertEquals("PFclaimed Player|§bSpawn", this.support.server.permissionBroadcasts.get(0).message);
    }

    @Test
    void clearClaimsRemovesClaimsResetsHomeAndCancelsTeleports() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsClearClaimsUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsClearClaimsClearedSender = "cleared <faction>";
        this.support.messages.factionsClearClaimsClearedFaction = "cleared-faction <player>";
        this.support.messages.factionsClearClaimsHomeTeleportCancelled = "home-cancelled";

        this.run("clearclaims", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        console.messages.clear();
        this.run("clearclaims", console, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);

        SystemFaction system = this.systemFaction("Spawn");
        this.support.claims.removeAllClaimsResult = false;
        console.messages.clear();
        this.run("clearclaims", console, "Spawn");
        assertTrue(console.messages.isEmpty());
        assertTrue(this.support.claims.removedAll.isEmpty());

        this.support.claims.removeAllClaimsResult = true;
        console.messages.clear();
        this.run("clearclaims", console, "Spawn");
        assertEquals(1, this.support.claims.removedAll.size());
        assertEquals(FactionsClaimChangeReason.UNCLAIM_ALL, this.support.claims.removedAll.get(0).reason);
        assertEquals(Collections.singletonList("PFcleared §bSpawn"), console.messages);
        assertTrue(this.support.api.homeTeleportChecks.isEmpty());

        PlayerFaction faction = this.playerFaction("Team");
        this.messagesOf(faction).clear();
        console.messages.clear();
        this.support.api.homeTeleportChecks.clear();
        this.run("clearclaims", console, "Team");
        verify(faction).setHome(null);
        assertEquals(Collections.singletonList("PFcleared-faction Console"), this.messagesOf(faction));
        assertEquals(1, this.support.api.homeTeleportChecks.size());
        assertEquals("home-cancelled", this.support.api.homeTeleportChecks.get(0).message);
        assertEquals(faction, this.support.api.homeTeleportChecks.get(0).faction);
    }

    @Test
    void removeClaimRemovesAndClearsHomeWhenContained() {
        CommandsTestSupport.Actor player = this.support.player("Player");
        this.support.messages.factionsRemoveClaimNoClaim = "no-claim";
        this.support.messages.factionsRemoveClaimRemovedSender = "removed <faction>|<location>";
        this.support.messages.factionsRemoveClaimRemovedFaction = "faction-removed <player>|<location>";
        this.support.messages.factionsUnclaimHomeTeleportCancelled = "home-cancelled";

        this.run("removeclaim", player);
        assertEquals(Collections.singletonList("PFno-claim"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        FakeClaim claim = new FakeClaim(faction, player.world, 0, 20, 0, 20);
        claim.centerOverride = new Location(player.world, 10.5D, 128D, 10.5D);
        this.support.claims.claimAt = claim;
        this.support.claims.removeClaimResult = false;
        player.messages.clear();
        this.run("removeclaim", player);
        assertTrue(player.messages.isEmpty());
        assertTrue(this.support.claims.removed.isEmpty());

        this.support.claims.removeClaimResult = true;
        player.messages.clear();
        this.messagesOf(faction).clear();
        Location home = new Location(player.world, 5D, 64D, 5D);
        when(faction.getHome()).thenReturn(home);
        claim.containsResult = true;
        this.run("removeclaim", player);
        assertEquals(Collections.singletonList(claim), this.support.claims.removed);
        assertEquals(Collections.singletonList("PFremoved Team|10,10"), player.messages);
        assertEquals(Collections.singletonList("PFfaction-removed Player|10,10"), this.messagesOf(faction));
        verify(faction).setHome(null);
        assertTrue(claim.containsCalled);
        assertEquals(1, this.support.api.homeTeleportChecks.size());
        assertEquals("home-cancelled", this.support.api.homeTeleportChecks.get(0).message);

        this.support.api.homeTeleportChecks.clear();
        claim.containsResult = false;
        this.messagesOf(faction).clear();
        player.messages.clear();
        this.run("removeclaim", player);
        verify(faction, times(1)).setHome(null);
        assertTrue(this.support.api.homeTeleportChecks.isEmpty());
    }

    @Test
    void chatSpyTogglesThroughApi() {
        CommandsTestSupport.Actor player = this.support.player("Admin");
        this.run("chatspy", player);
        assertEquals(Collections.singletonList("Admin"), this.support.api.toggledChatSpy);
    }

    @Test
    void saveLogsSavesFactionsPlayersAndClaimsAndMessagesSender() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSaved = "saved";
        this.run("save", console);
        assertEquals(Arrays.asList("&3===&b=============================================&3===",
            "&3===&b=============================================&3==="), this.support.log.messages);
        assertEquals(Collections.singletonList(true), this.support.api.saveFactionsCalls);
        assertEquals(Collections.singletonList("saveFactions:true:false"), this.support.api.calls);
        assertEquals(Collections.singletonList(true), this.support.api.savePlayersCalls);
        assertEquals(Collections.singletonList(true), this.support.claims.saveCalls);
        assertEquals(Collections.singletonList("PFsaved"), console.messages);
    }

    @Test
    void tpHereTeleportsOnlineMembersAndNotifiesOnlySuccessfulTargets() {
        CommandsTestSupport.Actor console = this.support.console();
        CommandsTestSupport.Actor sender = this.support.player("Leader");
        this.support.messages.factionsTpHereUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsTpHereTeleportedFaction = "teleported <player>";
        this.support.messages.factionsTpHereTeleportedSender = "sender <faction>";

        this.run("tphere", sender);
        assertEquals(Collections.singletonList("PFusage"), sender.messages);

        sender.messages.clear();
        this.run("tphere", sender, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), sender.messages);

        CommandsTestSupport.Actor online = this.support.player("Online");
        CommandsTestSupport.Actor offline = this.support.player("Offline");
        offline.teleportResult = false;
        PlayerFaction faction = this.playerFaction("Team");
        when(faction.getOnlinePlayers()).thenReturn(Arrays.asList(online.player, offline.player));
        sender.messages.clear();
        this.run("tphere", sender, "Team");
        assertEquals(Collections.singletonList(sender.player), online.teleportedEntities);
        assertEquals(Collections.singletonList(sender.player), offline.teleportedEntities);
        assertEquals(Collections.singletonList("PFteleported Leader"), online.messages);
        assertTrue(offline.messages.isEmpty());
        assertEquals(Collections.singletonList("PFsender Team"), sender.messages);
    }
}
