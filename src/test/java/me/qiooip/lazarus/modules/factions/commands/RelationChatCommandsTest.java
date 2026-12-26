package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionChatEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RelationChatCommandsTest extends CommandsTestBase {

    @Test
    void allyCoversDisabledUsageRoleLimitsAndRequestAcceptance() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.settings.factionMaxAllies = 0;
        this.support.messages.factionsAlliesDisabled = "allies-disabled";
        this.run("ally", console);
        assertEquals(Collections.singletonList("PFallies-disabled"), console.messages);

        this.support.settings.factionMaxAllies = 2;
        this.support.messages.factionsAllyUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsAllyCannotAllySelf = "self";
        this.support.messages.factionsAllyMaxAlliesSelf = "max-self";
        this.support.messages.factionsAllyMaxAlliesOthers = "max-others <faction>";
        this.support.messages.factionsAllyAlreadyAllies = "already <faction>";
        this.support.messages.factionsAllyAccepted = "accepted <faction>";
        this.support.messages.factionsAllyRequestAlreadySent = "sent <faction>";
        this.support.messages.factionsAllyRequestedSelf = "requested-self <faction>";
        this.support.messages.factionsAllyRequestedOthers = "requested-others <faction>";

        console.messages.clear();
        this.run("ally", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        CommandsTestSupport.Actor lonerActor = this.support.player("Loner");
        this.run("ally", lonerActor, "Other");
        assertEquals(Collections.singletonList("PFnot-in"), lonerActor.messages);

        PlayerFaction faction = this.playerFaction("Team");
        PlayerFaction target = this.playerFaction("Target");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("ally", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        captain.messages.clear();
        this.run("ally", captain, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), captain.messages);

        captain.messages.clear();
        this.run("ally", captain, "Team");
        assertEquals(Collections.singletonList("PFself"), captain.messages);

        when(faction.getAllies()).thenReturn(new ArrayList<>(Arrays.asList(UUID.randomUUID(), UUID.randomUUID())));
        captain.messages.clear();
        this.run("ally", captain, "Target");
        assertEquals(Collections.singletonList("PFmax-self"), captain.messages);
        when(faction.getAllies()).thenReturn(new ArrayList<>());

        when(target.getAllies()).thenReturn(new ArrayList<>(Arrays.asList(UUID.randomUUID(), UUID.randomUUID())));
        captain.messages.clear();
        this.run("ally", captain, "Target");
        assertEquals(Collections.singletonList("PFmax-others Target"), captain.messages);
        when(target.getAllies()).thenReturn(new ArrayList<>());

        when(faction.isAlly(target)).thenReturn(true);
        captain.messages.clear();
        this.run("ally", captain, "Target");
        assertEquals(Collections.singletonList("PFalready Target"), captain.messages);
        when(faction.isAlly(target)).thenReturn(false);

        target.getAllyInvitations().add(faction.getId());
        this.support.api.acceptAllyResult = false;
        this.messagesOf(faction).clear();
        this.messagesOf(target).clear();
        this.run("ally", captain, "Target");
        assertTrue(this.messagesOf(faction).isEmpty());
        assertTrue(this.messagesOf(target).isEmpty());

        this.support.api.acceptAllyResult = true;
        this.run("ally", captain, "Target");
        assertEquals(Collections.singletonList("PFaccepted Target"), this.messagesOf(faction));
        assertEquals(Collections.singletonList("PFaccepted Team"), this.messagesOf(target));

        target.getAllyInvitations().clear();
        faction.getAllyInvitations().add(target.getId());
        captain.messages.clear();
        this.run("ally", captain, "Target");
        assertEquals(Collections.singletonList("PFsent Target"), captain.messages);

        faction.getAllyInvitations().clear();
        this.messagesOf(faction).clear();
        this.messagesOf(target).clear();
        this.run("ally", captain, "Target");
        assertTrue(faction.getAllyInvitations().contains(target.getId()));
        assertEquals(Collections.singletonList("PFrequested-self Target"), this.messagesOf(faction));
        assertEquals(Collections.singletonList("PFrequested-others Team"), this.messagesOf(target));
    }

    @Test
    void unallyCoversDisabledUsageAndRemoval() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.settings.factionMaxAllies = 0;
        this.support.messages.factionsAlliesDisabled = "disabled";
        this.run("unally", console);
        assertEquals(Collections.singletonList("PFdisabled"), console.messages);

        this.support.settings.factionMaxAllies = 2;
        this.support.messages.factionsUnallyUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsUnallyNotAllies = "not-allies <faction>";
        this.support.messages.factionsUnallyRemoved = "removed <faction>";

        console.messages.clear();
        this.run("unally", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        PlayerFaction target = this.playerFaction("Target");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("unally", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        captain.messages.clear();
        this.run("unally", captain, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), captain.messages);

        when(faction.isAlly(target)).thenReturn(false);
        captain.messages.clear();
        this.run("unally", captain, "Target");
        assertEquals(Collections.singletonList("PFnot-allies Target"), captain.messages);

        when(faction.isAlly(target)).thenReturn(true);
        this.support.api.removeAllyResult = false;
        this.messagesOf(faction).clear();
        this.run("unally", captain, "Target");
        assertTrue(this.messagesOf(faction).isEmpty());

        this.support.api.removeAllyResult = true;
        this.run("unally", captain, "Target");
        assertEquals(Collections.singletonList("PFremoved Target"), this.messagesOf(faction));
        assertEquals(Collections.singletonList("PFremoved Team"), this.messagesOf(target));
    }

    @Test
    void chatCommandCyclesSetsTypesAndSendsMessagesOrCancels() {
        String oldFactionFormat = Language.FACTION_CHAT_FACTION_FORMAT;
        String oldAllyFormat = Language.FACTION_CHAT_ALLY_FORMAT;
        try {
            Language.FACTION_CHAT_FACTION_FORMAT = "F <player>|<message>";
            Language.FACTION_CHAT_ALLY_FORMAT = "A <player>|<message>";
            this.support.messages.factionsNotInFactionSelf = "not-in";
            this.support.messages.factionsAlliesDisabled = "disabled";
            this.support.messages.factionsChatCommandChanged = "type <type>";

            CommandsTestSupport.Actor loner = this.support.player("Loner");
            this.run("chat", loner);
            assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

            PlayerFaction faction = this.playerFaction("Team");
            CommandsTestSupport.Actor player = playerWithFaction("Player", faction, Role.MEMBER);
            FactionPlayer fplayer = this.member(faction, player, Role.MEMBER);
            when(fplayer.getChatType()).thenReturn(ChatType.PUBLIC);

            this.support.settings.factionMaxAllies = 0;
            this.run("chat", player, "ally");
            assertEquals(Collections.singletonList("PFdisabled"), player.messages);

            this.support.settings.factionMaxAllies = 2;
            this.run("chat", player, "ally");
            verify(fplayer).setChatType(ChatType.ALLY);
            assertEquals(Arrays.asList("PFdisabled", "PFtype Ally"), player.messages);

            this.run("chat", player, "p");
            verify(fplayer).setChatType(ChatType.PUBLIC);
            assertEquals(Arrays.asList("PFdisabled", "PFtype Ally", "PFtype Public"), player.messages);

            when(fplayer.getChatType()).thenReturn(ChatType.FACTION);
            CommandsTestSupport.Actor member1 = this.support.player("Member1");
            CommandsTestSupport.Actor member2 = this.support.player("Member2");
            when(faction.getOnlinePlayers()).thenReturn(Arrays.asList(member1.player, member2.player));
            this.run("chat", player, "hello", "there");
            assertEquals(Collections.singletonList("F Player|hello there"), member1.messages);
            assertEquals(Collections.singletonList("F Player|hello there"), member2.messages);

            when(fplayer.getChatType()).thenReturn(ChatType.ALLY);
            PlayerFaction ally = this.playerFaction("Ally");
            CommandsTestSupport.Actor allyMember = this.support.player("AllyMember");
            when(faction.getAlliesAsFactions()).thenReturn(Collections.singletonList(ally));
            when(ally.getOnlinePlayers()).thenReturn(Collections.singletonList(allyMember.player));
            this.run("chat", player, "hi");
            assertEquals("A Player|hi", member1.messages.get(1));
            assertEquals(Collections.singletonList("A Player|hi"), allyMember.messages);

            member1.messages.clear();
            member2.messages.clear();
            this.support.bukkit.beforeDispatch = event -> {
                if(event instanceof FactionChatEvent) ((FactionChatEvent) event).setCancelled(true);
            };
            this.run("chat", player, "blocked");
            assertTrue(member1.messages.isEmpty());
            assertTrue(member2.messages.isEmpty());
            this.support.bukkit.beforeDispatch = null;
        } finally {
            Language.FACTION_CHAT_FACTION_FORMAT = oldFactionFormat;
            Language.FACTION_CHAT_ALLY_FORMAT = oldAllyFormat;
        }
    }

    @Test
    void announcementSetsAndClearsWithRoleChecks() {
        this.support.messages.factionsAnnouncementUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsAnnouncementRemoved = "removed";
        this.support.messages.factionsAnnouncementMessage = "ann <message>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("announcement", loner);
        assertEquals(Collections.singletonList("PFusage"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("announcement", member, "Hello");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        this.run("announcement", captain, "off");
        verify(faction).setAnnouncement(null);
        assertEquals(Collections.singletonList("PFremoved"), captain.messages);

        captain.messages.clear();
        this.run("announcement", captain, "remove");
        assertEquals(Collections.singletonList("PFremoved"), captain.messages);

        captain.messages.clear();
        this.run("announcement", captain, "delete");
        assertEquals(Collections.singletonList("PFremoved"), captain.messages);

        when(faction.getAnnouncement()).thenReturn("Welcome all");
        this.messagesOf(faction).clear();
        this.run("announcement", captain, "Welcome", "all");
        verify(faction).setAnnouncement("Welcome all");
        assertEquals(Collections.singletonList("PFann Welcome all"), this.messagesOf(faction));
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);
        assertTrue(member.messages.size() == 1 && messagesOf(faction).size() == 1);
    }
}
