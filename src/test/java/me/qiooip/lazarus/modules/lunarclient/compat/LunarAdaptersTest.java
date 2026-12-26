package me.qiooip.lazarus.modules.lunarclient.compat;

import com.lunarclient.bukkitapi.cooldown.LCCooldown;
import com.lunarclient.bukkitapi.event.LCPlayerRegisterEvent;
import com.lunarclient.bukkitapi.event.LCPlayerUnregisterEvent;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketModSettings;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketServerRule;
import com.lunarclient.bukkitapi.nethandler.client.LCPacketTeammates;
import com.lunarclient.bukkitapi.nethandler.client.obj.ModSettings;
import com.lunarclient.bukkitapi.nethandler.client.obj.ServerRule;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarClientListener;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarColors;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarFaction;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarGames;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarItems;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarKoth;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarPackets;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarWaypointListener;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionFocusedEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent;
import me.qiooip.lazarus.factions.event.FactionSetHomeEvent;
import me.qiooip.lazarus.factions.event.FactionUnfocusedEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.Capzone;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.games.conquest.event.ConquestStartEvent;
import me.qiooip.lazarus.games.conquest.event.ConquestStopEvent;
import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.games.dtc.event.DtcStartEvent;
import me.qiooip.lazarus.games.dtc.event.DtcStopEvent;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.games.koth.event.KothStartEvent;
import me.qiooip.lazarus.games.koth.event.KothStopEvent;
import me.qiooip.lazarus.handlers.event.ExitSetEvent;
import me.qiooip.lazarus.handlers.event.SpawnSetEvent;
import me.qiooip.lazarus.lunarclient.cooldown.CooldownType;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.lunarclient.api.LunarConquestZone;
import me.qiooip.lazarus.modules.lunarclient.api.LunarModOption;
import me.qiooip.lazarus.modules.lunarclient.api.LunarModSettings;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRule;
import me.qiooip.lazarus.modules.lunarclient.api.LunarServerRuleEntry;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypoint;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarCooldowns;
import me.qiooip.lazarus.modules.lunarclient.support.RecordingLunarListenerRegistrar;
import me.qiooip.lazarus.modules.lunarclient.support.RecordingLunarWaypoints;
import me.qiooip.lazarus.modules.lunarclient.support.TestBukkitServer;
import me.qiooip.lazarus.modules.lunarclient.support.TestPlayer;
import me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.timer.event.TimerActivateEvent;
import me.qiooip.lazarus.timer.event.TimerCancelEvent;
import me.qiooip.lazarus.timer.event.TimerExpireEvent;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LunarAdaptersTest {

    private static void setStatic(Class<?> type, String name, Object value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }

    @Test
    void settingsReadLiveFlagsAndConfigSections() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Field instance = Lazarus.class.getDeclaredField("instance");
            instance.setAccessible(true);
            Object oldInstance = instance.get(null);
            boolean oldCooldowns = Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED;
            boolean oldWaypoints = Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED;
            boolean oldTeam = Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED;
            boolean oldStaff = Config.LUNAR_CLIENT_API_STAFF_MODULES_ENABLED;
            List<String> oldMods = Config.LUNAR_CLIENT_FORCE_DISABLED_MODS;
            try {
                YamlConfiguration yaml = new YamlConfiguration();
                yaml.loadFromString(
                    "SERVER_RULES:\n"
                        + "  MINIMAP_STATUS: NEUTRAL\n"
                        + "  LEGACY_ENCHANTING: true\n"
                        + "  NUMBER: 5\n"
                        + "FORCED_WAYPOINTS:\n"
                        + "  SPAWN:\n"
                        + "    NAME: \"&aSpawn\"\n"
                        + "    COLOR: \"#00FF00\"\n"
                        + "    FORCED: true\n"
                        + "COOLDOWNS:\n"
                        + "  APPLE:\n"
                        + "    NAME: \"Golden Apple\"\n"
                        + "    MATERIAL_ID: \"322:0\"\n"
                );
                ConfigFile config = mock(ConfigFile.class);
                ConfigurationSection rules = yaml.getConfigurationSection("SERVER_RULES");
                ConfigurationSection waypoints = yaml.getConfigurationSection("FORCED_WAYPOINTS");
                ConfigurationSection cooldowns = yaml.getConfigurationSection("COOLDOWNS");
                when(config.getSection("SERVER_RULES")).thenReturn(rules);
                when(config.getSection("FORCED_WAYPOINTS")).thenReturn(waypoints);
                when(config.getSection("COOLDOWNS")).thenReturn(cooldowns);
                Lazarus plugin = mock(Lazarus.class);
                when(plugin.getConfig()).thenReturn(config);
                instance.set(null, plugin);

                Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED = true;
                Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED = false;
                Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED = true;
                Config.LUNAR_CLIENT_API_STAFF_MODULES_ENABLED = false;
                List<String> mods = Arrays.asList("mod1", "mod2");
                Config.LUNAR_CLIENT_FORCE_DISABLED_MODS = mods;
                LegacyLunarSettings settings = new LegacyLunarSettings();

                assertTrue(settings.cooldownsEnabled());
                assertFalse(settings.forcedWaypointsEnabled());
                assertTrue(settings.teamViewEnabled());
                assertFalse(settings.staffModulesEnabled());
                assertSame(mods, settings.forceDisabledMods());

                Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED = false;
                Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED = true;
                Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED = false;
                Config.LUNAR_CLIENT_API_STAFF_MODULES_ENABLED = true;
                assertFalse(settings.cooldownsEnabled());
                assertTrue(settings.forcedWaypointsEnabled());
                assertFalse(settings.teamViewEnabled());
                assertTrue(settings.staffModulesEnabled());

                List<LunarServerRuleEntry> ruleEntries = settings.serverRules();
                assertEquals(3, ruleEntries.size());
                assertEquals("MINIMAP_STATUS", ruleEntries.get(0).getKey());
                assertTrue(ruleEntries.get(0).isString());
                assertEquals("NEUTRAL", ruleEntries.get(0).getStringValue());
                assertEquals("LEGACY_ENCHANTING", ruleEntries.get(1).getKey());
                assertFalse(ruleEntries.get(1).isString());
                assertTrue(ruleEntries.get(1).getBooleanValue());
                assertEquals("NUMBER", ruleEntries.get(2).getKey());
                assertFalse(ruleEntries.get(2).isString());
                assertFalse(ruleEntries.get(2).getBooleanValue());

                assertEquals(1, settings.forcedWaypoints().size());
                assertEquals("SPAWN", settings.forcedWaypoints().get(0).getKey());
                assertEquals("&aSpawn", settings.forcedWaypoints().get(0).getName());
                assertEquals("#00FF00", settings.forcedWaypoints().get(0).getColor());
                assertTrue(settings.forcedWaypoints().get(0).isForced());

                assertEquals(1, settings.cooldowns().size());
                assertEquals("APPLE", settings.cooldowns().get(0).getKey());
                assertEquals("Golden Apple", settings.cooldowns().get(0).getName());
                assertEquals("322:0", settings.cooldowns().get(0).getMaterialId());
            } finally {
                Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED = oldCooldowns;
                Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED = oldWaypoints;
                Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED = oldTeam;
                Config.LUNAR_CLIENT_API_STAFF_MODULES_ENABLED = oldStaff;
                Config.LUNAR_CLIENT_FORCE_DISABLED_MODS = oldMods;
                instance.set(null, oldInstance);
            }
        }
    }

    @Test
    void colorsAndItemsTranslateAndParseLikeLegacyUtilities() throws Exception {
        LegacyLunarColors colors = new LegacyLunarColors();
        assertEquals("§aHello", colors.translate("&aHello"));

        Field byName = ItemUtils.class.getDeclaredField("ITEMS_BY_NAME");
        byName.setAccessible(true);
        Field byMaterial = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        byMaterial.setAccessible(true);
        Object oldByName = byName.get(null);
        Object oldByMaterial = byMaterial.get(null);
        try {
            byName.set(null, new TreeMap<String, String>(String.CASE_INSENSITIVE_ORDER));
            byMaterial.set(null, new HashMap<String, String>());
            LegacyLunarItems items = new LegacyLunarItems();

            assertEquals(Material.STONE, items.parseMaterial("STONE"));
            assertEquals(Material.STONE, items.parseMaterial("1:0"));
            assertNull(items.parseMaterial("not-a-material"));
        } finally {
            byName.set(null, oldByName);
            byMaterial.set(null, oldByMaterial);
        }
    }

    @Test
    void gamesAdapterDelegatesWorldsConquestAndDtcWithLegacyGuards() throws Exception {
        Field instance = Lazarus.class.getDeclaredField("instance");
        instance.setAccessible(true);
        Object oldInstance = instance.get(null);
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        Map<Environment, Location> oldExits = Config.WORLD_EXITS;
        try {
            Lazarus plugin = mock(Lazarus.class);
            ConquestApi conquest = mock(ConquestApi.class);
            DtcApi dtc = mock(DtcApi.class);
            when(plugin.getConquestManager()).thenReturn(conquest);
            when(plugin.getDtcManager()).thenReturn(dtc);
            instance.set(null, plugin);
            Location spawn = mock(Location.class);
            Location exit = mock(Location.class);
            Config.WORLD_SPAWNS = new EnumMap<>(Environment.class);
            Config.WORLD_EXITS = new EnumMap<>(Environment.class);
            Config.WORLD_SPAWNS.put(Environment.NORMAL, spawn);
            Config.WORLD_EXITS.put(Environment.THE_END, exit);
            LegacyLunarGames games = new LegacyLunarGames();

            assertSame(spawn, games.worldSpawn(Environment.NORMAL));
            assertNull(games.worldSpawn(Environment.NETHER));
            assertSame(exit, games.worldExit(Environment.THE_END));
            assertNull(games.worldExit(Environment.NETHER));

            when(conquest.isActive()).thenReturn(false);
            assertNull(games.conquestZoneCenter(LunarConquestZone.RED));
            verify(conquest, never()).getRunningConquest();

            when(conquest.isActive()).thenReturn(true);
            RunningConquest running = mock(RunningConquest.class);
            Map<ZoneType, Capzone> capzones = new EnumMap<>(ZoneType.class);
            Map<LunarConquestZone, Location> expected = new EnumMap<>(LunarConquestZone.class);
            for(LunarConquestZone zone : LunarConquestZone.values()) {
                ZoneType legacy = ZoneType.valueOf(zone.name());
                Capzone capzone = mock(Capzone.class);
                Cuboid cuboid = mock(Cuboid.class);
                Location center = mock(Location.class);
                expected.put(zone, center);
                when(capzone.getCuboid()).thenReturn(cuboid);
                when(cuboid.getCenterWithMinY()).thenReturn(center);
                capzones.put(legacy, capzone);
            }
            when(conquest.getRunningConquest()).thenReturn(running);
            when(running.getCapzones()).thenReturn(capzones);
            for(LunarConquestZone zone : LunarConquestZone.values()) {
                assertSame(expected.get(zone), games.conquestZoneCenter(zone));
            }

            when(dtc.isActive()).thenReturn(false);
            assertNull(games.dtcLocation());
            when(dtc.isActive()).thenReturn(true);
            DtcData data = mock(DtcData.class);
            Location dtcLocation = mock(Location.class);
            when(dtc.getDtcData()).thenReturn(data);
            when(data.getLocation()).thenReturn(dtcLocation);
            assertSame(dtcLocation, games.dtcLocation());
            when(data.getLocation()).thenReturn(null);
            assertThrows(NullPointerException.class, games::dtcLocation);
        } finally {
            Config.WORLD_SPAWNS = oldSpawns;
            Config.WORLD_EXITS = oldExits;
            instance.set(null, oldInstance);
        }
    }

    @Test
    void factionsAndKothAdaptersDelegateLiveState() throws Exception {
        Field instance = FactionsManager.class.getDeclaredField("instance");
        instance.setAccessible(true);
        Object oldInstance = instance.get(null);
        try {
            FactionsManager manager = mock(FactionsManager.class);
            instance.set(null, manager);
            Player player = mock(Player.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            when(manager.getPlayerFaction(player)).thenReturn(faction);
            Location home = mock(Location.class);
            Location rally = mock(Location.class);
            List<Player> online = Collections.singletonList(player);
            when(faction.getOnlinePlayers()).thenReturn(online);
            when(faction.getHome()).thenReturn(home);
            when(faction.getRallyLocation()).thenReturn(rally);
            LegacyLunarFactions factions = new LegacyLunarFactions();
            LegacyLunarFaction wrapper = (LegacyLunarFaction) factions.getPlayerFaction(player);

            assertNotNull(wrapper);
            assertSame(online, wrapper.getOnlinePlayers());
            assertSame(home, wrapper.getHome());
            assertSame(rally, wrapper.getRallyLocation());

            when(faction.getFocusedFaction()).thenReturn(null);
            assertNull(wrapper.getFocusedHome());
            UUID focusedId = UUID.randomUUID();
            PlayerFaction focused = mock(PlayerFaction.class);
            when(faction.getFocusedFaction()).thenReturn(focusedId);
            when(faction.getFocusedAsFaction()).thenReturn(focused);
            when(focused.getHome()).thenReturn(home);
            assertSame(home, wrapper.getFocusedHome());
            when(focused.getHome()).thenReturn(null);
            assertNull(wrapper.getFocusedHome());
            when(faction.getFocusedAsFaction()).thenReturn(null);
            assertNull(wrapper.getFocusedHome());

            LegacyLunarFaction same = new LegacyLunarFaction(faction);
            assertEquals(wrapper, same);
            assertEquals(wrapper.hashCode(), same.hashCode());
            assertFalse(wrapper.equals(new LegacyLunarFaction(mock(PlayerFaction.class))));

            when(manager.getPlayerFaction(player)).thenReturn(null);
            assertNull(factions.getPlayerFaction(player));

            KothData data = mock(KothData.class);
            Cuboid cuboid = mock(Cuboid.class);
            Location center = mock(Location.class);
            when(data.getName()).thenReturn("Koth");
            when(data.getCuboid()).thenReturn(cuboid);
            when(cuboid.getCenterWithMinY()).thenReturn(center);
            LegacyLunarKoth koth = new LegacyLunarKoth(data);
            assertEquals("Koth", koth.getName());
            assertSame(center, koth.getCenter());
        } finally {
            instance.set(null, oldInstance);
        }
    }

    @Test
    void timersAdapterBindsTranslatesLegacyEventsAndFiltersNonPlayerTimers() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            FakeLunarCooldowns cooldowns = new FakeLunarCooldowns();
            RecordingLunarListenerRegistrar registrar = new RecordingLunarListenerRegistrar();
            LegacyLunarTimers timers = new LegacyLunarTimers(registrar);

            timers.bind(cooldowns);

            assertEquals(Collections.singletonList(timers), registrar.registered);
            UUID uuid = UUID.randomUUID();
            PlayerTimer playerTimer = mock(PlayerTimer.class);
            when(playerTimer.getLunarCooldownType()).thenReturn(CooldownType.APPLE);

            TimerActivateEvent activate = new TimerActivateEvent(uuid, playerTimer, 25);
            timers.onTimerActivate(activate);
            TimerCancelEvent cancel = new TimerCancelEvent(uuid, playerTimer);
            timers.onTimerCancel(cancel);
            TimerExpireEvent expire = new TimerExpireEvent(uuid, playerTimer);
            timers.onTimerExpire(expire);

            assertEquals(3, cooldowns.calls.size());
            assertEquals("activate", cooldowns.calls.get(0).action);
            assertEquals(uuid, cooldowns.calls.get(0).uuid);
            assertEquals(25, cooldowns.calls.get(0).delay);
            assertEquals(me.qiooip.lazarus.modules.lunarclient.api.LunarCooldownType.APPLE,
                cooldowns.calls.get(0).type);
            assertEquals("cancel", cooldowns.calls.get(1).action);
            assertEquals("expire", cooldowns.calls.get(2).action);

            Timer otherTimer = mock(Timer.class);
            when(otherTimer.getLunarCooldownType()).thenReturn(CooldownType.HOME);
            timers.onTimerActivate(new TimerActivateEvent(uuid, otherTimer, 5));
            timers.onTimerCancel(new TimerCancelEvent(uuid, otherTimer));
            timers.onTimerExpire(new TimerExpireEvent(uuid, otherTimer));
            when(playerTimer.getLunarCooldownType()).thenReturn(null);
            timers.onTimerActivate(new TimerActivateEvent(uuid, playerTimer, 5));
            timers.onTimerCancel(new TimerCancelEvent(uuid, playerTimer));
            timers.onTimerExpire(new TimerExpireEvent(uuid, playerTimer));

            assertEquals(3, cooldowns.calls.size());
            assertTrue(LegacyLunarTimers.class.getMethod("onTimerActivate", TimerActivateEvent.class)
                .getAnnotation(EventHandler.class).ignoreCancelled());
            assertFalse(LegacyLunarTimers.class.getMethod("onTimerCancel", TimerCancelEvent.class)
                .getAnnotation(EventHandler.class).ignoreCancelled());
            assertFalse(LegacyLunarTimers.class.getMethod("onTimerExpire", TimerExpireEvent.class)
                .getAnnotation(EventHandler.class).ignoreCancelled());
        }
    }

    @Test
    void waypointListenerTranslatesAllSeventeenLegacyEventsAndIgnoresSystemFactionDisband() {
        RecordingLunarWaypoints waypoints = new RecordingLunarWaypoints();
        LegacyLunarWaypointListener listener = new LegacyLunarWaypointListener(waypoints);
        TestPlayer player = new TestPlayer("Player");
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getOnlinePlayers()).thenReturn(Collections.singletonList(player.asPlayer()));

        FactionDisbandEvent disband = mock(FactionDisbandEvent.class);
        when(disband.getFaction()).thenReturn(faction);
        listener.onFactionDisband(disband);
        FactionDisbandEvent systemDisband = mock(FactionDisbandEvent.class);
        when(systemDisband.getFaction()).thenReturn(mock(Faction.class));
        listener.onFactionDisband(systemDisband);

        PlayerJoinFactionEvent join = mock(PlayerJoinFactionEvent.class);
        FactionPlayer factionPlayer = mock(FactionPlayer.class);
        when(factionPlayer.getPlayer()).thenReturn(player.asPlayer());
        when(join.getFactionPlayer()).thenReturn(factionPlayer);
        listener.onPlayerJoinFaction(join);

        PlayerLeaveFactionEvent leave = mock(PlayerLeaveFactionEvent.class);
        when(leave.getFactionPlayer()).thenReturn(factionPlayer);
        listener.onPlayerLeaveFaction(leave);

        FactionFocusedEvent focused = mock(FactionFocusedEvent.class);
        when(focused.getFaction()).thenReturn(faction);
        listener.onFactionPlayerFocused(focused);

        FactionUnfocusedEvent unfocused = mock(FactionUnfocusedEvent.class);
        when(unfocused.getFaction()).thenReturn(faction);
        listener.onFactionPlayerUnfocused(unfocused);

        FactionSetHomeEvent setHome = mock(FactionSetHomeEvent.class);
        when(setHome.getFaction()).thenReturn(faction);
        listener.onFactionSetHome(setHome);

        FactionRallyEvent rally = mock(FactionRallyEvent.class);
        when(rally.getFaction()).thenReturn(faction);
        listener.onFactionRally(rally);

        SpawnSetEvent spawn = mock(SpawnSetEvent.class);
        when(spawn.getEnvironment()).thenReturn(Environment.NETHER);
        listener.onSpawnSet(spawn);

        listener.onExitSet(mock(ExitSetEvent.class));

        KothData kothData = mock(KothData.class);
        Cuboid cuboid = mock(Cuboid.class);
        Location center = mock(Location.class);
        when(kothData.getName()).thenReturn("Koth");
        when(kothData.getCuboid()).thenReturn(cuboid);
        when(cuboid.getCenterWithMinY()).thenReturn(center);
        RunningKoth runningKoth = mock(RunningKoth.class);
        when(runningKoth.getKothData()).thenReturn(kothData);
        KothStartEvent kothStart = mock(KothStartEvent.class);
        when(kothStart.getKoth()).thenReturn(runningKoth);
        listener.onKoTHStart(kothStart);
        KothStopEvent kothStop = mock(KothStopEvent.class);
        when(kothStop.getKoth()).thenReturn(kothData);
        listener.onKoTHStop(kothStop);

        listener.onConquestStart(mock(ConquestStartEvent.class));
        listener.onConquestStop(mock(ConquestStopEvent.class));
        listener.onDtcStart(mock(DtcStartEvent.class));
        listener.onDtcStop(mock(DtcStopEvent.class));
        listener.onPlayerRegisterLCEvent(new LCPlayerRegisterEvent(player.asPlayer()));
        listener.onPlayerUnregisterLC(new LCPlayerUnregisterEvent(player.asPlayer()));

        assertEquals(17, waypoints.calls.size());
        List<String> actions = new ArrayList<>();
        for(RecordingLunarWaypoints.Call call : waypoints.calls) {
            actions.add(call.action);
        }
        assertEquals(Arrays.asList("faction-disband", "player-join", "player-leave", "faction-focused",
            "faction-unfocused", "faction-home", "faction-rally", "spawn-set", "exit-set",
            "koth-start", "koth-stop", "conquest-start", "conquest-stop", "dtc-start", "dtc-stop",
            "player-register", "player-unregister"), actions);
        assertNotNull(waypoints.calls.get(0).faction);
        assertNull(waypoints.calls.get(7).player);
        assertEquals(Environment.NETHER, waypoints.calls.get(7).environment);
        assertNotNull(waypoints.calls.get(9).koth);
        assertEquals("Koth", waypoints.calls.get(9).koth.getName());
        assertSame(center, waypoints.calls.get(9).koth.getCenter());
        assertNotNull(waypoints.calls.get(10).koth);

        assertTrue(annotation(listener, "onFactionDisband", FactionDisbandEvent.class).ignoreCancelled());
        assertTrue(annotation(listener, "onPlayerJoinFaction", PlayerJoinFactionEvent.class).ignoreCancelled());
        assertTrue(annotation(listener, "onPlayerLeaveFaction", PlayerLeaveFactionEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onFactionPlayerFocused", FactionFocusedEvent.class).ignoreCancelled());
        assertTrue(annotation(listener, "onFactionPlayerUnfocused", FactionUnfocusedEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onFactionSetHome", FactionSetHomeEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onFactionRally", FactionRallyEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onSpawnSet", SpawnSetEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onExitSet", ExitSetEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onKoTHStart", KothStartEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onKoTHStop", KothStopEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onConquestStart", ConquestStartEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onConquestStop", ConquestStopEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onDtcStart", DtcStartEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onDtcStop", DtcStopEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onPlayerRegisterLCEvent", LCPlayerRegisterEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onPlayerUnregisterLC", LCPlayerUnregisterEvent.class).ignoreCancelled());
    }

    private static EventHandler annotation(Object target, String method, Class<?> parameter) {
        try {
            return target.getClass().getMethod(method, parameter).getAnnotation(EventHandler.class);
        } catch(NoSuchMethodException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void clientListenerDelegatesRegistrationUnregistrationAndStaffToggle() {
        FakeLunarClientEvents events = new FakeLunarClientEvents();
        LegacyLunarClientListener listener = new LegacyLunarClientListener(events);
        TestPlayer player = new TestPlayer("Player");

        listener.onPlayerRegisterLC(new LCPlayerRegisterEvent(player.asPlayer()));
        listener.onPlayerUnregisterLC(new LCPlayerUnregisterEvent(player.asPlayer()));
        StaffModeToggleEvent staff = mock(StaffModeToggleEvent.class);
        when(staff.getPlayer()).thenReturn(player.asPlayer());
        when(staff.isEnable()).thenReturn(true);
        listener.onStaffModeToggle(staff);

        assertEquals(Arrays.asList("register", "unregister", "staff"), events.events);
        assertEquals(Collections.singletonList(player.asPlayer()), events.registered);
        assertEquals(Collections.singletonList(player.asPlayer()), events.unregistered);
        assertEquals(Collections.singletonList(player.asPlayer()), events.staffPlayers);
        assertEquals(Collections.singletonList(true), events.staffToggles);
        assertFalse(annotation(listener, "onPlayerRegisterLC", LCPlayerRegisterEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onPlayerUnregisterLC", LCPlayerUnregisterEvent.class).ignoreCancelled());
        assertFalse(annotation(listener, "onStaffModeToggle", StaffModeToggleEvent.class).ignoreCancelled());
    }

    @Test
    void packetsConvertModelsToLunarPacketsWithoutTouchingStaticApi() {
        LunarModSettings settings = new LunarModSettings(Arrays.asList("a", "b", "a"));
        LCPacketModSettings packet = LegacyLunarPackets.createModSettingsPacket(settings);
        ModSettings raw = packet.getSettings();
        assertEquals(2, raw.getModSettings().size());
        assertFalse(raw.getModSetting("a").isEnabled());
        assertTrue(raw.getModSetting("a").getProperties().isEmpty());
        assertFalse(raw.getModSetting("b").isEnabled());

        LCPacketServerRule stringRule = LegacyLunarPackets.createServerRulePacket(
            LunarServerRule.MINIMAP_STATUS, "NEUTRAL");
        assertEquals(ServerRule.MINIMAP_STATUS, stringRule.getRule());
        assertEquals("NEUTRAL", stringRule.getStringValue());
        LCPacketServerRule booleanRule = LegacyLunarPackets.createServerRulePacket(
            LunarServerRule.LEGACY_ENCHANTING, true);
        assertEquals(ServerRule.LEGACY_ENCHANTING, booleanRule.getRule());
        assertTrue(booleanRule.isBooleanValue());

        LCCooldown cooldown = LegacyLunarPackets.createCooldown("Home", 12, Material.GOLDEN_APPLE);
        assertEquals("Home", cooldown.getName());
        assertEquals(12000L, cooldown.getMillis());
        assertEquals(Material.GOLDEN_APPLE, cooldown.getItemId());

        UUID uuid = UUID.randomUUID();
        Map<UUID, Map<String, Double>> positions = new HashMap<>();
        Map<String, Double> position = new HashMap<>();
        position.put("x", 1.0);
        position.put("y", 2.0);
        position.put("z", 3.0);
        positions.put(uuid, position);
        LCPacketTeammates teammates = LegacyLunarPackets.createTeammatesPacket(positions);
        assertNotNull(teammates);
        assertNull(teammates.getLeader());
        assertEquals(2000L, teammates.getLastMs());
        assertSame(positions, teammates.getPlayers());
        assertNull(LegacyLunarPackets.createTeammatesPacket(null));
    }

    @Test
    void schedulerRunsSyncRunnableAndAsyncTimerThroughLegacyTasks() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Field instance = Lazarus.class.getDeclaredField("instance");
            instance.setAccessible(true);
            Object oldInstance = instance.get(null);
            try {
                Lazarus plugin = mock(Lazarus.class);
                instance.set(null, plugin);
                LegacyLunarScheduler scheduler = new LegacyLunarScheduler();
                List<Integer> calls = new ArrayList<>();

                scheduler.runSync(() -> calls.add(1));

                ArgumentCaptor<Runnable> sync = ArgumentCaptor.forClass(Runnable.class);
                verify(bukkit.scheduler()).runTask(eq(plugin), sync.capture());
                sync.getValue().run();
                assertEquals(Collections.singletonList(1), calls);

                BukkitTask bukkitTask = mock(BukkitTask.class);
                BukkitScheduler bukkitScheduler = bukkit.scheduler();
                when(bukkitScheduler.runTaskTimerAsynchronously(eq(plugin), any(Runnable.class), eq(0L), eq(20L)))
                    .thenReturn(bukkitTask);
                me.qiooip.lazarus.modules.lunarclient.api.LunarTask task =
                    scheduler.runAsyncTimer(0L, 20L, () -> calls.add(2));
                ArgumentCaptor<Runnable> async = ArgumentCaptor.forClass(Runnable.class);
                verify(bukkitScheduler).runTaskTimerAsynchronously(eq(plugin), async.capture(), eq(0L), eq(20L));
                async.getValue().run();
                assertEquals(Arrays.asList(1, 2), calls);
                task.cancel();
                verify(bukkitTask).cancel();
            } finally {
                instance.set(null, oldInstance);
            }
        }
    }
}
