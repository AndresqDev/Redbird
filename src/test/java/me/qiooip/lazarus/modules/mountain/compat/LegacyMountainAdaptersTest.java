package me.qiooip.lazarus.modules.mountain.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyMountainSelection;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import me.qiooip.lazarus.modules.mountain.api.MountainTask;
import me.qiooip.lazarus.modules.mountain.support.TestBukkitServer;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyMountainAdaptersTest {

    @Test
    void formatterFormatsRespawnTimeAndLegacyMountainPlaceholders() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(world.getName()).thenReturn("world");
            Location center = new Location(world, 10.5D, 70.25D, 20.5D);
            Cuboid cuboid = mock(Cuboid.class);
            when(cuboid.getCenter()).thenReturn(center);
            Faction faction = mock(Faction.class);
            when(faction.getName(null)).thenReturn("Glowstone");
            MountainData mountain = mock(MountainData.class);
            when(mountain.getId()).thenReturn(4);
            when(mountain.getType()).thenReturn(MountainType.GLOWSTONE);
            when(mountain.getFaction()).thenReturn(faction);
            when(mountain.getCuboid()).thenReturn(cuboid);
            LegacyMountainFormatter formatter = new LegacyMountainFormatter();

            assertEquals("00:00", formatter.formatRespawnTime(0));
            assertEquals("00:59", formatter.formatRespawnTime(59));
            assertEquals("01:00", formatter.formatRespawnTime(60));
            assertEquals("30:00", formatter.formatRespawnTime(1800));
            assertEquals("4:Glowstone:GLOWSTONE:Over:10:20",
                formatter.formatPlaceholders(mountain, "<id>:<mountain>:<type>:<world>:<x>:<z>"));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
        }
    }

    @Test
    void schedulerUsesLiveBukkitSchedulerAndCancelsTask() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            Runnable runnable = mock(Runnable.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            when(server.scheduler().runTaskTimerAsynchronously(plugin, runnable, 0L, 20L))
                .thenReturn(bukkitTask);
            LegacyMountainScheduler scheduler = new LegacyMountainScheduler(plugin);

            MountainTask task = scheduler.runAsyncTimer(runnable, 0L, 20L);
            task.cancel();

            verify(server.scheduler()).runTaskTimerAsynchronously(plugin, runnable, 0L, 20L);
            verify(bukkitTask).cancel();

            Runnable sync = mock(Runnable.class);
            scheduler.runSync(sync);

            verify(server.scheduler()).runTask(plugin, sync);
        }
    }

    @Test
    void claimsAdapterRemovesClaimAndRespectsFailure() throws Exception {
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        Object oldClaim = claimField.get(null);

        try {
            ClaimManager manager = mock(ClaimManager.class);
            claimField.set(null, manager);
            Location location = mock(Location.class);
            Claim claim = mock(Claim.class);
            LegacyMountainClaims claims = new LegacyMountainClaims();

            when(manager.getClaimAt(location)).thenReturn(null);
            assertTrue(claims.removeClaimAt(location));

            when(manager.getClaimAt(location)).thenReturn(claim);
            when(manager.removeClaim(claim)).thenReturn(false);
            assertFalse(claims.removeClaimAt(location));

            when(manager.removeClaim(claim)).thenReturn(true);
            assertTrue(claims.removeClaimAt(location));
            verify(manager, org.mockito.Mockito.times(2)).removeClaim(claim);
        } finally {
            claimField.set(null, oldClaim);
        }
    }

    @Test
    void selectionAdapterHandlesAllOutcomesAndCreatesMountain() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Field claimsField = ClaimManager.class.getDeclaredField("instance");
        claimsField.setAccessible(true);
        Field factionsField = FactionsManager.class.getDeclaredField("instance");
        factionsField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Object oldClaims = claimsField.get(null);
        Object oldFactions = factionsField.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            SelectionManager selectionManager = mock(SelectionManager.class);
            ClaimManager claimManager = mock(ClaimManager.class);
            FactionsManager factionsManager = mock(FactionsManager.class);
            when(plugin.getSelectionManager()).thenReturn(selectionManager);
            lazarusField.set(null, plugin);
            claimsField.set(null, claimManager);
            factionsField.set(null, factionsManager);
            LegacyMountainSelection selectionAdapter = new LegacyMountainSelection();
            org.bukkit.entity.Player player = mock(org.bukkit.entity.Player.class);
            MountainApi api = mock(MountainApi.class);

            when(selectionManager.getSelection(player)).thenReturn(null);
            MountainSelection.CreateResult started = selectionAdapter.createArea(player, MountainType.GLOWSTONE, api);
            assertEquals(MountainSelection.AreaOutcome.SELECTION_STARTED, started.getOutcome());
            verify(selectionManager).toggleSelectionProcess(player, SelectionType.SYSTEM_CLAIM, null);

            Selection wrongType = mock(Selection.class);
            when(wrongType.getType()).thenReturn(SelectionType.CLAIM);
            when(selectionManager.getSelection(player)).thenReturn(wrongType);
            assertEquals(MountainSelection.AreaOutcome.SELECTION_STARTED,
                selectionAdapter.createArea(player, MountainType.GLOWSTONE, api).getOutcome());

            Selection selection = mock(Selection.class);
            when(selection.getType()).thenReturn(SelectionType.SYSTEM_CLAIM);
            when(selection.areBothPositionsSet()).thenReturn(false);
            when(selectionManager.getSelection(player)).thenReturn(selection);
            assertEquals(MountainSelection.AreaOutcome.POSITIONS_MISSING,
                selectionAdapter.createArea(player, MountainType.GLOWSTONE, api).getOutcome());

            Location posOne = mock(Location.class);
            Location posTwo = mock(Location.class);
            when(selection.getPosOne()).thenReturn(posOne);
            when(selection.getPosTwo()).thenReturn(posTwo);
            when(selection.areBothPositionsSet()).thenReturn(true);
            Claim overlap = mock(Claim.class);
            when(claimManager.getClaimsInSelection(posOne, posTwo)).thenReturn(Collections.singleton(overlap));
            assertEquals(MountainSelection.AreaOutcome.OVERLAPPING,
                selectionAdapter.createArea(player, MountainType.GLOWSTONE, api).getOutcome());

            when(claimManager.getClaimsInSelection(posOne, posTwo)).thenReturn(Collections.emptySet());
            Faction glowstone = mock(Faction.class);
            Faction ore = mock(Faction.class);
            UUID glowstoneId = UUID.randomUUID();
            UUID oreId = UUID.randomUUID();
            when(glowstone.getId()).thenReturn(glowstoneId);
            when(ore.getId()).thenReturn(oreId);
            when(factionsManager.getFactionByName("Glowstone")).thenReturn(glowstone);
            when(factionsManager.getFactionByName("Ore")).thenReturn(ore);
            Claim claim = mock(Claim.class);
            when(selection.toClaim(glowstone)).thenReturn(claim);
            when(claimManager.addClaim(claim)).thenReturn(false);
            assertEquals(MountainSelection.AreaOutcome.CLAIM_FAILED,
                selectionAdapter.createArea(player, MountainType.GLOWSTONE, api).getOutcome());
            verify(api, never()).createMountain(any(), any(), any());

            when(claimManager.addClaim(claim)).thenReturn(true);
            Cuboid cuboid = mock(Cuboid.class);
            when(selection.toCuboid()).thenReturn(cuboid);
            when(api.createMountain(MountainType.GLOWSTONE, glowstoneId, cuboid)).thenReturn(5);
            MountainSelection.CreateResult created = selectionAdapter.createArea(player, MountainType.GLOWSTONE, api);
            assertEquals(MountainSelection.AreaOutcome.CREATED, created.getOutcome());
            assertEquals(5, created.getMountainId());
            verify(selectionManager).removeSelectionProcess(player);

            Claim oreClaim = mock(Claim.class);
            when(selection.toClaim(ore)).thenReturn(oreClaim);
            when(claimManager.addClaim(oreClaim)).thenReturn(true);
            when(api.createMountain(MountainType.ORE, oreId, cuboid)).thenReturn(6);
            MountainSelection.CreateResult oreCreated = selectionAdapter.createArea(player, MountainType.ORE, api);
            assertEquals(MountainSelection.AreaOutcome.CREATED, oreCreated.getOutcome());
            assertEquals(6, oreCreated.getMountainId());
        } finally {
            lazarusField.set(null, oldLazarus);
            claimsField.set(null, oldClaims);
            factionsField.set(null, oldFactions);
        }
    }
}
