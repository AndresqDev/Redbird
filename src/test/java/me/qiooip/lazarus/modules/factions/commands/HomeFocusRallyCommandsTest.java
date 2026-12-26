package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionRallyEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent.RallyEventType;
import me.qiooip.lazarus.factions.event.FactionSetHomeEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.WarzoneFaction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HomeFocusRallyCommandsTest extends CommandsTestBase {

    @Test
    void setHomeRequiresOwnClaimAndFiresEventAfterMessage() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsSetHomeNotInOwnClaim = "not-own";
        this.support.messages.factionsSetHomeHomeSet = "home <x>|<z>|<player>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("sethome", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor officer = playerWithFaction("Officer", faction, Role.CO_LEADER);
        member.messages.clear();
        this.run("sethome", member);
        assertEquals(Collections.singletonList("PFperm CoLeader"), member.messages);

        officer.at(12.5D, 70D, -3.5D);
        this.support.claims.factionAt = this.playerFaction("Other");
        officer.messages.clear();
        this.run("sethome", officer);
        assertEquals(Collections.singletonList("PFnot-own"), officer.messages);

        this.support.claims.factionAt = faction;
        this.support.bukkit.events().clear();
        this.messagesOf(faction).clear();
        this.run("sethome", officer);
        verify(faction).setHome(officer.location);
        assertEquals(Collections.singletonList("PFhome 12|-4|Officer"), this.messagesOf(faction));
        FactionSetHomeEvent event = (FactionSetHomeEvent) this.support.bukkit.events()
            .stream().filter(e -> e instanceof FactionSetHomeEvent).findFirst().orElse(null);
        assertTrue(event != null);
        assertEquals(faction, event.getFaction());
        assertEquals(officer.sender(), event.getSender());
        assertEquals(officer.location, event.getLocation());
    }

    @Test
    void homeCoversGuardsInstantSafezoneEnemyTerritoryAndWarmup() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsHomeNotSet = "no-home";
        this.support.messages.factionsHomeCannotTeleportWithPvpTimer = "pvp";
        this.support.messages.factionsHomeCannotTeleportInCombat = "combat";
        this.support.messages.factionsHomeTeleported = "teleported";
        this.support.messages.factionsHomeCannotTeleportInEnemyTerritory = "enemy";
        this.support.messages.factionsHomeCannotTeleportAlreadyTeleporting = "already";
        this.support.messages.factionsHomeTaskStarted = "started <seconds>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("home", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor player = playerWithFaction("Player", faction, Role.MEMBER);
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("PFno-home"), player.messages);

        Location home = new Location(player.world, 100D, 65D, 100D);
        when(faction.getHome()).thenReturn(home);
        this.support.settings.pvpProtectionCanEnterOwnClaim = false;
        this.support.timers.pvpProtectionActive = true;
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("PFpvp"), player.messages);

        this.support.timers.pvpProtectionActive = false;
        this.support.timers.combatTagActive = true;
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("PFcombat"), player.messages);

        this.support.timers.combatTagActive = false;
        SystemFaction safezone = mock(SystemFaction.class);
        when(safezone.isSafezone()).thenReturn(true);
        this.support.claims.factionAt = safezone;
        this.support.formatting.teleportedPlayers.clear();
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList(player.player), this.support.formatting.teleportedPlayers);
        assertEquals(home, this.support.formatting.teleportedLocations.get(0));
        assertEquals(Collections.singletonList("PFteleported"), player.messages);

        PlayerFaction enemy = this.playerFaction("Enemy");
        when(enemy.isSafezone()).thenReturn(false);
        this.support.claims.factionAt = enemy;
        this.support.settings.denyHomeTeleportFromEnemyTerritory = true;
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("PFenemy"), player.messages);

        this.support.settings.denyHomeTeleportFromEnemyTerritory = false;
        this.support.timers.homeTimerActive = true;
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("PFalready"), player.messages);

        this.support.timers.homeTimerActive = false;
        this.support.settings.homeWarmupEnemyTerritory = 45;
        this.support.timers.calls.clear();
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("home:45"), this.support.timers.calls);
        assertEquals(Collections.singletonList("PFstarted 45"), player.messages);

        this.support.claims.factionAt = faction;
        this.support.timers.calls.clear();
        player.messages.clear();
        this.run("home", player);
        assertEquals(Collections.singletonList("home:10"), this.support.timers.calls);
        assertEquals(Collections.singletonList("PFstarted 10"), player.messages);
    }

    @Test
    void stuckCoversWorldClaimChecksAndTimer() {
        this.support.messages.factionsStuckOnlyInOverworld = "overworld";
        this.support.messages.factionsStuckOnlyFromEnemyClaims = "enemy-claims";
        this.support.messages.factionsStuckInOwnClaim = "own";
        this.support.messages.factionsStuckAlreadyTeleporting = "already";
        this.support.messages.factionsStuckTaskStarted = "started <time>";

        CommandsTestSupport.Actor player = this.support.player("Player");
        when(player.world.getEnvironment()).thenReturn(Environment.NETHER);
        this.run("stuck", player);
        assertEquals(Collections.singletonList("PFoverworld"), player.messages);

        when(player.world.getEnvironment()).thenReturn(Environment.NORMAL);
        this.support.claims.factionAt = mock(me.qiooip.lazarus.factions.Faction.class);
        player.messages.clear();
        this.run("stuck", player);
        assertEquals(Collections.singletonList("PFenemy-claims"), player.messages);

        PlayerFaction own = this.playerFaction("Own");
        this.support.claims.factionAt = own;
        this.support.api.assignPlayer(player.player, own);
        player.messages.clear();
        this.run("stuck", player);
        assertEquals(Collections.singletonList("PFown"), player.messages);

        WarzoneFaction warzone = mock(WarzoneFaction.class);
        this.support.claims.factionAt = warzone;
        this.support.api.assignPlayer(player.player, null);
        this.support.timers.stuckTimerActive = true;
        player.messages.clear();
        this.run("stuck", player);
        assertEquals(Collections.singletonList("PFalready"), player.messages);

        this.support.timers.stuckTimerActive = false;
        player.at(3D, 64D, 4D);
        player.location.setYaw(90F);
        player.location.setPitch(15F);
        Location safe = new Location(player.world, 5D, 65D, 6D);
        this.support.claims.safeLocation = safe;
        this.support.timers.calls.clear();
        player.messages.clear();
        this.run("stuck", player);
        assertEquals(Collections.singletonList("PFstarted time(60)"), player.messages);
        assertEquals(Collections.singletonList(player.player), this.support.api.stuckLocationsSetFor);
        assertEquals(Collections.singletonList("stuck"), this.support.timers.calls);
        assertEquals(90F, safe.getYaw());
        assertEquals(15F, safe.getPitch());
    }

    @Test
    void focusCoversRoleTargetAndSuccessMessages() {
        this.support.messages.factionsFocusUsage = "usage";
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsFactionDoesntExist = "missing <argument>";
        this.support.messages.factionsFocusCannotFocus = "cannot";
        this.support.messages.factionsFocusAlreadyFocusing = "already <faction>";
        this.support.messages.factionsFocusFocused = Arrays.asList("focus <faction>", "focus2 <faction>");

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("focus", loner);
        assertEquals(Collections.singletonList("PFusage"), loner.messages);
        this.run("focus", loner, "Target");
        assertEquals(Arrays.asList("PFusage", "PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        PlayerFaction target = this.playerFaction("Target");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("focus", member, "Target");
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        captain.messages.clear();
        this.run("focus", captain, "Missing");
        assertEquals(Collections.singletonList("PFmissing Missing"), captain.messages);

        captain.messages.clear();
        this.run("focus", captain, "Team");
        assertEquals(Collections.singletonList("PFcannot"), captain.messages);

        when(faction.isAlly(target)).thenReturn(true);
        captain.messages.clear();
        this.run("focus", captain, "Target");
        assertEquals(Collections.singletonList("PFcannot"), captain.messages);

        when(faction.isAlly(target)).thenReturn(false);
        when(faction.isFocusing(target)).thenReturn(true);
        captain.messages.clear();
        this.run("focus", captain, "Target");
        assertEquals(Collections.singletonList("PFalready Target"), captain.messages);

        when(faction.isFocusing(target)).thenReturn(false);
        this.messagesOf(faction).clear();
        this.run("focus", captain, "Target");
        verify(faction).focusFaction(target);
        assertEquals(Arrays.asList("focus Target", "focus2 Target"), this.messagesOf(faction));
    }

    @Test
    void unfocusCoversGuardsMissingTargetAndSuccess() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsUnfocusNotFocusing = "not-focusing";
        this.support.messages.factionsUnfocusFactionDoesntExist = "no-faction";
        this.support.messages.factionsUnfocusUnfocused = "unfocused <faction>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("unfocus", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        member.messages.clear();
        this.run("unfocus", member);
        assertEquals(Collections.singletonList("PFperm Captain"), member.messages);

        when(faction.getFocusedFaction()).thenReturn(null);
        captain.messages.clear();
        this.run("unfocus", captain);
        assertEquals(Collections.singletonList("PFnot-focusing"), captain.messages);

        when(faction.getFocusedFaction()).thenReturn(java.util.UUID.randomUUID());
        when(faction.getFocusedAsFaction()).thenReturn(null);
        captain.messages.clear();
        this.run("unfocus", captain);
        assertEquals(Collections.singletonList("PFno-faction"), captain.messages);
        verify(faction).setFocusedFaction(null);

        PlayerFaction target = this.playerFaction("Target");
        when(faction.getFocusedAsFaction()).thenReturn(target);
        captain.messages.clear();
        this.run("unfocus", captain);
        verify(faction).unfocusFaction(target);
        assertEquals(Collections.singletonList("PFunfocused Target"), captain.messages);
    }

    @Test
    void rallySetsLocationMessageAndFiresAddEvent() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsRallySet = "rally <player>|<location>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("rally", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor player = playerWithFaction("Player", faction, Role.MEMBER);
        player.at(10D, 64D, 20D);
        this.messagesOf(faction).clear();
        this.support.bukkit.events().clear();
        this.run("rally", player);
        verify(faction).setRallyLocation(player.location);
        assertEquals(Collections.singletonList("PFrally Player|10,20 (world)"), this.messagesOf(faction));
        FactionRallyEvent event = (FactionRallyEvent) this.support.bukkit.events().stream()
            .filter(e -> e instanceof FactionRallyEvent).findFirst().orElse(null);
        assertTrue(event != null);
        assertEquals(RallyEventType.ADD, event.getType());
        assertEquals(player.uuid, event.getUuid());
        assertEquals(player.location, event.getLocation());
        assertEquals(faction, event.getFaction());

        this.support.settings.factionRallyIncludeYCoordinate = true;
        this.messagesOf(faction).clear();
        this.run("rally", player);
        assertEquals(Collections.singletonList("PFrally Player|10,64,20 (world)"), this.messagesOf(faction));
    }

    @Test
    void removeRallyClearsLocationAndFiresRemoveEvent() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsRemoveRallyNotSet = "not-set";
        this.support.messages.factionsRemoveRallyRemoved = "removed <player>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("removerally", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor player = playerWithFaction("Player", faction, Role.MEMBER);
        when(faction.getRallyLocation()).thenReturn(null);
        player.messages.clear();
        this.run("removerally", player);
        assertEquals(Collections.singletonList("PFnot-set"), player.messages);

        when(faction.getRallyLocation()).thenReturn(new Location(player.world, 1D, 64D, 1D));
        this.support.bukkit.events().clear();
        this.messagesOf(faction).clear();
        this.run("removerally", player);
        verify(faction).setRallyLocation(null);
        assertEquals(Collections.singletonList("PFremoved Player"), this.messagesOf(faction));
        FactionRallyEvent event = (FactionRallyEvent) this.support.bukkit.events().stream()
            .filter(e -> e instanceof FactionRallyEvent).findFirst().orElse(null);
        assertTrue(event != null);
        assertEquals(RallyEventType.REMOVE, event.getType());
        assertEquals(null, event.getLocation());
        assertEquals(faction, event.getFaction());
    }
}
