package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import net.md_5.bungee.api.chat.BaseComponent;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MembershipCommandsTest extends CommandsTestBase {

    @Test
    void createValidatesNameAndMembershipAndBroadcasts() {
        CommandsTestSupport.Actor player = this.support.player("Player");
        this.support.messages.factionsCreateUsage = "usage";
        this.support.messages.factionsBlockedFactionName = "blocked";
        this.support.messages.factionsNameTooShort = "short";
        this.support.messages.factionsNameTooBig = "big";
        this.support.messages.factionsNameNotAlphanumeric = "alnum";
        this.support.messages.factionsFactionAlreadyExists = "exists <name>";
        this.support.messages.factionsAlreadyInFactionSelf = "already";
        this.support.messages.factionsCreated = "created <player>|<name>";

        this.run("create", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        this.support.settings.factionNameDisallowedNames.add("bad");
        player.messages.clear();
        this.run("create", player, "bad");
        assertEquals(Collections.singletonList("PFblocked"), player.messages);

        player.messages.clear();
        this.run("create", player, "ab");
        assertEquals(Collections.singletonList("PFshort"), player.messages);

        player.messages.clear();
        this.run("create", player, "abcdefghijklmnopq");
        assertEquals(Collections.singletonList("PFbig"), player.messages);

        player.messages.clear();
        this.run("create", player, "Bad!");
        assertEquals(Collections.singletonList("PFalnum"), player.messages);

        this.systemFaction("Taken");
        player.messages.clear();
        this.run("create", player, "Taken");
        assertEquals(Collections.singletonList("PFexists Taken"), player.messages);

        PlayerFaction own = this.playerFaction("Own");
        this.support.api.assignPlayer(player.player, own);
        player.messages.clear();
        this.run("create", player, "NewTeam");
        assertEquals(Collections.singletonList("PFalready"), player.messages);

        this.support.api.assignPlayer(player.player, null);
        this.support.api.createPlayerResult = false;
        this.support.server.broadcasts.clear();
        player.messages.clear();
        this.run("create", player, "NewTeam");
        assertTrue(this.support.server.broadcasts.isEmpty());

        this.support.api.createPlayerResult = true;
        this.support.api.createdPlayerCalls.clear();
        this.run("create", player, "NewTeam");
        assertEquals(Collections.singletonList("NewTeam:Player"), this.support.api.createdPlayerCalls);
        assertEquals(Collections.singletonList("created Player|NewTeam"), this.support.server.broadcasts);
    }

    @Test
    void disbandChecksRoleFrozenRaidableEotwAndDisbandResult() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsMustBeLeader = "leader";
        this.support.messages.factionsCannotDisbandWhileRegenerating = "frozen";
        this.support.messages.factionsDisbandRaidableDeny = "raidable";
        this.support.messages.factionsDisbanded = "disbanded <player>|<name>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("disband", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        member.messages.clear();
        this.run("disband", member);
        assertEquals(Collections.singletonList("PFleader"), member.messages);

        when(faction.isFrozen()).thenReturn(true);
        leader.messages.clear();
        this.run("disband", leader);
        assertEquals(Collections.singletonList("PFfrozen"), leader.messages);

        this.support.settings.factionDisbandWhileFrozen = true;
        when(faction.isRaidable()).thenReturn(true);
        leader.messages.clear();
        this.run("disband", leader);
        assertEquals(Collections.singletonList("PFraidable"), leader.messages);

        this.support.eotw.active = true;
        this.support.api.disbandByUuidResult = false;
        this.support.server.broadcasts.clear();
        leader.messages.clear();
        this.run("disband", leader);
        assertTrue(this.support.server.broadcasts.isEmpty());

        this.support.api.disbandByUuidResult = true;
        this.run("disband", leader);
        assertEquals(Collections.singletonList("disbanded Leader|Team"), this.support.server.broadcasts);
    }

    @Test
    void inviteValidatesRoleTargetInvitationsLimitAndSendsComponents() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.messages.factionsInviteUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsAlreadyInFactionOthers = "in-faction <player>";
        this.support.messages.factionsInviteAlreadyInvited = "invited <player>";
        this.support.messages.factionsInviteFactionFull = "full";
        this.support.messages.factionsInviteHoverText = "hover <faction>";
        this.support.messages.factionsInvitedSelf = "self <name>";
        this.support.messages.factionsInvitedOthers = "others <player>";
        when(faction.getMembers()).thenReturn(new java.util.HashMap<>());

        this.run("invite", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("invite", loner, "Target");
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        member.messages.clear();
        this.run("invite", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        this.support.offline("Ghost", false, false);
        leader.messages.clear();
        this.run("invite", leader, "Ghost");
        assertEquals(Collections.singletonList("PFnot-found Ghost"), leader.messages);

        this.member(faction, target, Role.MEMBER);
        leader.messages.clear();
        this.run("invite", leader, "Target");
        assertEquals(Collections.singletonList("PFin-faction Target"), leader.messages);

        when(faction.getMember(target.player)).thenReturn(null);
        when(faction.getMember((org.bukkit.OfflinePlayer) target.player)).thenReturn(null);
        when(faction.getMember(target.uuid)).thenReturn(null);
        faction.getPlayerInvitations().add("Target");
        leader.messages.clear();
        this.run("invite", leader, "Target");
        assertEquals(Collections.singletonList("PFinvited Target"), leader.messages);
        faction.getPlayerInvitations().clear();

        this.support.settings.factionPlayerLimit = 0;
        leader.messages.clear();
        this.run("invite", leader, "Target");
        assertEquals(Collections.singletonList("PFfull"), leader.messages);

        this.support.settings.factionPlayerLimit = 20;
        this.support.server.components.clear();
        this.messagesOf(faction).clear();
        leader.messages.clear();
        this.run("invite", leader, "Target");
        assertTrue(faction.getPlayerInvitations().contains("Target"));
        assertEquals(Collections.singletonList("PFothers Target"), this.messagesOf(faction));
        assertEquals(1, this.support.server.components.size());
        assertEquals(target.player, this.support.server.components.get(0).player);
        StringBuilder componentText = new StringBuilder();
        for(BaseComponent part : this.support.server.components.get(0).component) {
            componentText.append(part.toPlainText());
        }
        assertTrue(componentText.toString().contains("PFself Team"));

        target.online(false);
        this.support.server.components.clear();
        faction.getPlayerInvitations().clear();
        this.run("invite", leader, "Target");
        assertTrue(faction.getPlayerInvitations().contains("Target"));
        assertTrue(this.support.server.components.isEmpty());
    }

    @Test
    void uninviteClearsAllOrSingleInvitation() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        this.support.messages.factionsUninviteUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsUninviteAll = "all <player>";
        this.support.messages.factionsUninviteNotInvited = "not-invited <player>";
        this.support.messages.factionsUninviteUninvited = "uninvited <player>";

        this.run("uninvite", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        member.messages.clear();
        this.run("uninvite", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        CommandsTestSupport.Actor nonLeader = playerWithFaction("Other", this.playerFaction("OtherFaction"),
            Role.CAPTAIN);
        faction.getPlayerInvitations().add("Target");
        this.messagesOf(faction).clear();
        leader.messages.clear();
        this.run("uninvite", leader, "Target");
        assertTrue(faction.getPlayerInvitations().isEmpty());
        assertEquals(Collections.singletonList("PFuninvited Target"), this.messagesOf(faction));

        leader.messages.clear();
        this.run("uninvite", leader, "Target");
        assertEquals(Collections.singletonList("PFnot-invited Target"), leader.messages);

        faction.getPlayerInvitations().add("A");
        faction.getPlayerInvitations().add("B");
        this.messagesOf(faction).clear();
        this.run("uninvite", leader, "ALL");
        assertTrue(faction.getPlayerInvitations().isEmpty());
        assertEquals(Collections.singletonList("PFall Leader"), this.messagesOf(faction));
        assertTrue(nonLeader != null);
    }

    @Test
    void joinValidatesMembershipInvitationLimitFrozenAndJoinResult() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor player = this.support.player("Player");
        this.support.messages.factionsJoinUsage = "usage";
        this.support.messages.factionsAlreadyInFactionSelf = "already";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsNotInvited = "not-invited <name>";
        this.support.messages.factionsJoinFactionFull = "full <faction>";
        this.support.messages.factionsCannotJoinWhileRegenerating = "frozen <faction>";
        this.support.messages.factionsJoined = "joined <player>";
        when(faction.getMembers()).thenReturn(new java.util.HashMap<>());

        this.run("join", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        this.support.api.assignPlayer(player.player, this.playerFaction("Own"));
        player.messages.clear();
        this.run("join", player, "Team");
        assertEquals(Collections.singletonList("PFalready"), player.messages);

        this.support.api.assignPlayer(player.player, null);
        player.messages.clear();
        this.run("join", player, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), player.messages);

        player.messages.clear();
        this.run("join", player, "Team");
        assertEquals(Collections.singletonList("PFnot-invited Team"), player.messages);

        faction.getPlayerInvitations().add("Player");
        this.support.settings.factionPlayerLimit = 0;
        player.messages.clear();
        this.run("join", player, "Team");
        assertEquals(Collections.singletonList("PFfull Team"), player.messages);

        this.support.settings.factionPlayerLimit = 20;
        when(faction.isFrozen()).thenReturn(true);
        player.messages.clear();
        this.run("join", player, "Team");
        assertEquals(Collections.singletonList("PFfrozen Team"), player.messages);

        this.support.settings.factionJoinWhileFrozen = true;
        this.support.api.joinResult = false;
        this.messagesOf(faction).clear();
        player.messages.clear();
        this.run("join", player, "Team");
        assertTrue(this.messagesOf(faction).isEmpty());

        this.support.api.joinResult = true;
        this.run("join", player, "Team");
        assertEquals(Collections.singletonList("PFjoined Player"), this.messagesOf(faction));

        when(faction.isOpen()).thenReturn(true);
        when(faction.isFrozen()).thenReturn(false);
        this.messagesOf(faction).clear();
        this.run("join", player, "Team");
        assertEquals(Collections.singletonList("PFjoined Player"), this.messagesOf(faction));
    }

    @Test
    void leaveChecksLeaderFrozenOwnClaimAndResult() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsLeaderLeave = "leader-leave";
        this.support.messages.factionsCannotLeaveWhileRegenerating = "frozen";
        this.support.messages.factionsCannotLeaveWhileInOwnClaim = "in-claim";
        this.support.messages.factionsLeftSelf = "left <name>";
        this.support.messages.factionsLeftOthers = "others <player>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("leave", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        leader.messages.clear();
        this.run("leave", leader);
        assertEquals(Collections.singletonList("PFleader-leave"), leader.messages);

        when(faction.isFrozen()).thenReturn(true);
        member.messages.clear();
        this.run("leave", member);
        assertEquals(Collections.singletonList("PFfrozen"), member.messages);

        this.support.settings.factionLeaveWhileFrozen = true;
        when(faction.isFrozen()).thenReturn(false);
        CommandsTestSupport.FakeClaim claim = new CommandsTestSupport.FakeClaim(faction, member.world,
            0, 10, 0, 10);
        this.support.claims.claimAt = claim;
        member.messages.clear();
        this.run("leave", member);
        assertEquals(Collections.singletonList("PFin-claim"), member.messages);

        this.support.claims.claimAt = null;
        this.support.api.leaveResult = false;
        this.messagesOf(faction).clear();
        member.messages.clear();
        this.run("leave", member);
        assertTrue(this.messagesOf(faction).isEmpty());

        this.support.api.leaveResult = true;
        this.run("leave", member);
        assertEquals(Collections.singletonList("PFleft Team"), member.messages);
        assertEquals(Collections.singletonList("PFothers Member"), this.messagesOf(faction));
    }

    @Test
    void kickValidatesHierarchyAndNotifiesTargetAndFaction() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.messages.factionsKickUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsNotInFactionOthers = "not-in-others <player>";
        this.support.messages.factionsNoPermissionRole = "role-denied <player>";
        this.support.messages.factionsKickedSelf = "kicked-self <name>";
        this.support.messages.factionsKickedOthers = "kicked <player>";

        this.run("kick", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        member.messages.clear();
        this.run("kick", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        this.support.offline("Ghost", false, false);
        leader.messages.clear();
        this.run("kick", leader, "Ghost");
        assertEquals(Collections.singletonList("PFnot-found Ghost"), leader.messages);

        leader.messages.clear();
        this.run("kick", leader, "Target");
        assertEquals(Collections.singletonList("PFnot-in-others Target"), leader.messages);

        this.member(faction, target, Role.CAPTAIN);
        captain.messages.clear();
        this.run("kick", captain, "Target");
        assertEquals(Collections.singletonList("PFrole-denied Target"), captain.messages);

        this.member(faction, target, Role.MEMBER);
        this.support.api.kickResult = false;
        this.messagesOf(faction).clear();
        leader.messages.clear();
        this.run("kick", leader, "Target");
        assertTrue(this.messagesOf(faction).isEmpty());

        this.support.api.kickResult = true;
        this.support.api.kickedCalls.clear();
        target.messages.clear();
        this.messagesOf(faction).clear();
        leader.messages.clear();
        this.run("kick", leader, "Target");
        assertEquals(Collections.singletonList("PFkicked-self Team"), target.messages);
        assertEquals(Collections.singletonList("PFkicked Target"), this.messagesOf(faction));
        assertEquals(Collections.singletonList(target.uuid.toString()), this.support.api.kickedCalls);
    }

    @Test
    void promoteValidatesTargetAndRoleAndUpdatesTab() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.offline(leader);
        this.support.messages.factionsPromoteUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsMustBeLeader = "leader";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsCannotPromoteSelf = "self";
        this.support.messages.factionsNotInFactionOthers = "not-in-others <player>";
        this.support.messages.factionsPromoteMaxPromote = "max";
        this.support.messages.factionsPromotePromoted = "promoted <player>|<role>";

        this.run("promote", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        member.messages.clear();
        this.run("promote", member, "Target");
        assertEquals(Collections.singletonList("PFleader"), member.messages);

        leader.messages.clear();
        this.run("promote", leader, "Leader");
        assertEquals(Collections.singletonList("PFself"), leader.messages);

        leader.messages.clear();
        this.run("promote", leader, "Target");
        assertEquals(Collections.singletonList("PFnot-in-others Target"), leader.messages);

        this.member(faction, target, Role.LEADER);
        leader.messages.clear();
        this.run("promote", leader, "Target");
        assertEquals(Collections.singletonList("PFmax"), leader.messages);

        FactionPlayer memberTarget = this.member(faction, target, Role.MEMBER);
        this.support.settings.tabEnabled = true;
        this.support.tab.updates.clear();
        this.messagesOf(faction).clear();
        this.run("promote", leader, "Target");
        verify(memberTarget).setRole(Role.CAPTAIN);
        assertEquals(Collections.singletonList(faction), this.support.tab.updates);
        assertEquals(Collections.singletonList("PFpromoted Target|Captain"), this.messagesOf(faction));
    }

    @Test
    void demoteValidatesTargetAndRoleAndUpdatesTab() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.offline(leader);
        this.support.messages.factionsDemoteUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsMustBeLeader = "leader";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsCannotDemoteSelf = "self";
        this.support.messages.factionsNotInFactionOthers = "not-in-others <player>";
        this.support.messages.factionsDemoteMinDemote = "min";
        this.support.messages.factionsDemoteDemoted = "demoted <player>|<role>";

        this.run("demote", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        leader.messages.clear();
        this.run("demote", leader, "Leader");
        assertEquals(Collections.singletonList("PFself"), leader.messages);

        leader.messages.clear();
        this.run("demote", leader, "Other");
        assertEquals(Collections.singletonList("PFnot-found Other"), leader.messages);

        leader.messages.clear();
        this.run("demote", leader, "Target");
        assertEquals(Collections.singletonList("PFnot-in-others Target"), leader.messages);

        this.member(faction, target, Role.MEMBER);
        leader.messages.clear();
        this.run("demote", leader, "Target");
        assertEquals(Collections.singletonList("PFmin"), leader.messages);

        FactionPlayer captainTarget = this.member(faction, target, Role.CAPTAIN);
        this.support.settings.tabEnabled = true;
        this.support.tab.updates.clear();
        this.messagesOf(faction).clear();
        this.run("demote", leader, "Target");
        verify(captainTarget).setRole(Role.MEMBER);
        assertEquals(Collections.singletonList(faction), this.support.tab.updates);
        assertEquals(Collections.singletonList("PFdemoted Target|Member"), this.messagesOf(faction));
    }

    @Test
    void leaderTransfersLeadershipAndValidatesGuards() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        this.support.offline(leader);
        this.support.messages.factionsLeaderUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsMustBeLeader = "leader";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsLeaderAlreadyLeader = "already";
        this.support.messages.factionsNotInFactionOthers = "not-in-others <player>";
        this.support.messages.factionsLeaderLeaderChanged = "changed <player>|<target>";

        this.run("leader", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        leader.messages.clear();
        this.run("leader", leader, "Leader");
        assertEquals(Collections.singletonList("PFalready"), leader.messages);

        leader.messages.clear();
        this.run("leader", leader, "Ghost");
        assertEquals(Collections.singletonList("PFnot-found Ghost"), leader.messages);

        leader.messages.clear();
        this.run("leader", leader, "Target");
        assertEquals(Collections.singletonList("PFnot-in-others Target"), leader.messages);

        FactionPlayer leaderMember = this.member(faction, leader, Role.LEADER);
        FactionPlayer targetMember = this.member(faction, target, Role.MEMBER);
        this.support.settings.tabEnabled = true;
        this.support.tab.updates.clear();
        this.messagesOf(faction).clear();
        this.run("leader", leader, "Target");
        verify(leaderMember).setRole(Role.CO_LEADER);
        verify(targetMember).setRole(Role.LEADER);
        assertEquals(Collections.singletonList(faction), this.support.tab.updates);
        assertEquals(Collections.singletonList("PFchanged Leader|Target"), this.messagesOf(faction));
    }

    @Test
    void renameValidatesNameAndBroadcasts() {
        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        this.support.messages.factionsRenameUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsMustBeLeader = "leader";
        this.support.messages.factionsRenameSameName = "same <name>";
        this.support.messages.factionsBlockedFactionName = "blocked";
        this.support.messages.factionsNameTooShort = "short";
        this.support.messages.factionsNameTooBig = "big";
        this.support.messages.factionsNameNotAlphanumeric = "alnum";
        this.support.messages.factionsFactionAlreadyExists = "exists <name>";
        this.support.messages.factionsRenamed = "renamed <name>|<newName>";

        this.run("rename", leader);
        assertEquals(Collections.singletonList("PFusage"), leader.messages);

        member.messages.clear();
        this.run("rename", member, "New");
        assertEquals(Collections.singletonList("PFleader"), member.messages);

        leader.messages.clear();
        this.run("rename", leader, "team");
        assertEquals(Collections.singletonList("PFsame team"), leader.messages);

        this.support.settings.factionNameDisallowedNames.add("bad");
        leader.messages.clear();
        this.run("rename", leader, "bad");
        assertEquals(Collections.singletonList("PFblocked"), leader.messages);

        leader.messages.clear();
        this.run("rename", leader, "ab");
        assertEquals(Collections.singletonList("PFshort"), leader.messages);

        leader.messages.clear();
        this.run("rename", leader, "abcdefghijklmnopq");
        assertEquals(Collections.singletonList("PFbig"), leader.messages);

        leader.messages.clear();
        this.run("rename", leader, "Bad!");
        assertEquals(Collections.singletonList("PFalnum"), leader.messages);

        this.playerFaction("Taken");
        leader.messages.clear();
        this.run("rename", leader, "Taken");
        assertEquals(Collections.singletonList("PFexists Taken"), leader.messages);

        when(faction.setName(leader.sender(), "Better", false)).thenReturn(false);
        this.support.server.broadcasts.clear();
        this.run("rename", leader, "Better");
        assertTrue(this.support.server.broadcasts.isEmpty());

        when(faction.setName(leader.sender(), "Better", false)).thenReturn(true);
        this.run("rename", leader, "Better");
        verify(faction, times(2)).setName(leader.sender(), "Better", false);
        assertEquals(Collections.singletonList("renamed Team|Better"), this.support.server.broadcasts);
    }
}
