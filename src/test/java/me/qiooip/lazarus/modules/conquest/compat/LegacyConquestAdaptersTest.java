package me.qiooip.lazarus.modules.conquest.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestSelection;
import me.qiooip.lazarus.compat.lazarus.LegacyConquestSigns;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactionRef;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelectionArea;
import me.qiooip.lazarus.modules.conquest.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.conquest.support.TestBukkitServer;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.selection.SelectionType;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyConquestAdaptersTest {

    @Test
    void eventsBindUnbindAndHandleFactionCreateAndDisband() throws Exception {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Field lazarusField = Lazarus.class.getDeclaredField("instance");
            lazarusField.setAccessible(true);
            Field factionsField = FactionsManager.class.getDeclaredField("instance");
            factionsField.setAccessible(true);
            Object oldLazarus = lazarusField.get(null);
            Object oldFactions = factionsField.get(null);

            try {
                Lazarus plugin = mock(Lazarus.class);
                ConquestApi api = mock(ConquestApi.class);
                FactionsManager factions = mock(FactionsManager.class);
                when(plugin.getConquestManager()).thenReturn(api);
                lazarusField.set(null, plugin);
                factionsField.set(null, factions);
                FakeListenerRegistrar registrar = new FakeListenerRegistrar();
                LegacyConquestEvents events = new LegacyConquestEvents(registrar);

                events.bind();
                assertEquals(Collections.singletonList(events), registrar.registered);
                events.unbind();
                assertEquals(Collections.singletonList(events), registrar.unregistered);

                PlayerFaction faction = mock(PlayerFaction.class);
                UUID id = UUID.randomUUID();
                when(faction.getId()).thenReturn(id);
                when(faction.getName()).thenReturn("Faction");
                when(factions.getPlayerFactionByName("Faction")).thenReturn(faction);
                org.bukkit.entity.Player leader = mock(org.bukkit.entity.Player.class);
                me.qiooip.lazarus.factions.FactionPlayer factionPlayer = mock(
                    me.qiooip.lazarus.factions.FactionPlayer.class);
                when(faction.getLeader()).thenReturn(factionPlayer);
                when(factionPlayer.getPlayer()).thenReturn(leader);
                doAnswer(invocation -> {
                    ((Runnable) invocation.getArgument(1)).run();
                    return null;
                }).when(server.scheduler()).runTaskAsynchronously(any(Plugin.class), any(Runnable.class));
                FactionCreateEvent createEvent = new FactionCreateEvent("Faction", mock(CommandSender.class),
                    FactionCreateEvent.FactionType.PLAYER_FACTION);

                events.onFactionCreate(createEvent);
                verify(api).togglePlayerCapzone(leader, true);

                Player online = mock(Player.class);
                when(faction.getOnlinePlayers()).thenReturn(Collections.singletonList(online));
                RunningConquest running = mock(RunningConquest.class);
                Map<PlayerFaction, Integer> points = new HashMap<>();
                points.put(faction, 5);
                when(running.getFactionPoints()).thenReturn(points);
                when(api.getRunningConquest()).thenReturn(running);
                FactionDisbandEvent disbandEvent = new FactionDisbandEvent(faction, mock(CommandSender.class));

                events.onFactionDisband(disbandEvent);

                assertFalse(points.containsKey(faction));
                verify(api).togglePlayerCapzone(online, false);

                SystemFaction systemFaction = mock(SystemFaction.class);
                FactionDisbandEvent systemEvent = new FactionDisbandEvent(systemFaction, mock(CommandSender.class));
                events.onFactionDisband(systemEvent);
                verify(api, org.mockito.Mockito.times(1)).getRunningConquest();
            } finally {
                lazarusField.set(null, oldLazarus);
                factionsField.set(null, oldFactions);
            }
        }
    }

    @Test
    void factionsAdapterHandlesDeathbanSearchPointsPenaltyAndReward() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            FactionsManager manager = mock(FactionsManager.class);
            field.set(null, manager);
            LegacyConquestFactions adapter = new LegacyConquestFactions();
            ConquestData data = mock(ConquestData.class);
            Faction faction = mock(Faction.class);
            when(data.getFaction()).thenReturn(faction);

            adapter.setConquestDeathban(data, true);
            adapter.setConquestDeathban(data, false);
            verify(faction).setDeathban(true);
            verify(faction).setDeathban(false);

            PlayerFaction playerFaction = mock(PlayerFaction.class);
            UUID id = UUID.randomUUID();
            when(playerFaction.getId()).thenReturn(id);
            when(playerFaction.getName()).thenReturn("Faction");
            when(manager.searchForFaction("arg")).thenReturn(playerFaction);
            ConquestFactionRef ref = adapter.searchPlayerFaction("arg");
            assertEquals(id, ref.getId());
            assertEquals("Faction", ref.getName());
            when(manager.searchForFaction("missing")).thenReturn(null);
            assertNull(adapter.searchPlayerFaction("missing"));

            RunningConquest running = mock(RunningConquest.class);
            when(manager.getPlayerFactionByUuid(id)).thenReturn(playerFaction);
            adapter.setFactionPoints(running, id, 42);
            verify(running).setPoints(playerFaction, 42);

            Player player = mock(Player.class);
            Map<PlayerFaction, Integer> points = new HashMap<>();
            points.put(playerFaction, 10);
            when(running.getFactionPoints()).thenReturn(points);
            when(manager.getPlayerFaction(player)).thenReturn(playerFaction);
            adapter.penalizeDeath(player, running, 20);
            verify(running).removePoints(playerFaction, 20);

            Player other = mock(Player.class);
            PlayerFaction otherFaction = mock(PlayerFaction.class);
            when(manager.getPlayerFaction(other)).thenReturn(otherFaction);
            adapter.penalizeDeath(other, running, 20);
            verify(running, never()).removePoints(otherFaction, 20);

            when(manager.getPlayerFaction(player)).thenReturn(null);
            adapter.penalizeDeath(player, running, 20);

            when(manager.getPlayerFaction(player)).thenReturn(playerFaction);
            assertEquals("Faction", adapter.rewardCapper(player, 80));
            verify(playerFaction).incrementPoints(80);
            when(manager.getPlayerFaction(player)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> adapter.rewardCapper(player, 80));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void selectionAdapterMapsAreasAndDelegatesAllOperations() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        claimField.setAccessible(true);
        Field factionsField = FactionsManager.class.getDeclaredField("instance");
        factionsField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Object oldClaim = claimField.get(null);
        Object oldFactions = factionsField.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            SelectionManager manager = mock(SelectionManager.class);
            ClaimManager claims = mock(ClaimManager.class);
            FactionsManager factions = mock(FactionsManager.class);
            when(plugin.getSelectionManager()).thenReturn(manager);
            lazarusField.set(null, plugin);
            claimField.set(null, claims);
            factionsField.set(null, factions);
            LegacyConquestSelection adapter = new LegacyConquestSelection();
            Player player = mock(Player.class);
            Selection selection = mock(Selection.class);

            when(manager.getSelection(player)).thenReturn(null);
            assertFalse(adapter.hasSelection(player, ConquestSelectionArea.AREA));
            when(manager.getSelection(player)).thenReturn(selection);
            when(selection.getType()).thenReturn(SelectionType.SYSTEM_CLAIM);
            assertTrue(adapter.hasSelection(player, ConquestSelectionArea.AREA));
            when(selection.getType()).thenReturn(SelectionType.EVENT_CLAIM);
            assertTrue(adapter.hasSelection(player, ConquestSelectionArea.CAPZONE));

            adapter.toggleSelection(player, ConquestSelectionArea.AREA);
            adapter.toggleSelection(player, ConquestSelectionArea.CAPZONE);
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

            Faction conquest = mock(Faction.class);
            when(factions.getFactionByName("Conquest")).thenReturn(conquest);
            Claim claim = mock(Claim.class);
            when(selection.toClaim(conquest)).thenReturn(claim);
            when(claims.addClaim(claim)).thenReturn(false);
            assertFalse(adapter.addConquestClaim(player));
            when(claims.addClaim(claim)).thenReturn(true);
            assertTrue(adapter.addConquestClaim(player));

            Cuboid cuboid = mock(Cuboid.class);
            when(selection.toCuboid()).thenReturn(cuboid);
            assertSame(cuboid, adapter.selectionCuboid(player));

            adapter.removeSelectionProcess(player);
            verify(manager).removeSelectionProcess(player);
        } finally {
            lazarusField.set(null, oldLazarus);
            claimField.set(null, oldClaim);
            factionsField.set(null, oldFactions);
        }
    }

    @Test
    void signsAdapterBuildsConquestCapSignAndSignItem() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            String oldFormat = Config.DATE_FORMAT;
            TimeZone oldZone = Config.TIMEZONE;
            String oldName = Config.CONQUEST_CAPPED_SIGN_NAME;
            List<String> oldLore = Config.CONQUEST_CAPPED_SIGN_LORE;

            try {
                Config.DATE_FORMAT = "yyyy-MM-dd";
                Config.TIMEZONE = TimeZone.getTimeZone("UTC");
                Config.CONQUEST_CAPPED_SIGN_NAME = "&6Conquest Sign";
                Config.CONQUEST_CAPPED_SIGN_LORE = Arrays.asList("\u00a75Conquest", "\u00a7dcapped by",
                    "\u00a75<faction>", "<date>");
                Player capper = mock(Player.class);
                LegacyConquestSigns signs = new LegacyConquestSigns();

                ItemStack capSign = signs.createCapSign(capper, "Faction");
                assertEquals(Material.SIGN, capSign.getType());
                assertEquals("\u00a76Conquest Sign", capSign.getItemMeta().getDisplayName());
                List<String> lore = capSign.getItemMeta().getLore();
                assertEquals(4, lore.size());
                assertEquals("\u00a75Conquest", lore.get(0));
                assertEquals("\u00a7dcapped by", lore.get(1));
                assertEquals("\u00a75Faction", lore.get(2));
                assertTrue(lore.get(3).matches("\\d{4}-\\d{2}-\\d{2}"));

                ItemStack dropped = signs.createSignItem(Arrays.asList("a", "b", "c", "d"));
                assertEquals("\u00a76Conquest Sign", dropped.getItemMeta().getDisplayName());
                assertEquals(Arrays.asList("a", "b", "c", "d"), dropped.getItemMeta().getLore());
            } finally {
                Config.DATE_FORMAT = oldFormat;
                Config.TIMEZONE = oldZone;
                Config.CONQUEST_CAPPED_SIGN_NAME = oldName;
                Config.CONQUEST_CAPPED_SIGN_LORE = oldLore;
            }
        }
    }
}
