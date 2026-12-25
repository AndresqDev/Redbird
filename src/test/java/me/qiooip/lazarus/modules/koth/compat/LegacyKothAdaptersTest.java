package me.qiooip.lazarus.modules.koth.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyKothFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyKothScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyKothSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyKothSigns;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothFactionRef;
import me.qiooip.lazarus.modules.koth.api.KothSelectionArea;
import me.qiooip.lazarus.modules.koth.api.KothTask;
import me.qiooip.lazarus.modules.koth.support.TestBukkitServer;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyKothAdaptersTest {

    @Test
    void schedulerUsesLiveBukkitAsyncTimerAndAsyncRunner() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            Runnable task = mock(Runnable.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            when(server.scheduler().runTaskTimerAsynchronously(plugin, task, 0L, 20L))
                .thenReturn(bukkitTask);
            LegacyKothScheduler scheduler = new LegacyKothScheduler(plugin);

            KothTask kothTask = scheduler.runAsyncTimer(task, 0L, 20L);
            kothTask.cancel();
            scheduler.runAsync(task);

            verify(server.scheduler()).runTaskTimerAsynchronously(plugin, task, 0L, 20L);
            verify(bukkitTask).cancel();
            verify(server.scheduler()).runTaskAsynchronously(plugin, task);
        }
    }

    @Test
    void factionsAdapterCreatesDisbandsRemovesOrphansAndRewardsCapper() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            FactionsManager manager = mock(FactionsManager.class);
            field.set(null, manager);
            LegacyKothFactions adapter = new LegacyKothFactions();
            CommandSender sender = mock(CommandSender.class);
            SystemFaction faction = mock(SystemFaction.class);
            UUID id = UUID.randomUUID();
            when(faction.getId()).thenReturn(id);
            when(faction.getColor()).thenReturn("&b");
            when(manager.createSystemFaction("Alpha", SystemType.KOTH, sender)).thenReturn(faction);

            KothFactionRef ref = adapter.createKothFaction("Alpha", sender);

            assertEquals(id, ref.getId());
            assertEquals("&b", ref.getColor());
            verify(manager).createSystemFaction("Alpha", SystemType.KOTH, sender);

            adapter.disbandFaction(id, sender);
            verify(manager).disbandFaction(id, sender);

            List<KothData> koths = Collections.singletonList(mock(KothData.class));
            adapter.removeFactionsWithoutKoths(koths);
            verify(manager).removeKothFactionsWithoutKoths(koths);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void factionsAdapterNullFactionThrowsAndRewardsOnlyWithPlayerFaction() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            FactionsManager manager = mock(FactionsManager.class);
            field.set(null, manager);
            LegacyKothFactions adapter = new LegacyKothFactions();
            CommandSender sender = mock(CommandSender.class);
            when(manager.createSystemFaction("Alpha", SystemType.KOTH, sender)).thenReturn(null);

            assertThrows(NullPointerException.class, () -> adapter.createKothFaction("Alpha", sender));

            Player capper = mock(Player.class);
            adapter.rewardCapper(capper, 12);
            verify(manager).getPlayerFaction(capper);

            PlayerFaction playerFaction = mock(PlayerFaction.class);
            when(manager.getPlayerFaction(capper)).thenReturn(playerFaction);
            adapter.rewardCapper(capper, 15);

            verify(manager, org.mockito.Mockito.times(2)).getPlayerFaction(capper);
            verify(playerFaction).incrementPoints(15);
            verify(playerFaction).incrementKothsCapped();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void selectionAdapterMapsAreasAndDelegatesAllSelectionOperations() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Object oldClaim = claimField.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            SelectionManager manager = mock(SelectionManager.class);
            ClaimManager claims = mock(ClaimManager.class);
            when(plugin.getSelectionManager()).thenReturn(manager);
            lazarusField.set(null, plugin);
            claimField.set(null, claims);
            LegacyKothSelection adapter = new LegacyKothSelection();
            Player player = mock(Player.class);
            Selection selection = mock(Selection.class);

            when(manager.getSelection(player)).thenReturn(null);
            assertFalse(adapter.hasSelection(player, KothSelectionArea.AREA));
            assertFalse(adapter.hasSelection(player, KothSelectionArea.CAPZONE));

            when(manager.getSelection(player)).thenReturn(selection);
            when(selection.getType()).thenReturn(SelectionType.SYSTEM_CLAIM);
            assertTrue(adapter.hasSelection(player, KothSelectionArea.AREA));
            assertFalse(adapter.hasSelection(player, KothSelectionArea.CAPZONE));
            when(selection.getType()).thenReturn(SelectionType.EVENT_CLAIM);
            assertTrue(adapter.hasSelection(player, KothSelectionArea.CAPZONE));

            adapter.toggleSelection(player, KothSelectionArea.AREA);
            adapter.toggleSelection(player, KothSelectionArea.CAPZONE);
            verify(manager).toggleSelectionProcess(player, SelectionType.SYSTEM_CLAIM, null);
            verify(manager).toggleSelectionProcess(player, SelectionType.EVENT_CLAIM, null);

            when(selection.areBothPositionsSet()).thenReturn(false);
            assertFalse(adapter.hasBothPositions(player));
            when(selection.areBothPositionsSet()).thenReturn(true);
            assertTrue(adapter.hasBothPositions(player));

            when(selection.getPosOne()).thenReturn(mock(org.bukkit.Location.class));
            when(selection.getPosTwo()).thenReturn(mock(org.bukkit.Location.class));
            when(claims.getClaimsInSelection(any(), any())).thenReturn(Collections.emptySet());
            assertFalse(adapter.overlapsClaims(player));
            when(claims.getClaimsInSelection(any(), any())).thenReturn(Collections.singleton(mock(Claim.class)));
            assertTrue(adapter.overlapsClaims(player));

            KothData koth = mock(KothData.class);
            Faction faction = mock(Faction.class);
            when(koth.getFaction()).thenReturn(faction);
            Claim claim = mock(Claim.class);
            when(selection.toClaim(faction)).thenReturn(claim);
            when(claims.addClaim(claim)).thenReturn(false);
            assertFalse(adapter.addClaim(player, koth));
            when(claims.addClaim(claim)).thenReturn(true);
            assertTrue(adapter.addClaim(player, koth));

            Cuboid cuboid = mock(Cuboid.class);
            when(selection.toCuboid()).thenReturn(cuboid);
            assertSame(cuboid, adapter.selectionCuboid(player));

            adapter.removeSelectionProcess(player);
            verify(manager).removeSelectionProcess(player);
        } finally {
            lazarusField.set(null, oldLazarus);
            claimField.set(null, oldClaim);
        }
    }

    @Test
    void signsAdapterBuildsCappedSignWithConfiguredDateLocaleAndSignItem() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            String oldFormat = Config.DATE_FORMAT;
            TimeZone oldZone = Config.TIMEZONE;
            String oldName = Config.KOTH_CAPPED_SIGN_NAME;
            List<String> oldLore = Config.KOTH_CAPPED_SIGN_LORE;

            try {
                Config.DATE_FORMAT = "yyyy-MM-dd";
                Config.TIMEZONE = TimeZone.getTimeZone("UTC");
                Config.KOTH_CAPPED_SIGN_NAME = "&6Cap Sign";
                Config.KOTH_CAPPED_SIGN_LORE = Arrays.asList("<koth>", "by <capper>", "<date>", "tail");
                Player capper = mock(Player.class);
                when(capper.getName()).thenReturn("Player");
                KothData koth = mock(KothData.class);
                when(koth.getName()).thenReturn("Alpha");
                LegacyKothSigns signs = new LegacyKothSigns();

                ItemStack capSign = signs.createCapSign(capper, koth);
                assertEquals(Material.SIGN, capSign.getType());
                assertEquals("\u00a76Cap Sign", capSign.getItemMeta().getDisplayName());
                List<String> lore = capSign.getItemMeta().getLore();
                assertEquals(4, lore.size());
                assertEquals("Alpha", lore.get(0));
                assertEquals("by Player", lore.get(1));
                assertTrue(lore.get(2).matches("\\d{4}-\\d{2}-\\d{2}"));
                assertEquals("tail", lore.get(3));

                ItemStack dropped = signs.createSignItem(Arrays.asList("a", "b", "c", "d"));
                assertEquals(Material.SIGN, dropped.getType());
                assertEquals("\u00a76Cap Sign", dropped.getItemMeta().getDisplayName());
                assertEquals(Arrays.asList("a", "b", "c", "d"), dropped.getItemMeta().getLore());
            } finally {
                Config.DATE_FORMAT = oldFormat;
                Config.TIMEZONE = oldZone;
                Config.KOTH_CAPPED_SIGN_NAME = oldName;
                Config.KOTH_CAPPED_SIGN_LORE = oldLore;
            }
        }
    }
}
