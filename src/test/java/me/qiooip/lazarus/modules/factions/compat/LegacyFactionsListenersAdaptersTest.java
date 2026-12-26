package me.qiooip.lazarus.modules.factions.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.abilities.AbilityItem;
import me.qiooip.lazarus.abilities.event.AbilityActivatedEvent;
import me.qiooip.lazarus.abilities.event.ProjectileAbilityActivatedEvent;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsAbilityBridge;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsDeathbanListener;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersModule;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersNms;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersServer;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListenersTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.FactionsAbilityHandler;
import me.qiooip.lazarus.modules.factions.listeners.FactionsBlockListener;
import me.qiooip.lazarus.modules.factions.listeners.FactionsEntityListener;
import me.qiooip.lazarus.modules.factions.listeners.FactionsPlayerListener;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims.ClaimView;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.support.ListenersTestSupport.TestActor;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.FactionFreezeTimer;
import me.qiooip.lazarus.timer.cooldown.DtrRegenTimer;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import me.qiooip.lazarus.timer.scoreboard.EnderPearlTimer;
import me.qiooip.lazarus.timer.scoreboard.HomeTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.timer.scoreboard.StuckTimer;
import me.qiooip.lazarus.utils.PlayerUtils;
import me.qiooip.lazarus.utils.item.ItemUtils;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyFactionsListenersAdaptersTest {

    @Test
    void messagesReadLiveLanguageFields() throws Exception {
        List<String> names = Arrays.asList(
            "ABILITIES_DENY_USAGE_DISTANCE", "ABILITIES_DENY_USAGE_WORLD", "ABILITIES_PREFIX",
            "ENDERPEARL_DENY_REFUNDED", "FACTIONS_ABILITIES_USAGE_DENIED", "FACTIONS_CLAIM_ENTERING",
            "FACTIONS_CLAIM_LEAVING", "FACTIONS_DENY_DAMAGE_ALLIES", "FACTIONS_ENDERPEARL_USAGE_DENIED",
            "FACTIONS_HOME_CANCELLED_DAMAGED", "FACTIONS_HOME_CANCELLED_MOVED",
            "FACTIONS_PROTECTION_DENY_BUILD", "FACTIONS_PROTECTION_DENY_INTERACT",
            "FACTIONS_SAFEZONE_DENY_DAMAGE_ATTACKER", "FACTIONS_SAFEZONE_DENY_DAMAGE_OTHERS",
            "FACTIONS_STUCK_CANCELLED_DAMAGED", "FACTIONS_STUCK_CANCELLED_MOVED", "FACTION_PREFIX", "PREFIX");
        Map<String, String> old = new LinkedHashMap<>();
        try {
            for(String name : names) old.put(name, (String) getStatic(Language.class, name));
            for(int index = 0; index < names.size(); index++) {
                setStatic(Language.class, names.get(index), "message-" + index);
            }
            LegacyFactionsListenersMessages messages = new LegacyFactionsListenersMessages();
            assertEquals("message-0", messages.abilitiesDenyUsageDistance());
            assertEquals("message-1", messages.abilitiesDenyUsageWorld());
            assertEquals("message-2", messages.abilitiesPrefix());
            assertEquals("message-3", messages.enderpearlDenyRefunded());
            assertEquals("message-4", messages.factionsAbilitiesUsageDenied());
            assertEquals("message-5", messages.factionsClaimEntering());
            assertEquals("message-6", messages.factionsClaimLeaving());
            assertEquals("message-7", messages.factionsDenyDamageAllies());
            assertEquals("message-8", messages.factionsEnderpearlUsageDenied());
            assertEquals("message-9", messages.factionsHomeCancelledDamaged());
            assertEquals("message-10", messages.factionsHomeCancelledMoved());
            assertEquals("message-11", messages.factionsProtectionDenyBuild());
            assertEquals("message-12", messages.factionsProtectionDenyInteract());
            assertEquals("message-13", messages.factionsSafezoneDenyDamageAttacker());
            assertEquals("message-14", messages.factionsSafezoneDenyDamageOthers());
            assertEquals("message-15", messages.factionsStuckCancelledDamaged());
            assertEquals("message-16", messages.factionsStuckCancelledMoved());
            assertEquals("message-17", messages.factionPrefix());
            assertEquals("message-18", messages.prefix());

            setStatic(Language.class, "ABILITIES_PREFIX", "changed");
            setStatic(Language.class, "FACTION_PREFIX", "changed-prefix");
            assertEquals("changed", messages.abilitiesPrefix());
            assertEquals("changed-prefix", messages.factionPrefix());
        } finally {
            for(Map.Entry<String, String> entry : old.entrySet()) {
                setStatic(Language.class, entry.getKey(), entry.getValue());
            }
        }
    }

    @Test
    void settingsReadLiveConfigFieldsAndMaps() throws Exception {
        List<String> scalars = Arrays.asList(
            "KITMAP_MODE_ENABLED", "FACTION_WARZONE_BREAK_AFTER_OVERWORLD",
            "FACTION_WARZONE_BREAK_AFTER_NETHER", "FACTION_CLAIM_LIQUID_FLOW_FROM_WILDERNESS_TO_CLAIMS",
            "SPAWN_MOBS_IN_WARZONE", "PVP_PROTECTION_CAN_ENTER_OWN_CLAIM",
            "FACTION_PLAYERS_TAKE_OWN_DAMAGE", "FACTION_MAX_ALLIES", "FACTION_ALLY_FRIENDLY_FIRE",
            "ALLY_COLOR", "FACTION_TOP_KILL");
        Map<String, Object> old = new LinkedHashMap<>();
        Map<Environment, Boolean> oldDenyWorld = Config.ABILITIES_DENY_USAGE_WORLD;
        Map<Environment, Boolean> oldDenyDistance = Config.ABILITIES_DENY_USAGE_DISTANCE_ENABLED;
        Map<Environment, Integer> oldDenyBlocks = Config.ABILITIES_DENY_USAGE_DISTANCE_BLOCKS;
        try {
            for(String name : scalars) old.put(name, getStatic(Config.class, name));
            Config.KITMAP_MODE_ENABLED = true;
            Config.FACTION_WARZONE_BREAK_AFTER_OVERWORLD = 120;
            Config.FACTION_WARZONE_BREAK_AFTER_NETHER = 60;
            Config.FACTION_CLAIM_LIQUID_FLOW_FROM_WILDERNESS_TO_CLAIMS = true;
            Config.SPAWN_MOBS_IN_WARZONE = true;
            Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM = true;
            Config.FACTION_PLAYERS_TAKE_OWN_DAMAGE = true;
            Config.FACTION_MAX_ALLIES = 3;
            Config.FACTION_ALLY_FRIENDLY_FIRE = true;
            Config.ALLY_COLOR = "&b";
            Config.FACTION_TOP_KILL = 7;
            Map<Environment, Boolean> denyWorld = new EnumMap<>(Environment.class);
            for(Environment environment : Environment.values()) denyWorld.put(environment, false);
            denyWorld.put(Environment.NORMAL, true);
            Config.ABILITIES_DENY_USAGE_WORLD = denyWorld;
            Map<Environment, Boolean> denyDistance = new EnumMap<>(Environment.class);
            for(Environment environment : Environment.values()) denyDistance.put(environment, false);
            denyDistance.put(Environment.NETHER, true);
            Config.ABILITIES_DENY_USAGE_DISTANCE_ENABLED = denyDistance;
            Map<Environment, Integer> denyBlocks = new EnumMap<>(Environment.class);
            for(Environment environment : Environment.values()) denyBlocks.put(environment, 0);
            denyBlocks.put(Environment.NETHER, 12);
            Config.ABILITIES_DENY_USAGE_DISTANCE_BLOCKS = denyBlocks;

            LegacyFactionsListenersSettings settings = new LegacyFactionsListenersSettings();
            assertTrue(settings.kitmapModeEnabled());
            assertEquals(120, settings.warzoneBreakAfterOverworld());
            assertEquals(60, settings.warzoneBreakAfterNether());
            assertTrue(settings.factionClaimLiquidFlowFromWildernessToClaims());
            assertTrue(settings.spawnMobsInWarzone());
            assertTrue(settings.abilitiesDenyUsageWorld(Environment.NORMAL));
            assertFalse(settings.abilitiesDenyUsageWorld(Environment.NETHER));
            assertTrue(settings.abilitiesDenyUsageDistanceEnabled(Environment.NETHER));
            assertEquals(12, settings.abilitiesDenyUsageDistanceBlocks(Environment.NETHER));
            assertTrue(settings.pvpProtectionCanEnterOwnClaim());
            assertTrue(settings.factionPlayersTakeOwnDamage());
            assertEquals(3, settings.factionMaxAllies());
            assertTrue(settings.factionAllyFriendlyFire());
            assertEquals("&b", settings.allyColor());
            assertEquals(7, settings.factionTopKill());

            Config.KITMAP_MODE_ENABLED = false;
            denyWorld.put(Environment.NORMAL, false);
            denyDistance.put(Environment.NETHER, false);
            denyBlocks.put(Environment.NETHER, 5);
            assertFalse(settings.kitmapModeEnabled());
            assertFalse(settings.abilitiesDenyUsageWorld(Environment.NORMAL));
            assertFalse(settings.abilitiesDenyUsageDistanceEnabled(Environment.NETHER));
            assertEquals(5, settings.abilitiesDenyUsageDistanceBlocks(Environment.NETHER));
        } finally {
            for(Map.Entry<String, Object> entry : old.entrySet()) {
                setStatic(Config.class, entry.getKey(), entry.getValue());
            }
            Config.ABILITIES_DENY_USAGE_WORLD = oldDenyWorld;
            Config.ABILITIES_DENY_USAGE_DISTANCE_ENABLED = oldDenyDistance;
            Config.ABILITIES_DENY_USAGE_DISTANCE_BLOCKS = oldDenyBlocks;
        }
    }

    @Test
    void claimsAdapterDelegatesClaimManagerAndWrapsClaims() throws Exception {
        Object oldClaimManager = getStatic(ClaimManager.class, "instance");
        try {
            ClaimManager manager = mock(ClaimManager.class);
            setStatic(ClaimManager.class, "instance", manager);
            LegacyFactionsListenersClaims claims = new LegacyFactionsListenersClaims();
            Location loc = new Location(mock(World.class), 1D, 2D, 3D);
            SystemFaction faction = new SystemFaction("Spawn");
            when(manager.getFactionAt(loc)).thenReturn(faction);
            assertSame(faction, claims.getFactionAt(loc));

            assertNull(claims.getClaimAt(loc));
            Claim claim = mock(Claim.class);
            when(claim.getOwner()).thenReturn(faction);
            when(claim.contains(loc)).thenReturn(true);
            when(manager.getClaimAt(loc)).thenReturn(claim);
            ClaimView view = claims.getClaimAt(loc);
            assertNotNull(view);
            assertSame(faction, view.getOwner());
            assertTrue(view.contains(loc));
            when(claim.contains(loc)).thenReturn(false);
            assertFalse(view.contains(loc));

            Player player = mock(Player.class);
            Location safe = new Location(loc.getWorld(), 5D, 64D, 5D);
            when(manager.getSafeLocation(player)).thenReturn(safe);
            when(manager.getSafeLocation(claim)).thenReturn(safe);
            assertSame(safe, claims.getSafeLocation(player));
            assertSame(safe, claims.getSafeLocation(view));
            assertThrows(IllegalArgumentException.class,
                () -> claims.getSafeLocation(mock(ClaimView.class)));
        } finally {
            setStatic(ClaimManager.class, "instance", oldClaimManager);
        }
    }

    @Test
    void timersAdapterDelegatesTimerManagerIncludingPause() throws Exception {
        Object oldTimerManager = getStatic(TimerManager.class, "instance");
        try {
            TimerManager timerManager = mock(TimerManager.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            CombatTagTimer combat = mock(CombatTagTimer.class);
            HomeTimer home = mock(HomeTimer.class);
            StuckTimer stuck = mock(StuckTimer.class);
            EnderPearlTimer pearl = mock(EnderPearlTimer.class);
            FactionFreezeTimer freeze = mock(FactionFreezeTimer.class);
            DtrRegenTimer regen = mock(DtrRegenTimer.class);
            when(timerManager.getPvpProtTimer()).thenReturn(pvp);
            when(timerManager.getCombatTagTimer()).thenReturn(combat);
            when(timerManager.getHomeTimer()).thenReturn(home);
            when(timerManager.getStuckTimer()).thenReturn(stuck);
            when(timerManager.getEnderPearlTimer()).thenReturn(pearl);
            when(timerManager.getFactionFreezeTimer()).thenReturn(freeze);
            when(timerManager.getDtrRegenTimer()).thenReturn(regen);
            setStatic(TimerManager.class, "instance", timerManager);

            LegacyFactionsListenersTimers timers = new LegacyFactionsListenersTimers();
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            when(pvp.isActive(player)).thenReturn(true);
            when(combat.isActive(player)).thenReturn(true);
            when(home.isActive(player)).thenReturn(true);
            when(stuck.isActive(player)).thenReturn(true);
            assertTrue(timers.isPvpProtectionActive(player));
            timers.pausePvpProtection(player, true, location);
            verify(pvp).pause(player, true, location);
            assertTrue(timers.isCombatTagActive(player));
            assertTrue(timers.isHomeTimerActive(player));
            timers.cancelHomeTimer(player);
            verify(home).cancel(player);
            assertTrue(timers.isStuckTimerActive(player));
            timers.cancelStuckTimer(player);
            verify(stuck).cancel(player);
            timers.cancelEnderPearlTimer(player);
            verify(pearl).cancel(player);
        } finally {
            setStatic(TimerManager.class, "instance", oldTimerManager);
        }
    }

    @Test
    void nmsAdapterDelegatesNmsAndItemUtils() throws Exception {
        Object oldInstance = getStatic(NmsUtils.class, "instance");
        try {
            NmsUtils nms = mock(NmsUtils.class);
            Set<Material> kitmap = new HashSet<>(Collections.singletonList(Material.ANVIL));
            Set<Material> clickable = new HashSet<>(Collections.singletonList(Material.LEVER));
            Set<Material> purge = new HashSet<>(Collections.singletonList(Material.GRASS));
            when(nms.getKitmapClickables()).thenReturn(kitmap);
            when(nms.getClickableItems()).thenReturn(clickable);
            when(nms.getPurgeClickableItems()).thenReturn(purge);
            setStatic(NmsUtils.class, "instance", nms);
            LegacyFactionsListenersNms adapter = new LegacyFactionsListenersNms();
            assertSame(kitmap, adapter.kitmapClickables());
            assertSame(clickable, adapter.clickableItems());
            assertSame(purge, adapter.purgeClickableItems());
            assertEquals(ItemUtils.isHoeItem(Material.DIAMOND_HOE),
                adapter.isHoeItem(Material.DIAMOND_HOE));
            assertEquals(ItemUtils.isHoeItem(Material.STONE), adapter.isHoeItem(Material.STONE));
            verify(nms).getKitmapClickables();
            verify(nms).getClickableItems();
            verify(nms).getPurgeClickableItems();
        } finally {
            setStatic(NmsUtils.class, "instance", oldInstance);
        }
    }

    @Test
    void serverAdapterDelegatesPurgeAndMetadata() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        FixedMetadataValue oldMetadata = PlayerUtils.TRUE_METADATA_VALUE;
        try {
            Lazarus plugin = mock(Lazarus.class);
            PurgeApi purge = mock(PurgeApi.class);
            when(plugin.getPurgeHandler()).thenReturn(purge);
            when(purge.isActive()).thenReturn(true);
            setStatic(Lazarus.class, "instance", plugin);
            FixedMetadataValue metadata = mock(FixedMetadataValue.class);
            PlayerUtils.TRUE_METADATA_VALUE = metadata;
            LegacyFactionsListenersServer server = new LegacyFactionsListenersServer();
            assertTrue(server.purgeActive());
            Player player = mock(Player.class);
            server.setEnderPearlRefundMetadata(player);
            verify(player).setMetadata("enderpearlRefund", metadata);
        } finally {
            PlayerUtils.TRUE_METADATA_VALUE = oldMetadata;
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void schedulerAdapterDelegatesTasksSync() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            setStatic(Lazarus.class, "instance", plugin);
            org.mockito.ArgumentCaptor<Runnable> captor = org.mockito.ArgumentCaptor.forClass(Runnable.class);
            LegacyFactionsListenersScheduler scheduler = new LegacyFactionsListenersScheduler();
            AtomicBoolean ran = new AtomicBoolean();
            scheduler.sync(() -> ran.set(true));
            verify(bukkit.scheduler()).runTask(eq(plugin), captor.capture());
            assertFalse(ran.get());
            captor.getValue().run();
            assertTrue(ran.get());
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void abilityBridgeDelegatesBothEventsAndRefunds() {
        try(ListenersTestSupport support = new ListenersTestSupport()) {
            FactionsAbilityHandler handler = support.abilityHandler();
            LegacyFactionsAbilityBridge bridge = new LegacyFactionsAbilityBridge(handler);
            TestActor actor = support.player;
            Location location = new Location(actor.world, 1D, 64D, 1D);
            AbilityItem item = mock(AbilityItem.class);

            support.settings.abilitiesDenyUsageWorld.put(Environment.NORMAL, true);
            AbilityActivatedEvent event = new AbilityActivatedEvent(actor.player, location, item, false);
            bridge.onAbilityActivated(event);
            assertTrue(event.isCancelled());
            assertEquals(Collections.singletonList("APdeny-world"), actor.messages);

            AbilityActivatedEvent projectileFlag = new AbilityActivatedEvent(actor.player, location, item, true);
            bridge.onAbilityActivated(projectileFlag);
            assertFalse(projectileFlag.isCancelled());

            support.settings.abilitiesDenyUsageWorld.put(Environment.NORMAL, false);
            SystemFaction system = support.systemFaction("Spawn");
            when(system.isAbilities()).thenReturn(false);
            support.claims.factionAt = system;
            actor.messages.clear();
            ProjectileAbilityActivatedEvent projectile = new ProjectileAbilityActivatedEvent(actor.player,
                location, item);
            bridge.onProjectileAbilityActivated(projectile);
            assertTrue(projectile.isCancelled());
            verify(item).handleAbilityRefund(actor.player, null);
            assertEquals(Collections.singletonList(actor.player), support.timers.enderPearlCancelled);
            assertEquals(Collections.singletonList("PFability-denied Spawn-display"), actor.messages);
        }
    }

    @Test
    void legacyModuleAdapterRegistersInLegacyOrderAndUnregisters() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            CommandsTestSupport.FakeApi api = new CommandsTestSupport.FakeApi();
            AtomicBoolean cancel = new AtomicBoolean(true);
            FactionsDeathbanHandler handler = player -> cancel.get();
            LegacyFactionsListenersModule listeners = new LegacyFactionsListenersModule(plugin, api);

            listeners.register(handler);
            listeners.register(handler);
            assertEquals(5, bukkit.listeners().size());
            assertEquals(LegacyFactionsDeathbanListener.class, bukkit.listeners().get(0).getClass());
            assertEquals(FactionsBlockListener.class, bukkit.listeners().get(1).getClass());
            assertEquals(FactionsEntityListener.class, bukkit.listeners().get(2).getClass());
            assertEquals(FactionsPlayerListener.class, bukkit.listeners().get(3).getClass());
            assertEquals(LegacyFactionsAbilityBridge.class, bukkit.listeners().get(4).getClass());

            Player player = mock(Player.class);
            PlayerDeathbanEvent event = new PlayerDeathbanEvent(player);
            assertTrue(event.isCancelled());
            cancel.set(false);
            PlayerDeathbanEvent allowed = new PlayerDeathbanEvent(player);
            assertFalse(allowed.isCancelled());

            listeners.unregister();
            listeners.unregister();
            listeners.register(handler);
            assertEquals(10, bukkit.listeners().size());
            listeners.unregister();
        }
    }

    @Test
    void moduleAdapterWithoutApiRejectsNonFactionsHandler() {
        Plugin plugin = mock(Plugin.class);
        LegacyFactionsListenersModule listeners = new LegacyFactionsListenersModule(plugin);
        assertThrows(IllegalStateException.class, () -> listeners.register(player -> false));
    }

    private static Object getStatic(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setStatic(Class<?> type, String name, Object value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
