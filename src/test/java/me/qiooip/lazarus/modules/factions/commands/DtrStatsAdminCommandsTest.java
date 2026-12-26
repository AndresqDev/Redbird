package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DtrStatsAdminCommandsTest extends CommandsTestBase {

    private PlayerFaction dtrFaction(String name) {
        PlayerFaction faction = this.playerFaction(name);
        when(faction.getDtr()).thenReturn(1.5D);
        when(faction.getDtrString()).thenReturn("1.5");
        return faction;
    }

    @Test
    void addDtrValidatesAndAddsAmount() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsAddDtrUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsAddDtrChangedSender = "sender <faction>|<value>";
        this.support.messages.factionsAddDtrChangedFaction = "faction <player>|<dtr>";

        this.run("adddtr", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        console.messages.clear();
        this.run("adddtr", console, "Missing", "0.5");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);

        PlayerFaction faction = this.dtrFaction("Team");
        console.messages.clear();
        this.run("adddtr", console, "Team", "abc");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("adddtr", console, "Team", "0.25");
        verify(faction).setDtr(1.75D);
        assertEquals(Collections.singletonList("PFsender Team|1.5"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|1.5"), this.messagesOf(faction));

        console.messages.clear();
        this.run("dtradd", console, "Team", "1.25");
        verify(faction).setDtr(2.75D);
    }

    @Test
    void removeDtrValidatesAndSubtractsAmount() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsRemoveDtrUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsRemoveDtrChangedSender = "sender <faction>|<value>";
        this.support.messages.factionsRemoveDtrChangedFaction = "faction <player>|<dtr>";

        this.run("removedtr", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        console.messages.clear();
        this.run("removedtr", console, "Team", "0.5");
        assertEquals(Collections.singletonList("PFmissing Team"), console.messages);

        PlayerFaction faction = this.dtrFaction("Team");
        console.messages.clear();
        this.run("removedtr", console, "Team", "x");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("dtrremove", console, "Team", "0.75");
        verify(faction).setDtr(0.75D);
        assertEquals(Collections.singletonList("PFsender Team|1.5"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|1.5"), this.messagesOf(faction));
    }

    @Test
    void setDtrValidatesAndSetsExactAmount() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSetDtrUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsSetDtrChangedSender = "sender <faction>|<value>";
        this.support.messages.factionsSetDtrChangedFaction = "faction <player>|<dtr>";

        this.run("setdtr", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.dtrFaction("Team");
        console.messages.clear();
        this.run("setdtr", console, "Team", "bad");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("setdtr", console, "Team", "-2.5");
        verify(faction).setDtr(-2.5D);
        assertEquals(Collections.singletonList("PFsender Team|1.5"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|1.5"), this.messagesOf(faction));

        console.messages.clear();
        this.run("dtrset", console, "Missing", "1");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void setFreezeValidatesDurationCancelsAndActivatesOrAddsRegen() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSetFreezeUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidDuration = "bad-duration";
        this.support.messages.factionsSetFreezeChangedSender = "sender <faction>|<time>";
        this.support.messages.factionsSetFreezeChangedFaction = "faction <player>|<time>";

        this.run("setfreeze", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.dtrFaction("Team");
        console.messages.clear();
        this.run("setfreeze", console, "Team", "nonsense");
        assertEquals(Collections.singletonList("Pbad-duration"), console.messages);
        assertEquals(Collections.emptyList(), this.support.timers.calls);

        console.messages.clear();
        this.run("setfreeze", console, "Team", "0s");
        assertEquals(Arrays.asList("cancelFreeze", "addDtr"), this.support.timers.calls);
        assertEquals(Collections.singletonList(faction), this.support.timers.freezeCancelled);
        assertEquals(Collections.singletonList(faction), this.support.timers.dtrAdded);
        assertEquals(Collections.singletonList(1.5D), this.support.timers.dtrValues);
        assertEquals(Collections.singletonList("PFsender Team|duration(0)"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|duration(0)"), this.messagesOf(faction));

        this.support.timers.calls.clear();
        this.support.timers.freezeCancelled.clear();
        this.support.timers.dtrAdded.clear();
        this.support.timers.dtrValues.clear();
        this.messagesOf(faction).clear();
        console.messages.clear();
        this.run("setregen", console, "Team", "60s");
        assertEquals(Arrays.asList("cancelFreeze", "activateFreeze:60"), this.support.timers.calls);
        assertEquals(Collections.singletonList(faction), this.support.timers.freezeActivated);
        assertEquals(Collections.singletonList(60), this.support.timers.freezeDurations);
        assertEquals(Collections.singletonList("PFsender Team|duration(60000)"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|duration(60000)"), this.messagesOf(faction));

        console.messages.clear();
        this.run("setfreeze", console, "Missing", "60s");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void thawCancelsFreezeAndAddsDtrRegen() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsThawUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsThawChangedSender = "sender <faction>";
        this.support.messages.factionsThawChangedFaction = "faction <player>";

        this.run("thaw", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        console.messages.clear();
        this.run("thaw", console, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);

        PlayerFaction faction = this.dtrFaction("Team");
        console.messages.clear();
        this.run("thaw", console, "Team");
        assertEquals(Arrays.asList("cancelFreeze", "addDtr"), this.support.timers.calls);
        assertEquals(Collections.singletonList(1.5D), this.support.timers.dtrValues);
        assertEquals(Collections.singletonList("PFsender Team"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console"), this.messagesOf(faction));
    }

    @Test
    void setBalanceUsesAbsoluteValueAndFormatsAmount() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSetBalanceUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsSetBalanceChangedSender = "sender <faction>|<amount>";
        this.support.messages.factionsSetBalanceChangedFaction = "faction <player>|<amount>";

        this.run("setbalance", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        console.messages.clear();
        this.run("setbalance", console, "Team", "abc");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("setbalance", console, "Team", "-75");
        verify(faction).changeBalance(75);
        assertEquals(Collections.singletonList("PFsender Team|75"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|75"), this.messagesOf(faction));

        console.messages.clear();
        this.run("setbalance", console, "Missing", "1");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void setKillsUsesAbsoluteValue() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSetKillsUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsSetKillsChangedSender = "sender <faction>|<amount>";
        this.support.messages.factionsSetKillsChangedFaction = "faction <player>|<amount>";

        this.run("setkills", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        console.messages.clear();
        this.run("setkills", console, "Team", "not-number");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("setkills", console, "Team", "-9");
        verify(faction).changeKills(9);
        assertEquals(Collections.singletonList("PFsender Team|9"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|9"), this.messagesOf(faction));

        console.messages.clear();
        this.run("setkills", console, "Missing", "1");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void setLivesUsesAbsoluteValue() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSetLivesUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsSetLivesChangedSender = "sender <faction>|<amount>";
        this.support.messages.factionsSetLivesChangedFaction = "faction <player>|<amount>";

        this.run("setlives", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        console.messages.clear();
        this.run("setlives", console, "Team", "oops");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("setlives", console, "Team", "-4");
        verify(faction).setLives(4);
        assertEquals(Collections.singletonList("PFsender Team|4"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|4"), this.messagesOf(faction));

        console.messages.clear();
        this.run("setlives", console, "Missing", "1");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }

    @Test
    void setPointsDoesNotUseAbsoluteValue() {
        CommandsTestSupport.Actor console = this.support.console();
        this.support.messages.factionsSetPointsUsage = "usage";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.commandsInvalidNumber = "bad-number";
        this.support.messages.factionsSetPointsChangedSender = "sender <faction>|<amount>";
        this.support.messages.factionsSetPointsChangedFaction = "faction <player>|<amount>";

        this.run("setpoints", console);
        assertEquals(Collections.singletonList("PFusage"), console.messages);

        PlayerFaction faction = this.playerFaction("Team");
        console.messages.clear();
        this.run("setpoints", console, "Team", "x");
        assertEquals(Collections.singletonList("PFbad-number"), console.messages);

        console.messages.clear();
        this.run("setpoints", console, "Team", "-12");
        verify(faction).changePoints(-12);
        assertEquals(Collections.singletonList("PFsender Team|-12"), console.messages);
        assertEquals(Collections.singletonList("PFfaction Console|-12"), this.messagesOf(faction));

        console.messages.clear();
        this.run("setpoints", console, "Missing", "1");
        assertEquals(Collections.singletonList("PFmissing Missing"), console.messages);
    }
}
