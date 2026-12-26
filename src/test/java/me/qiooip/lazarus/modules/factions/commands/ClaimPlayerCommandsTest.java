package me.qiooip.lazarus.modules.factions.commands;

import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport.FakeClaim;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClaimPlayerCommandsTest extends CommandsTestBase {

    private void members(PlayerFaction faction, CommandsTestSupport.Actor actor, Role role) {
        HashMap<UUID, me.qiooip.lazarus.factions.FactionPlayer> map = new HashMap<>();
        map.put(actor.uuid, this.member(faction, actor, role));
        when(faction.getMembers()).thenReturn(map);
    }

    @Test
    void claimWandValidatesLimitsWorldInventoryWarzoneAndTogglesSelection() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsClaimMaxClaimsExceeded = "max-claims";
        this.support.messages.factionsClaimCanClaimOnlyInOverworld = "overworld";
        this.support.messages.factionsClaimInventoryFull = "full";
        this.support.messages.factionsClaimSpawnTooClose = "close <amount>";
        this.support.messages.factionsClaimClaimingWandReceived = "wand";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("claim", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        member.messages.clear();
        this.run("claim", member);
        assertEquals(Collections.singletonList("PFperm CoLeader"), member.messages);

        @SuppressWarnings("rawtypes")
        List claims = new ArrayList<>();
        when(faction.getClaims()).thenReturn(claims);
        this.members(faction, leader, Role.LEADER);
        claims.add(new FakeClaim(faction, leader.world, 0, 1, 0, 1));
        claims.add(new FakeClaim(faction, leader.world, 2, 3, 2, 3));
        this.support.settings.factionMaxClaims = 2;
        leader.messages.clear();
        this.run("claim", leader);
        assertEquals(Collections.singletonList("PFmax-claims"), leader.messages);

        this.support.settings.factionMaxClaims = 10;
        this.support.settings.factionClaimsPerPlayer = 1;
        leader.messages.clear();
        this.run("claim", leader);
        assertEquals(Collections.singletonList("PFmax-claims"), leader.messages);

        this.support.settings.factionClaimsPerPlayer = 5;
        claims.clear();
        when(leader.world.getEnvironment()).thenReturn(Environment.NETHER);
        leader.messages.clear();
        this.run("claim", leader);
        assertEquals(Collections.singletonList("PFoverworld"), leader.messages);

        when(leader.world.getEnvironment()).thenReturn(Environment.NORMAL);
        leader.firstEmpty = -1;
        leader.messages.clear();
        this.run("claim", leader);
        assertEquals(Collections.singletonList("PFfull"), leader.messages);

        leader.firstEmpty = 0;
        leader.at(50D, 64D, -50D);
        this.support.settings.warzoneRadii.put(Environment.NORMAL, 100);
        leader.messages.clear();
        this.run("claim", leader);
        assertEquals(Collections.singletonList("PFclose 100"), leader.messages);

        leader.at(101D, 64D, 0D);
        leader.messages.clear();
        this.run("claim", leader);
        assertEquals(Collections.singletonList("PFwand"), leader.messages);
        assertEquals(Collections.singletonList(FactionsSelectionType.CLAIM), this.support.selections.toggled);
        assertEquals(Collections.singletonList(leader.player), this.support.selections.toggledPlayers);
    }

    @Test
    void claimChunkValidatesLimitsChunkConnectionPriceAddAndRemovesBalance() {
        this.support.messages.factionsClaimMaxClaimsExceeded = "max-claims";
        this.support.messages.factionsClaimCanClaimOnlyInOverworld = "overworld";
        this.support.messages.factionsClaimClaimNotConnected = "not-connected";
        this.support.messages.factionsClaimNotEnoughMoney = "no-money";
        this.support.messages.factionsClaimClaimClaimed = "claimed <location1>|<location2>|<player>";
        this.support.messages.factionsNoPermission = "perm <role>";

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        this.members(faction, leader, Role.LEADER);
        @SuppressWarnings("rawtypes")
        List claims = new ArrayList<>();
        when(faction.getClaims()).thenReturn(claims);
        member.messages.clear();
        this.run("claimchunk", member);
        assertEquals(Collections.singletonList("PFperm CoLeader"), member.messages);

        claims.add(new FakeClaim(faction, leader.world, 0, 1, 0, 1));
        claims.add(new FakeClaim(faction, leader.world, 2, 3, 2, 3));
        when(faction.getClaims()).thenReturn(claims);
        this.support.settings.factionMaxClaims = 2;
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertEquals(Collections.singletonList("PFmax-claims"), leader.messages);

        this.support.settings.factionMaxClaims = 10;
        this.support.settings.factionClaimsPerPlayer = 1;
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertEquals(Collections.singletonList("PFmax-claims"), leader.messages);

        claims.clear();
        this.support.settings.factionClaimsPerPlayer = 5;
        when(leader.world.getEnvironment()).thenReturn(Environment.NETHER);
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertEquals(Collections.singletonList("PFoverworld"), leader.messages);

        when(leader.world.getEnvironment()).thenReturn(Environment.NORMAL);
        Chunk chunk = mock(Chunk.class);
        when(chunk.getX()).thenReturn(2);
        when(chunk.getZ()).thenReturn(-1);
        when(chunk.getWorld()).thenReturn(leader.world);
        when(leader.world.getChunkAt(any(Location.class))).thenReturn(chunk);
        when(leader.world.getChunkAt(anyInt(), anyInt())).thenReturn(chunk);
        leader.at(32D, 64D, -16D);

        this.support.claims.isSelectionConnected = false;
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertEquals(Collections.singletonList("PFnot-connected"), leader.messages);

        this.support.claims.isSelectionConnected = true;
        this.support.claims.canClaimSelection = false;
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertTrue(leader.messages.isEmpty());
        assertEquals(Collections.singletonList(true), this.support.claims.canClaimChunkFlags);

        this.support.claims.canClaimSelection = true;
        this.support.claims.claimPrice = 100;
        when(faction.getBalance()).thenReturn(50);
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertEquals(Collections.singletonList("PFno-money"), leader.messages);

        when(faction.getBalance()).thenReturn(200);
        this.support.claims.addClaimResult = false;
        leader.messages.clear();
        this.run("claimchunk", leader);
        assertTrue(leader.messages.isEmpty());
        verify(faction, never()).removeBalance(anyInt());

        this.support.claims.addClaimResult = true;
        this.messagesOf(faction).clear();
        this.run("claimchunk", leader);
        assertEquals(1, this.support.claims.added.size());
        FakeClaim built = (FakeClaim) this.support.claims.created.get(this.support.claims.created.size() - 1);
        assertEquals(32, built.getMinX());
        assertEquals(47, built.getMaxX());
        assertEquals(-16, built.getMinZ());
        assertEquals(-1, built.getMaxZ());
        verify(faction).removeBalance(100);
        assertEquals(Collections.singletonList("PFclaimed 32,-16|47,-1|Leader"), this.messagesOf(faction));
    }

    @Test
    void unclaimValidatesOwnershipFreezeAndClearsHome() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsUnclaimNoClaims = "no-claims";
        this.support.messages.factionsUnclaimNotOwner = "not-owner";
        this.support.messages.factionsCannotUnclaimWhileRegenerating = "frozen";
        this.support.messages.factionsUnclaimed = "unclaimed <player>|<location>";
        this.support.messages.factionsUnclaimHomeTeleportCancelled = "home-cancelled";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("unclaim", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor captain = playerWithFaction("Captain", faction, Role.CAPTAIN);
        captain.messages.clear();
        this.run("unclaim", captain);
        assertEquals(Collections.singletonList("PFperm Leader"), captain.messages);

        @SuppressWarnings("rawtypes")
        List claims = new ArrayList<>();
        when(faction.getClaims()).thenReturn(claims);
        leader.messages.clear();
        this.run("unclaim", leader);
        assertEquals(Collections.singletonList("PFno-claims"), leader.messages);

        claims.add(new FakeClaim(faction, leader.world, 0, 10, 0, 10));
        leader.messages.clear();
        this.run("unclaim", leader);
        assertEquals(Collections.singletonList("PFnot-owner"), leader.messages);

        FakeClaim claim = new FakeClaim(faction, leader.world, 0, 10, 0, 10);
        claim.centerOverride = new Location(leader.world, 5D, 128D, 5D);
        this.support.claims.claimAt = claim;
        when(faction.isFrozen()).thenReturn(true);
        leader.messages.clear();
        this.run("unclaim", leader);
        assertEquals(Collections.singletonList("PFfrozen"), leader.messages);

        when(faction.isFrozen()).thenReturn(false);
        this.support.claims.removeClaimResult = false;
        leader.messages.clear();
        this.run("unclaim", leader);
        assertTrue(leader.messages.isEmpty());

        this.support.claims.removeClaimResult = true;
        Location home = new Location(leader.world, 1D, 64D, 1D);
        when(faction.getHome()).thenReturn(home);
        claim.containsResult = true;
        this.support.api.homeTeleportChecks.clear();
        this.messagesOf(faction).clear();
        leader.messages.clear();
        this.run("unclaim", leader);
        verify(faction).setHome(null);
        assertTrue(claim.containsCalled);
        assertEquals(1, this.support.api.homeTeleportChecks.size());
        assertEquals("home-cancelled", this.support.api.homeTeleportChecks.get(0).message);
        assertEquals(Collections.singletonList("PFunclaimed Leader|5,5"), this.messagesOf(faction));

        claim.containsResult = false;
        this.messagesOf(faction).clear();
        this.run("unclaim", leader);
        assertEquals(Collections.singletonList("PFunclaimed Leader|5,5"), this.messagesOf(faction));
    }

    @Test
    void unclaimAllValidatesRoleClaimsFreezeAndCancelsTeleports() {
        this.support.messages.factionsNotInFactionSelf = "not-in";
        this.support.messages.factionsNoPermission = "perm <role>";
        this.support.messages.factionsUnclaimAllNoClaims = "no-claims";
        this.support.messages.factionsCannotUnclaimAllWhileRegenerating = "frozen";
        this.support.messages.factionsUnclaimAllHomeTeleportCancelled = "home-cancelled";
        this.support.messages.factionsUnclaimedAll = "unclaimed-all <player>";

        CommandsTestSupport.Actor loner = this.support.player("Loner");
        this.run("unclaimall", loner);
        assertEquals(Collections.singletonList("PFnot-in"), loner.messages);

        PlayerFaction faction = this.playerFaction("Team");
        CommandsTestSupport.Actor leader = playerWithFaction("Leader", faction, Role.LEADER);
        CommandsTestSupport.Actor member = playerWithFaction("Member", faction, Role.MEMBER);
        member.messages.clear();
        this.run("unclaimall", member);
        assertEquals(Collections.singletonList("PFperm Leader"), member.messages);

        @SuppressWarnings("rawtypes")
        List claims = new ArrayList<>();
        when(faction.getClaims()).thenReturn(claims);
        leader.messages.clear();
        this.run("unclaimall", leader);
        assertEquals(Collections.singletonList("PFno-claims"), leader.messages);

        claims.add(new FakeClaim(faction, leader.world, 0, 10, 0, 10));
        when(faction.isFrozen()).thenReturn(true);
        leader.messages.clear();
        this.run("unclaimall", leader);
        assertEquals(Collections.singletonList("PFfrozen"), leader.messages);

        when(faction.isFrozen()).thenReturn(false);
        this.support.claims.removeAllClaimsResult = false;
        leader.messages.clear();
        this.run("unclaimall", leader);
        assertTrue(leader.messages.isEmpty());

        this.support.claims.removeAllClaimsResult = true;
        this.support.api.homeTeleportChecks.clear();
        this.messagesOf(faction).clear();
        leader.messages.clear();
        this.run("unclaimall", leader);
        assertEquals(1, this.support.claims.removedAll.size());
        assertEquals(FactionsClaimChangeReason.UNCLAIM_ALL, this.support.claims.removedAll.get(0).reason);
        verify(faction).setHome(null);
        assertEquals(1, this.support.api.homeTeleportChecks.size());
        assertEquals("home-cancelled", this.support.api.homeTeleportChecks.get(0).message);
        assertEquals(Collections.singletonList("PJunclaimed-all Leader".replace("PJ", "PF")),
            this.messagesOf(faction));
    }

    @Test
    void mapDelegatesToClaimManagerMap() {
        CommandsTestSupport.Actor player = this.support.player("Player");
        this.run("map", player);
        assertEquals(Collections.singletonList(player.player), this.support.claims.mapShownFor);
    }
}
