package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EconomyLivesCommandsTest extends CommandsTestBase {

    @Test
    void balanceReportsFactionBalance() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsBalanceMessage = "balance <amount>";

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("balance", player);
        assertEquals(Collections.singletonList("PFnot-in"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(player.player, faction);
        when(faction.getBalance()).thenReturn(321);
        player.messages.clear();
        this.run("bal", player);
        assertEquals(Collections.singletonList("PFbalance 321"), player.messages);
    }

    @Test
    void depositValidatesAmountsZeroAndCreditsFaction() {
        this.support.messages.factionsDepositUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsDepositNotEnoughMoney = "not-enough <amount>";
        this.support.messages.factionsDepositCanNotDepositZero = "zero";
        this.support.messages.factionsDepositDeposited = "deposited <player>|<amount>";

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("deposit", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        player.messages.clear();
        this.run("deposit", player, "10");
        assertEquals(Collections.singletonList("PFnot-in"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(player.player, faction);
        this.support.economy.balance = 100;
        player.messages.clear();
        this.run("deposit", player, "abc");
        assertEquals(Collections.singletonList("PFbad-number"), player.messages);

        player.messages.clear();
        this.run("deposit", player, "150");
        assertEquals(Collections.singletonList("PFnot-enough 100"), player.messages);

        player.messages.clear();
        this.run("deposit", player, "0");
        assertEquals(Collections.singletonList("PFzero"), player.messages);

        this.support.economy.balance = -5;
        this.support.economy.calls.clear();
        player.messages.clear();
        this.run("deposit", player, "all");
        assertEquals(Collections.singletonList("PFdeposited Player|-5"), this.messagesOf(faction));
        assertEquals(Collections.singletonList("remove:-5"), this.support.economy.calls);

        this.support.economy.calls.clear();
        this.support.economy.balance = 100;
        this.messagesOf(faction).clear();
        player.messages.clear();
        this.run("d", player, "all");
        assertEquals(Collections.singletonList("remove:100"), this.support.economy.calls);
        verify(faction).addBalance(100);
        assertEquals(Collections.singletonList("PFdeposited Player|100"), this.messagesOf(faction));

        this.run("deposit", player, "-25");
        verify(faction).addBalance(25);
    }

    @Test
    void withdrawValidatesRoleAndBalanceAndDebitsFaction() {
        this.support.messages.factionsWithdrawUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsWithdrawNotEnoughMoney = "not-enough <amount>";
        this.support.messages.factionsWithdrawWithdrawn = "withdrawn <player>|<amount>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("withdraw", loner);
        assertEquals(Collections.singletonList("PFusage"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("withdraw", member, "5");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        when(faction.getBalance()).thenReturn(100);
        captain.messages.clear();
        this.run("withdraw", captain, "abc");
        assertEquals(Collections.singletonList("PFbad-number"), captain.messages);

        captain.messages.clear();
        this.run("withdraw", captain, "150");
        assertEquals(Collections.singletonList("PFnot-enough 100"), captain.messages);

        this.support.economy.calls.clear();
        this.messagesOf(faction).clear();
        captain.messages.clear();
        this.run("w", captain, "all");
        assertEquals(Collections.singletonList("add:100"), this.support.economy.calls);
        verify(faction).removeBalance(100);
        assertEquals(Collections.singletonList("PFwithdrawn Captain|100"), this.messagesOf(faction));

        this.run("withdraw", captain, "-25");
        verify(faction).removeBalance(25);
    }

    @Test
    void livesCommandChecksConsoleSelfAndOthers() {
        this.support.messages.commandsForPlayersOnly = "players-only";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsLivesSelf = "self <amount>";
        this.support.messages.factionsLivesOthers = "others <faction>|<amount>";

        CommandsTestSupport.Actor console = this.support.console();
        this.run("lives", console);
        assertEquals(Collections.singletonList("PFplayers-only"), console.messages);

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("lives", player);
        assertEquals(Collections.singletonList("PFnot-in"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(player.player, faction);
        when(faction.getLives()).thenReturn(3);
        player.messages.clear();
        this.run("lives", player);
        assertEquals(Collections.singletonList("PFself 3"), player.messages);

        player.messages.clear();
        this.run("lives", player, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), player.messages);

        this.run("lives", player, "Team");
        assertEquals("PFothers Team|3", player.messages.get(1));
    }

    @Test
    void livesDepositMovesProfileLivesIntoFaction() {
        this.support.messages.factionsLivesDepositUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsLivesDepositNotEnoughLives = "not-enough <amount>";
        this.support.messages.factionsLivesDeposited = "deposited <player>|<amount>";

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("livesdeposit", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        this.run("livesdeposit", player, "2");
        assertEquals(2, player.messages.size());
        assertEquals("PFnot-in", player.messages.get(1));

        PlayerFaction faction = this.playerFaction("Team");
        this.support.api.assignPlayer(player.player, faction);
        player.messages.clear();
        this.run("livesdeposit", player, "abc");
        assertEquals(Collections.singletonList("PFbad-number"), player.messages);

        this.support.profiles.lives.put(player.uuid, 3);
        player.messages.clear();
        this.run("livesdeposit", player, "5");
        assertEquals(Collections.singletonList("PFnot-enough 3"), player.messages);

        when(faction.getLives()).thenReturn(4);
        this.messagesOf(faction).clear();
        this.run("depositlives", player, "2");
        assertEquals(1, this.support.profiles.lives.get(player.uuid));
        verify(faction).setLives(6);
        assertEquals(Collections.singletonList("PFdeposited Player|2"), this.messagesOf(faction));
    }

    @Test
    void livesWithdrawMovesFactionLivesIntoProfile() {
        this.support.messages.factionsLivesWithdrawUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsLivesWithdrawNotEnoughLives = "not-enough";
        this.support.messages.factionsLivesWithdrawn = "withdrawn <player>|<amount>";

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("liveswithdraw", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("liveswithdraw", member, "2");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        captain.messages.clear();
        this.run("liveswithdraw", captain, "abc");
        assertEquals(Collections.singletonList("PFbad-number"), captain.messages);

        when(faction.getLives()).thenReturn(2);
        captain.messages.clear();
        this.run("liveswithdraw", captain, "5");
        assertEquals(Collections.singletonList("PFnot-enough"), captain.messages);

        this.support.profiles.lives.put(captain.uuid, 1);
        this.messagesOf(faction).clear();
        this.run("withdrawlives", captain, "2");
        verify(faction).setLives(0);
        assertEquals(3, this.support.profiles.lives.get(captain.uuid).intValue());
        assertEquals(Collections.singletonList("PFwithdrawn Captain|2"), this.messagesOf(faction));
    }

    @Test
    void livesReviveValidatesMemberDeathbanLivesAndRevives() {
        this.support.messages.factionsLivesReviveUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.commandsPlayerNotFound = "not-found <player>";
        this.support.messages.factionsNotInFactionOthers = "not-in-others <player>";
        this.support.messages.factionsLivesReviveNotDeathbanned = "not-banned <target>";
        this.support.messages.factionsLivesReviveNotEnoughLives = "no-lives";
        this.support.messages.factionsLivesRevived = "revived <player>|<target>";

        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("livesrevive", player);
        assertEquals(Collections.singletonList("PFusage"), player.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor target = this.support.player("Target");
        this.support.offline(target);
        member.messages.clear();
        this.run("livesrevive", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        captain.messages.clear();
        this.run("livesrevive", captain, "Ghost");
        assertEquals(Collections.singletonList("PFnot-found Ghost"), captain.messages);

        captain.messages.clear();
        this.run("livesrevive", captain, "Target");
        assertEquals(Collections.singletonList("PFnot-in-others Target"), captain.messages);

        this.member(faction, target, Role.MEMBER);
        captain.messages.clear();
        this.run("livesrevive", captain, "Target");
        assertEquals(Collections.singletonList("PFnot-banned Target"), captain.messages);

        this.support.deathban.banned.add(target.uuid);
        when(faction.getLives()).thenReturn(0);
        captain.messages.clear();
        this.run("revive", captain, "Target");
        assertEquals(Collections.singletonList("PFno-lives"), captain.messages);

        when(faction.getLives()).thenReturn(2);
        this.messagesOf(faction).clear();
        this.run("revive", captain, "Target");
        verify(faction).setLives(1);
        assertEquals(Collections.singletonList(target.uuid), this.support.deathban.revived);
        assertEquals(Collections.singletonList("PFrevived Captain|Target"), this.messagesOf(faction));
        assertTrue(captain.messages.contains("PFno-lives"));
    }
}
