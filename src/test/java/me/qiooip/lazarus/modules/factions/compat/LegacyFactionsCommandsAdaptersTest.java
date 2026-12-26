package me.qiooip.lazarus.modules.factions.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsAsync;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsFormatting;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsIntegrations;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsSelections;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsCommandsWiring;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.claim.FactionMap;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.type.FactionLeaderboardType;
import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.factions.api.FactionsApi;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandHandler;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaim;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsLeaderboards;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelection;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsSelectionType;
import me.qiooip.lazarus.modules.factions.commands.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.testsupport.TestServerProxy;
import me.qiooip.lazarus.modules.factions.support.TestPlayer;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.selection.Selection;
import me.qiooip.lazarus.selection.SelectionManager;
import me.qiooip.lazarus.selection.SelectionType;
import me.qiooip.lazarus.modules.display.TabModule;
import me.qiooip.lazarus.modules.display.support.FakeDisplayClaims;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayGames;
import me.qiooip.lazarus.modules.display.support.FakeDisplayNms;
import me.qiooip.lazarus.modules.display.support.FakeDisplayProfiles;
import me.qiooip.lazarus.modules.display.support.FakeDisplayScheduler;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.FakeDisplayStaff;
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import me.qiooip.lazarus.modules.display.support.RecordingDisplayListeners;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.DtrRegenTimer;
import me.qiooip.lazarus.timer.cooldown.FactionFreezeTimer;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import me.qiooip.lazarus.timer.scoreboard.HomeTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.timer.scoreboard.StuckTimer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.StringUtils;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Location;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyFactionsCommandsAdaptersTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldMaxAllies = Config.FACTION_MAX_ALLIES;
        int oldMaxClaims = Config.FACTION_MAX_CLAIMS;
        int oldClaimsPerPlayer = Config.FACTION_CLAIMS_PER_PLAYER;
        int oldPlayerLimit = Config.FACTION_PLAYER_LIMIT;
        boolean oldJoinFrozen = Config.FACTION_JOIN_WHILE_FROZEN;
        boolean oldLeaveFrozen = Config.FACTION_LEAVE_WHILE_FROZEN;
        boolean oldDisbandFrozen = Config.FACTION_DISBAND_WHILE_FROZEN;
        boolean oldUnclaimFrozen = Config.FACTION_UNCLAIM_WHILE_FROZEN;
        boolean oldLeaveOwnClaim = Config.FACTION_LEAVE_WHILE_IN_OWN_CLAIM;
        boolean oldRallyY = Config.FACTION_RALLY_INCLUDE_Y_COORDINATE;
        boolean oldDenyHome = Config.DENY_HOME_TELEPORT_FROM_ENEMY_TERRITORY;
        boolean oldPvpOwn = Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM;
        int oldHomeEnemy = Config.HOME_WARMUP_ENEMY_TERRITORY;
        Map<Environment, Integer> oldHomeWarmups = Config.HOME_WARMUPS;
        Map<Environment, Integer> oldWarzone = Config.WARZONE_RADIUS;
        int oldStuckWarmup = Config.FACTION_STUCK_WARMUP;
        boolean oldTab = Config.TAB_ENABLED;
        List<String> oldDisallowed = Config.FACTION_NAME_DISALLOWED_NAMES;
        int oldNameMin = Config.FACTION_NAME_MINIMUM_LENGTH;
        int oldNameMax = Config.FACTION_NAME_MAXIMUM_LENGTH;
        Set<String> oldDisabled = Config.DISABLED_FACTION_SUBCOMMANDS;
        try {
            Config.FACTION_MAX_ALLIES = 2;
            Config.FACTION_MAX_CLAIMS = 5;
            Config.FACTION_CLAIMS_PER_PLAYER = 3;
            Config.FACTION_PLAYER_LIMIT = 20;
            Config.FACTION_JOIN_WHILE_FROZEN = true;
            Config.FACTION_LEAVE_WHILE_FROZEN = true;
            Config.FACTION_DISBAND_WHILE_FROZEN = true;
            Config.FACTION_UNCLAIM_WHILE_FROZEN = true;
            Config.FACTION_LEAVE_WHILE_IN_OWN_CLAIM = true;
            Config.FACTION_RALLY_INCLUDE_Y_COORDINATE = true;
            Config.DENY_HOME_TELEPORT_FROM_ENEMY_TERRITORY = true;
            Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM = true;
            Config.HOME_WARMUP_ENEMY_TERRITORY = 45;
            Map<Environment, Integer> homeWarmups = new EnumMap<>(Environment.class);
            homeWarmups.put(Environment.NORMAL, 10);
            homeWarmups.put(Environment.NETHER, 20);
            Config.HOME_WARMUPS = homeWarmups;
            Map<Environment, Integer> warzone = new EnumMap<>(Environment.class);
            warzone.put(Environment.NORMAL, 100);
            warzone.put(Environment.NETHER, 50);
            Config.WARZONE_RADIUS = warzone;
            Config.FACTION_STUCK_WARMUP = 30;
            Config.TAB_ENABLED = true;
            Config.FACTION_NAME_DISALLOWED_NAMES = new ArrayList<>(Arrays.asList("bad", "admin"));
            Config.FACTION_NAME_MINIMUM_LENGTH = 3;
            Config.FACTION_NAME_MAXIMUM_LENGTH = 12;
            Config.DISABLED_FACTION_SUBCOMMANDS = new HashSet<>(Collections.singletonList("save"));

            LegacyFactionsCommandsSettings settings = new LegacyFactionsCommandsSettings();
            assertEquals(2, settings.factionMaxAllies());
            assertEquals(5, settings.factionMaxClaims());
            assertEquals(3, settings.factionClaimsPerPlayer());
            assertEquals(20, settings.factionPlayerLimit());
            assertTrue(settings.factionJoinWhileFrozen());
            assertTrue(settings.factionLeaveWhileFrozen());
            assertTrue(settings.factionDisbandWhileFrozen());
            assertTrue(settings.factionUnclaimWhileFrozen());
            assertTrue(settings.factionLeaveWhileInOwnClaim());
            assertTrue(settings.factionRallyIncludeYCoordinate());
            assertTrue(settings.denyHomeTeleportFromEnemyTerritory());
            assertTrue(settings.pvpProtectionCanEnterOwnClaim());
            assertEquals(45, settings.homeWarmupEnemyTerritory());
            assertEquals(10, settings.homeWarmup(Environment.NORMAL));
            assertEquals(20, settings.homeWarmup(Environment.NETHER));
            assertEquals(100, settings.warzoneRadius(Environment.NORMAL));
            assertEquals(50, settings.warzoneRadius(Environment.NETHER));
            assertEquals(30, settings.factionStuckWarmup());
            assertTrue(settings.tabEnabled());
            assertEquals(Arrays.asList("bad", "admin"), settings.factionNameDisallowedNames());
            assertEquals(3, settings.factionNameMinimumLength());
            assertEquals(12, settings.factionNameMaximumLength());
            assertEquals(Collections.singletonList("save").size(), settings.disabledFactionSubcommands().size());
            assertTrue(settings.disabledFactionSubcommands().contains("save"));

            Config.FACTION_MAX_ALLIES = 4;
            Config.TAB_ENABLED = false;
            homeWarmups.put(Environment.NORMAL, 99);
            assertEquals(4, settings.factionMaxAllies());
            assertFalse(settings.tabEnabled());
            assertEquals(99, settings.homeWarmup(Environment.NORMAL));
        } finally {
            Config.FACTION_MAX_ALLIES = oldMaxAllies;
            Config.FACTION_MAX_CLAIMS = oldMaxClaims;
            Config.FACTION_CLAIMS_PER_PLAYER = oldClaimsPerPlayer;
            Config.FACTION_PLAYER_LIMIT = oldPlayerLimit;
            Config.FACTION_JOIN_WHILE_FROZEN = oldJoinFrozen;
            Config.FACTION_LEAVE_WHILE_FROZEN = oldLeaveFrozen;
            Config.FACTION_DISBAND_WHILE_FROZEN = oldDisbandFrozen;
            Config.FACTION_UNCLAIM_WHILE_FROZEN = oldUnclaimFrozen;
            Config.FACTION_LEAVE_WHILE_IN_OWN_CLAIM = oldLeaveOwnClaim;
            Config.FACTION_RALLY_INCLUDE_Y_COORDINATE = oldRallyY;
            Config.DENY_HOME_TELEPORT_FROM_ENEMY_TERRITORY = oldDenyHome;
            Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM = oldPvpOwn;
            Config.HOME_WARMUP_ENEMY_TERRITORY = oldHomeEnemy;
            Config.HOME_WARMUPS = oldHomeWarmups;
            Config.WARZONE_RADIUS = oldWarzone;
            Config.FACTION_STUCK_WARMUP = oldStuckWarmup;
            Config.TAB_ENABLED = oldTab;
            Config.FACTION_NAME_DISALLOWED_NAMES = oldDisallowed;
            Config.FACTION_NAME_MINIMUM_LENGTH = oldNameMin;
            Config.FACTION_NAME_MAXIMUM_LENGTH = oldNameMax;
            Config.DISABLED_FACTION_SUBCOMMANDS = oldDisabled;
        }
    }

    @Test
    void formattingDelegatesLegacyUtilitiesAndTeleport() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            LegacyFactionsCommandsFormatting formatting = new LegacyFactionsCommandsFormatting();
            assertEquals(Color.translate("&cHi"), formatting.translate("&cHi"));
            assertEquals(StringUtils.isAlphaNumeric("Abc123"), formatting.isAlphaNumeric("Abc123"));
            assertEquals(StringUtils.isAlphaNumeric("bad!"), formatting.isAlphaNumeric("bad!"));
            assertTrue(formatting.isDouble("1.5"));
            assertFalse(formatting.isDouble("x"));
            assertTrue(formatting.isInteger("-5"));
            assertFalse(formatting.isInteger("x"));
            assertEquals(StringUtils.parseSeconds("2m"), formatting.parseSeconds("2m"));
            assertEquals("0", String.valueOf(formatting.parseSeconds("0s")));
            assertEquals(-1, formatting.parseSeconds("nope"));
            assertEquals(StringUtils.formatDurationWords(1234L), formatting.formatDurationWords(1234L));
            assertEquals(StringUtils.formatTime(125L, StringUtils.FormatType.SECONDS_TO_MINUTES),
                formatting.formatTimeSecondsToMinutes(125L));
            assertEquals(StringUtils.joinArray(new String[] { "a", "b", "c" }, " ", 2),
                formatting.joinArray(new String[] { "a", "b", "c" }, " ", 2));

            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            when(world.getEnvironment()).thenReturn(Environment.NORMAL);
            when(world.isChunkLoaded(anyInt(), anyInt())).thenReturn(true);
            Location location = new Location(world, 10.5D, 64D, -2.5D);
            assertEquals(StringUtils.getLocationNameWithoutY(location),
                formatting.locationNameWithoutY(location));
            assertEquals(StringUtils.getLocationNameWithWorld(location),
                formatting.locationNameWithWorld(location));
            assertEquals(StringUtils.getLocationNameWithWorldWithoutY(location),
                formatting.locationNameWithWorldWithoutY(location));
            Player player = mock(Player.class);
            formatting.teleportWithChunkLoad(player, location);
            verify(player).teleport(location);
        }
    }

    @Test
    void serverDelegatesBukkitAndMessages() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            LegacyFactionsCommandsServer server = new LegacyFactionsCommandsServer();
            TestPlayer offline = new TestPlayer("Offline");
            bukkit.registerOffline(offline);
            assertSame(offline.asPlayer(), server.offlinePlayer("Offline"));

            TestPlayer online = new TestPlayer("Online");
            bukkit.registerOnline(online);
            List<Player> onlineList = new ArrayList<>();
            onlineList.add(online.asPlayer());
            Field serverField = Bukkit.class.getDeclaredField("server");
            serverField.setAccessible(true);
            serverField.set(null, TestServerProxy.wrap(bukkit.server(), () -> onlineList));
            assertEquals(Collections.singletonList(online.asPlayer()), server.onlinePlayers());

            ConsoleCommandSender console = bukkit.server().getConsoleSender();
            server.broadcast("hello");
            verify(console).sendMessage("hello");
            verify(online.asPlayer()).sendMessage("hello");

            when(online.asPlayer().hasPermission("perm.node")).thenReturn(true);
            server.broadcastWithPermission("staff", "perm.node");
            verify(online.asPlayer()).sendMessage("staff");

            Player other = mock(Player.class);
            when(other.hasPermission("perm.node")).thenReturn(false);
            onlineList.add(other);
            server.broadcastWithPermission("staff2", "perm.node");
            verify(other, never()).sendMessage("staff2");

            Player.Spigot spigot = mock(Player.Spigot.class);
            when(online.asPlayer().spigot()).thenReturn(spigot);
            BaseComponent[] component = new BaseComponent[0];
            server.sendComponent(online.asPlayer(), component);
            verify(spigot).sendMessage(component);
        }
    }

    @Test
    void asyncDelegatesTasksAsyncWithLazarusAndScheduler() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            setStatic(Lazarus.class, "instance", plugin);
            BukkitTask task = mock(BukkitTask.class);
            when(bukkit.scheduler().runTaskAsynchronously(eq(plugin), any(Runnable.class))).thenReturn(task);
            AtomicInteger calls = new AtomicInteger();
            LegacyFactionsCommandsAsync async = new LegacyFactionsCommandsAsync();
            async.async(calls::incrementAndGet);
            org.mockito.ArgumentCaptor<Runnable> captor = org.mockito.ArgumentCaptor.forClass(Runnable.class);
            verify(bukkit.scheduler()).runTaskAsynchronously(eq(plugin), captor.capture());
            assertEquals(0, calls.get());
            captor.getValue().run();
            assertEquals(1, calls.get());
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void claimsAdapterDelegatesLegacyClaimManagerAndWrapsClaims() throws Exception {
        Object oldClaimManager = getStatic(ClaimManager.class, "instance");
        try {
            ClaimManager manager = mock(ClaimManager.class);
            FactionMap map = mock(FactionMap.class);
            when(manager.getFactionMap()).thenReturn(map);
            setStatic(ClaimManager.class, "instance", manager);

            LegacyFactionsCommandsClaims claims = new LegacyFactionsCommandsClaims();
            World claimWorld = mock(World.class);
            when(claimWorld.getName()).thenReturn("world");
            Location loc = new Location(claimWorld, 1D, 64D, 2D);
            SystemFaction faction = new SystemFaction("Spawn");
            when(manager.getFactionAt(loc)).thenReturn(faction);
            assertSame(faction, claims.getFactionAt(loc));

            assertNull(claims.getClaimAt(loc));
            Claim claim = mock(Claim.class);
            Location center = new Location(loc.getWorld(), 5D, 128D, 5D);
            Location min = new Location(loc.getWorld(), 0D, 0D, 0D);
            Location max = new Location(loc.getWorld(), 10D, 0D, 10D);
            when(claim.getOwner()).thenReturn(faction);
            when(claim.getWorldName()).thenReturn("world");
            when(claim.getMinX()).thenReturn(0);
            when(claim.getMaxX()).thenReturn(10);
            when(claim.getMinZ()).thenReturn(1);
            when(claim.getMaxZ()).thenReturn(11);
            when(claim.contains(loc)).thenReturn(true);
            when(claim.getCenter()).thenReturn(center);
            when(claim.getMinimumPoint()).thenReturn(min);
            when(claim.getMaximumPoint()).thenReturn(max);
            when(manager.getClaimAt(loc)).thenReturn(claim);
            FactionsClaim wrapped = claims.getClaimAt(loc);
            assertNotNull(wrapped);
            assertSame(faction, wrapped.getOwner());
            assertEquals("world", wrapped.getWorldName());
            assertEquals(0, wrapped.getMinX());
            assertEquals(10, wrapped.getMaxX());
            assertEquals(1, wrapped.getMinZ());
            assertEquals(11, wrapped.getMaxZ());
            assertEquals(10, wrapped.sizeX());
            assertEquals(10, wrapped.sizeZ());
            assertTrue(wrapped.contains(loc));
            assertSame(center, wrapped.getCenter());
            assertSame(min, wrapped.getMinimumPoint());
            assertSame(max, wrapped.getMaximumPoint());

            when(manager.getClaimsInSelection(loc, center)).thenReturn(Collections.singleton(claim));
            List<FactionsClaim> inSelection = claims.getClaimsInSelection(loc, center);
            assertEquals(1, inSelection.size());
            assertSame(faction, inSelection.get(0).getOwner());

            FactionsClaim created = claims.createClaim(faction, loc.getWorld(), 10, 0, 11, 1);
            assertEquals(0, created.getMinX());
            assertEquals(10, created.getMaxX());
            assertEquals(1, created.getMinZ());
            assertEquals(11, created.getMaxZ());
            assertEquals("world", created.getWorldName());
            FactionsClaim createdFromLocations = claims.createClaim(faction, loc, center);
            assertEquals(1, createdFromLocations.getMinX());
            assertEquals(5, createdFromLocations.getMaxX());
            assertEquals(2, createdFromLocations.getMinZ());
            assertEquals(5, createdFromLocations.getMaxZ());

            when(manager.isSelectionConnected(faction, claim)).thenReturn(true);
            when(manager.canClaimSelection(eq(faction), eq(claim), any(Player.class), eq(true))).thenReturn(true);
            when(manager.getClaimPrice(any(PlayerFaction.class), eq(100))).thenReturn(250);
            when(manager.addClaim(claim)).thenReturn(true);
            when(manager.removeClaim(claim)).thenReturn(true);
            when(manager.removeAllClaims(faction, ClaimChangeReason.UNCLAIM_ALL)).thenReturn(true);
            when(manager.getSafeLocation(claim)).thenReturn(center);
            Player player = mock(Player.class);
            PlayerFaction playerFaction = mock(PlayerFaction.class);
            when(manager.getSafeLocation(player)).thenReturn(center);

            assertTrue(claims.isSelectionConnected(faction, wrapped));
            assertTrue(claims.canClaimSelection(faction, wrapped, player, true));
            assertEquals(250, claims.getClaimPrice(playerFaction, 100));
            assertTrue(claims.addClaim(wrapped));
            assertTrue(claims.removeClaim(wrapped));
            assertTrue(claims.removeAllClaims(faction, FactionsClaimChangeReason.UNCLAIM_ALL));
            claims.saveClaims(true);
            assertSame(center, claims.getSafeLocation(player));
            assertSame(center, claims.getSafeLocation(wrapped));
            claims.showFactionMap(player);
            verify(map).showFactionMap(player);
            verify(manager).addClaim(claim);
            verify(manager).removeClaim(claim);
            verify(manager).removeAllClaims(faction, ClaimChangeReason.UNCLAIM_ALL);
            verify(manager).saveClaims(true);
            assertThrows(IllegalArgumentException.class, () -> claims.addClaim(mock(FactionsClaim.class)));
        } finally {
            setStatic(ClaimManager.class, "instance", oldClaimManager);
        }
    }

    @Test
    void selectionsAdapterDelegatesSelectionManager() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            SelectionManager manager = mock(SelectionManager.class);
            when(plugin.getSelectionManager()).thenReturn(manager);
            setStatic(Lazarus.class, "instance", plugin);
            LegacyFactionsCommandsSelections selections = new LegacyFactionsCommandsSelections();
            Player player = mock(Player.class);
            when(manager.getSelection(player)).thenReturn(null);
            assertNull(selections.getSelection(player));

            Selection selection = mock(Selection.class);
            Location posOne = mock(Location.class);
            Location posTwo = mock(Location.class);
            when(selection.getType()).thenReturn(SelectionType.SYSTEM_CLAIM);
            when(selection.areBothPositionsSet()).thenReturn(true);
            when(selection.getPosOne()).thenReturn(posOne);
            when(selection.getPosTwo()).thenReturn(posTwo);
            when(manager.getSelection(player)).thenReturn(selection);
            FactionsSelection snapshot = selections.getSelection(player);
            assertEquals(FactionsSelectionType.SYSTEM_CLAIM, snapshot.getType());
            assertTrue(snapshot.areBothPositionsSet());
            assertSame(posOne, snapshot.getPosOne());
            assertSame(posTwo, snapshot.getPosTwo());

            selections.toggleSelection(player, FactionsSelectionType.CLAIM);
            verify(manager).toggleSelectionProcess(player, SelectionType.CLAIM, null);
            selections.removeSelection(player);
            verify(manager).removeSelectionProcess(player);
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void timersAdapterDelegatesTimerManager() throws Exception {
        Object oldTimerManager = getStatic(TimerManager.class, "instance");
        try {
            TimerManager timerManager = mock(TimerManager.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            CombatTagTimer combat = mock(CombatTagTimer.class);
            HomeTimer home = mock(HomeTimer.class);
            StuckTimer stuck = mock(StuckTimer.class);
            FactionFreezeTimer freeze = mock(FactionFreezeTimer.class);
            DtrRegenTimer regen = mock(DtrRegenTimer.class);
            when(timerManager.getPvpProtTimer()).thenReturn(pvp);
            when(timerManager.getCombatTagTimer()).thenReturn(combat);
            when(timerManager.getHomeTimer()).thenReturn(home);
            when(timerManager.getStuckTimer()).thenReturn(stuck);
            when(timerManager.getFactionFreezeTimer()).thenReturn(freeze);
            when(timerManager.getDtrRegenTimer()).thenReturn(regen);
            setStatic(TimerManager.class, "instance", timerManager);

            LegacyFactionsCommandsTimers timers = new LegacyFactionsCommandsTimers();
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            when(pvp.isActive(player)).thenReturn(true);
            when(combat.isActive(player)).thenReturn(true);
            when(home.isActive(player)).thenReturn(true);
            when(stuck.isActive(player)).thenReturn(true);
            assertTrue(timers.isPvpProtectionActive(player));
            assertTrue(timers.isCombatTagActive(player));
            assertTrue(timers.isHomeTimerActive(player));
            timers.activateHomeTimer(player, 15, location);
            verify(home).activate(player, 15, location);
            assertTrue(timers.isStuckTimerActive(player));
            timers.activateStuckTimer(player, location);
            verify(stuck).activate(player, location);
            timers.cancelFactionFreeze(faction);
            verify(freeze).cancel(faction);
            timers.activateFactionFreeze(faction, 60);
            verify(freeze).activate(faction, 60);
            timers.addDtrRegen(faction, 1.25D);
            verify(regen).addFaction(faction, 1.25D);
        } finally {
            setStatic(TimerManager.class, "instance", oldTimerManager);
        }
    }

    @Test
    void integrationsDelegateLazarusModulesAndLeaderboards() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            EconomyApi economy = mock(EconomyApi.class);
            ProfilesApi profiles = mock(ProfilesApi.class);
            DeathbanApi deathban = mock(DeathbanApi.class);
            LeaderboardApi leaderboards = mock(LeaderboardApi.class);
            FactionCacheHolder holder = new FactionCacheHolder();
            PlayerCacheHolder playerHolder = new PlayerCacheHolder();
            KothApi koth = mock(KothApi.class);
            VanishApi vanish = mock(VanishApi.class);
            EotwApi eotw = mock(EotwApi.class);
            Player player = mock(Player.class);
            when(player.getUniqueId()).thenReturn(UUID.randomUUID());
            when(player.getName()).thenReturn("Player");
            FakeTabConfig tabConfig = new FakeTabConfig();
            tabConfig.sectionData("FACTION_INFO_MODULE")
                .putBoolean("ENABLED", false)
                .putInt("START_SLOT", 4)
                .putList("NO_FACTION", Arrays.asList("no1", "no2"))
                .putList("IN_FACTION", Arrays.asList("dtr", "home"));
            tabConfig.sectionData("NEXT_KOTH_MODULE")
                .putBoolean("ENABLED", false)
                .putInt("START_SLOT", 52)
                .putList("NONE_SCHEDULED", Collections.emptyList())
                .putList("SCHEDULED", Collections.emptyList())
                .putList("RUNNING_KOTH", Collections.emptyList());
            tabConfig.sectionData("PLAYER_LIST_MODULE")
                .putBoolean("ENABLED", true)
                .putInt("START_SLOT", 25)
                .putInt("NUMBER_OF_PLAYERS", 1)
                .putString("FACTION_NAME_COLOR", "§5")
                .putString("PLAYER_COLOR", "§a");
            FakeDisplayNms displayNms = new FakeDisplayNms();
            FakeDisplayServer displayServer = new FakeDisplayServer();
            FakeDisplayScheduler displayScheduler = new FakeDisplayScheduler();
            TabModule tabModule = new TabModule(tabConfig, displayServer, displayScheduler, displayNms,
                new FakeDisplayFormatting(), new FakeDisplayFactions(), new FakeDisplayClaims(),
                new FakeDisplayStaff(), new FakeDisplayProfiles(), new FakeDisplayGames(),
                new RecordingDisplayListeners());
            FakePlayerTab fakeTab = new FakePlayerTab(player);
            displayNms.tab = fakeTab;
            displayServer.online.add(player);
            tabModule.start();
            when(plugin.getEconomyManager()).thenReturn(economy);
            when(plugin.getUserdataManager()).thenReturn(profiles);
            when(plugin.getDeathbanManager()).thenReturn(deathban);
            when(plugin.getLeaderboardHandler()).thenReturn(leaderboards);
            when(leaderboards.getFactionCacheHolder()).thenReturn(holder);
            when(leaderboards.getPlayerCacheHolder()).thenReturn(playerHolder);
            when(plugin.getKothManager()).thenReturn(koth);
            when(plugin.getTabModule()).thenReturn(tabModule);
            when(plugin.getVanishManager()).thenReturn(vanish);
            when(plugin.getEotwHandler()).thenReturn(eotw);
            setStatic(Lazarus.class, "instance", plugin);

            LegacyFactionsCommandsIntegrations integrations = new LegacyFactionsCommandsIntegrations();
            when(economy.getBalance(player)).thenReturn(50);
            assertEquals(50, integrations.getBalance(player));
            integrations.addBalance(player, 10);
            integrations.removeBalance(player, 5);
            verify(economy).addBalance(player, 10);
            verify(economy).removeBalance(player, 5);

            Userdata userdata = mock(Userdata.class);
            when(profiles.getUserdata(player)).thenReturn(userdata);
            when(userdata.getLives()).thenReturn(3);
            me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsProfiles.LivesAccount account =
                integrations.account(player);
            assertEquals(3, account.getLives());
            account.setLives(4);
            verify(userdata).setLives(4);

            UUID uuid = UUID.randomUUID();
            when(deathban.isDeathBanned(uuid)).thenReturn(true);
            assertTrue(integrations.isDeathBanned(uuid));
            integrations.revivePlayer(uuid);
            verify(deathban).revivePlayer(uuid);

            UUID factionId = UUID.nameUUIDFromBytes("LeaderboardFaction".getBytes());
            holder.getTopKills().add(new UuidCacheEntry<>(factionId, "LeaderboardFaction", 12, 1L));
            FactionsCommandsLeaderboards.Leaderboard board = integrations.findFactionLeaderboard("KILLS");
            assertNotNull(board);
            assertEquals(FactionLeaderboardType.FACTION_KILLS.getTitle(), board.getTitle());
            assertEquals(FactionLeaderboardType.FACTION_KILLS.getLineFormat(), board.getLineFormat());
            assertFalse(board.isEmpty());
            assertEquals(1, board.getEntries().size());
            assertEquals(factionId, board.getEntries().get(0).getKey());
            assertEquals(12, board.getEntries().get(0).getValue());
            assertNull(integrations.findFactionLeaderboard("missing"));
            holder.getTopKills().clear();
            FactionsCommandsLeaderboards.Leaderboard empty = integrations.findFactionLeaderboard("kills");
            assertNotNull(empty);
            assertTrue(empty.isEmpty());

            me.qiooip.lazarus.games.koth.KothData kothData =
                mock(me.qiooip.lazarus.games.koth.KothData.class);
            when(koth.getKoth("KoTH")).thenReturn(kothData);
            integrations.setupKothColor("KoTH");
            verify(kothData).setupKothColor();

            PlayerFaction faction = mock(PlayerFaction.class);
            when(faction.getOnlinePlayers()).thenReturn(Collections.singletonList(player));
            when(faction.getMembers()).thenReturn(Collections.emptyMap());
            when(faction.getName()).thenReturn("Team");
            integrations.updateFactionPlayerList(faction);
            assertEquals("§5Team", fakeTab.lines.get(25));
            tabModule.stop();

            when(vanish.isVanished(player)).thenReturn(true);
            assertTrue(integrations.isVanished(player));
            when(eotw.isActive()).thenReturn(true);
            assertTrue(integrations.isActive());
            integrations.log("message");
            verify(plugin).log("message");
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void wiringCreatesCommandsModuleAndRegistersRoot() {
        Set<String> oldDisabled = Config.DISABLED_FACTION_SUBCOMMANDS;
        try {
            Config.DISABLED_FACTION_SUBCOMMANDS = new HashSet<>();
            FactionsApi api = mock(FactionsApi.class);
            RecordingCommandRegistrar registrar = new RecordingCommandRegistrar();
            me.qiooip.lazarus.modules.factions.commands.FactionsCommandsModule module =
                LegacyFactionsCommandsWiring.create(api, registrar);
            assertEquals("factionscommands", module.name());
            module.start();
            assertEquals(1, registrar.registrations.size());
            assertEquals("faction", registrar.registrations.get(0).name);
            assertEquals(Arrays.asList("f", "factions", "t", "team", "teams"),
                registrar.registrations.get(0).aliases);
            assertTrue(registrar.registrations.get(0).handler instanceof FactionsCommandHandler);
            assertEquals(71, ((FactionsCommandHandler) registrar.registrations.get(0).handler)
                .subCommands().size());
            module.stop();
        } finally {
            Config.DISABLED_FACTION_SUBCOMMANDS = oldDisabled;
        }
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
