package me.qiooip.lazarus.modules.lunarclient.bukkit;

import me.qiooip.lazarus.modules.lunarclient.api.LunarConquestZone;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointSetting;
import me.qiooip.lazarus.modules.lunarclient.api.LunarWaypointType;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarColors;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarFaction;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarFactions;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarGames;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarKoth;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPackets;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarSettings;
import me.qiooip.lazarus.modules.lunarclient.support.TestPlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LunarWaypointServiceTest {

    private FakeLunarSettings settings;
    private FakeLunarColors colors;
    private FakeLunarPlayers players;
    private FakeLunarFactions factions;
    private FakeLunarGames games;
    private FakeLunarPackets packets;
    private FakeLunarScheduler scheduler;
    private FakeLunarClientEvents presence;
    private World world;

    @BeforeEach
    void setUp() {
        this.settings = new FakeLunarSettings();
        this.colors = new FakeLunarColors();
        this.players = new FakeLunarPlayers();
        this.factions = new FakeLunarFactions();
        this.games = new FakeLunarGames();
        this.packets = new FakeLunarPackets();
        this.scheduler = new FakeLunarScheduler();
        this.presence = new FakeLunarClientEvents();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
    }

    private LunarWaypointService service() {
        return new LunarWaypointService(this.settings, this.colors, this.players, this.factions,
            this.games, this.packets, this.scheduler, this.presence);
    }

    private Location location(double x, double y, double z) {
        return new Location(this.world, x, y, z);
    }

    private LunarWaypointSetting waypoint(String key, String name, String color, boolean forced) {
        return new LunarWaypointSetting(key, name, color, forced);
    }

    private TestPlayer addPlayer(String name) {
        TestPlayer player = new TestPlayer(name);
        this.players.byUuid.put(player.getUniqueId(), player.asPlayer());
        this.presence.players.add(player.getUniqueId());
        return player;
    }

    private Set<String> sentNames() {
        Set<String> names = new HashSet<>();
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            if(call.add) names.add(call.waypoint.getName());
        }
        return names;
    }

    private List<FakeLunarPackets.WaypointCall> callsFor(TestPlayer player) {
        List<FakeLunarPackets.WaypointCall> calls = new ArrayList<>();
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            if(call.player == player.asPlayer()) calls.add(call);
        }
        return calls;
    }

    @Test
    void setupTranslatesNamesDecodesColorsAndRejectsInvalidDefinitions() {
        Location spawn = this.location(10, 64, 10);
        this.games.spawns.put(Environment.NORMAL, spawn);
        this.settings.forcedWaypoints.add(waypoint("SPAWN", "&aSpawn", "#00FF00", true));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");

        service.onPlayerRegister(player.asPlayer());

        assertEquals(Arrays.asList("&aSpawn"), this.colors.translated);
        assertEquals(1, this.packets.waypoints.size());
        FakeLunarPackets.WaypointCall call = this.packets.waypoints.get(0);
        assertTrue(call.add);
        assertEquals("§aSpawn", call.waypoint.getName());
        assertEquals(spawn, call.waypoint.getLocation());
        assertEquals(Color.decode("#00FF00").getRGB(), call.waypoint.getRgbColor());
        assertTrue(call.waypoint.isForced());

        this.settings.forcedWaypoints.clear();
        this.settings.forcedWaypoints.add(waypoint("INVALID", "&cBad", "#FFFFFF", false));
        assertThrows(IllegalArgumentException.class, this::service);

        this.settings.forcedWaypoints.clear();
        this.settings.forcedWaypoints.add(waypoint("SPAWN", "&cBad", "not-a-color", false));
        assertThrows(NumberFormatException.class, this::service);
        assertTrue(this.colors.translated.contains("&cBad"));
    }

    @Test
    void registerSendsConfiguredGlobalWaypointsInTypeOrderAndSkipsUnconfiguredTypes() {
        Location spawn = this.location(1, 2, 3);
        Location netherSpawn = this.location(4, 5, 6);
        Location endSpawn = this.location(7, 8, 9);
        Location exit = this.location(10, 11, 12);
        Location dtc = this.location(13, 14, 15);
        this.games.spawns.put(Environment.NORMAL, spawn);
        this.games.spawns.put(Environment.NETHER, netherSpawn);
        this.games.spawns.put(Environment.THE_END, endSpawn);
        this.games.exits.put(Environment.THE_END, exit);
        this.games.dtcLocation = dtc;
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("CONQUEST_RED", "&cRed", "#FF0000", true),
            waypoint("SPAWN", "&aSpawn", "#00FF00", true),
            waypoint("NETHER_SPAWN", "&aNether", "#00FF00", true),
            waypoint("END_SPAWN", "&aEnd", "#00FF00", true),
            waypoint("KOTH", "&3<name> KoTH", "#00FFFF", true),
            waypoint("DTC", "&4DTC", "#202020", true),
            waypoint("END_EXIT", "&fExit", "#FFFFFF", true),
            waypoint("FACTION_RALLY", "&dRally", "#FF33FF", true),
            waypoint("FACTION_HOME", "&bHome", "#CC0000", true),
            waypoint("FOCUSED_FACTION_HOME", "&5Focused", "#990000", true)
        ));
        this.games.conquestCenters.put(LunarConquestZone.RED, this.location(20, 21, 22));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");

        service.onPlayerRegister(player.asPlayer());

        List<String> names = new ArrayList<>();
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertTrue(call.add);
            names.add(call.waypoint.getName());
        }
        assertEquals(Arrays.asList("§cRed", "§aSpawn", "§aNether", "§aEnd", "§4DTC", "§fExit"), names);
    }

    @Test
    void factionEventsUpdateRallyHomeAndFocusedWaypointsForOnlineMembers() {
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("FACTION_RALLY", "&dRally", "#FF33FF", true),
            waypoint("FACTION_HOME", "&bHome", "#CC0000", true),
            waypoint("FOCUSED_FACTION_HOME", "&5Focused", "#990000", true)
        ));
        LunarWaypointService service = this.service();
        TestPlayer first = new TestPlayer("First");
        TestPlayer second = new TestPlayer("Second");
        this.players.byUuid.put(first.getUniqueId(), first.asPlayer());
        this.players.byUuid.put(second.getUniqueId(), second.asPlayer());
        this.factions.copyFactions = true;
        UUID factionId = UUID.randomUUID();
        FakeLunarFaction faction = this.factions.create(factionId);
        faction.online.addAll(Arrays.asList(first.asPlayer(), second.asPlayer()));
        this.factions.assign(first.asPlayer(), faction);
        this.factions.assign(second.asPlayer(), faction);
        Location home = this.location(1, 64, 1);
        Location rally = this.location(2, 64, 2);
        Location focused = this.location(3, 64, 3);
        faction.home = home;
        faction.rallyLocation = rally;
        faction.focusedHome = focused;

        service.onFactionSetHome(faction);
        assertEquals(2, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertTrue(call.add);
            assertEquals("§bHome", call.waypoint.getName());
            assertEquals(home, call.waypoint.getLocation());
        }

        this.packets.clear();
        Location newHome = this.location(9, 64, 9);
        faction.home = newHome;
        service.onFactionSetHome(faction);
        assertEquals(4, this.packets.waypoints.size());
        List<FakeLunarPackets.WaypointCall> firstCalls = this.callsFor(first);
        assertEquals(2, firstCalls.size());
        assertFalse(firstCalls.get(0).add);
        assertEquals(home, firstCalls.get(0).waypoint.getLocation());
        assertTrue(firstCalls.get(1).add);
        assertEquals(newHome, firstCalls.get(1).waypoint.getLocation());

        this.packets.clear();
        service.onFactionRally(faction);
        assertEquals(2, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertEquals("§dRally", call.waypoint.getName());
            assertEquals(rally, call.waypoint.getLocation());
        }

        this.packets.clear();
        faction.rallyLocation = null;
        service.onFactionRally(faction);
        assertEquals(2, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertFalse(call.add);
            assertEquals("§dRally", call.waypoint.getName());
        }

        this.packets.clear();
        service.onFactionFocused(faction);
        assertEquals(2, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertTrue(call.add);
            assertEquals("§5Focused", call.waypoint.getName());
            assertEquals(focused, call.waypoint.getLocation());
        }
    }

    @Test
    void unfocusedSchedulesSyncAndResolvesFactionPlayersAndHomeLazily() {
        this.settings.forcedWaypoints.add(waypoint("FOCUSED_FACTION_HOME", "&5Focused", "#990000", true));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        FakeLunarFaction faction = this.factions.create(UUID.randomUUID());
        faction.online.add(player.asPlayer());
        faction.focusedHome = this.location(1, 1, 1);
        this.factions.assign(player.asPlayer(), faction);

        service.onFactionUnfocused(faction);
        assertTrue(this.packets.waypoints.isEmpty());
        assertEquals(1, this.scheduler.syncTasks.size());
        Location changed = this.location(2, 2, 2);
        faction.focusedHome = changed;
        TestPlayer late = this.addPlayer("Late");
        faction.online.add(late.asPlayer());
        this.factions.assign(late.asPlayer(), faction);

        this.scheduler.runSyncTasks();

        assertEquals(2, this.packets.waypoints.size());
        Set<Location> locations = new HashSet<>();
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertTrue(call.add);
            locations.add(call.waypoint.getLocation());
        }
        assertEquals(new HashSet<>(Arrays.asList(changed)), locations);
    }

    @Test
    void disbandUpdatesRallyHomeAndFocusedForEachMemberInOrderAndJoinLeaveDelegate() {
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("FACTION_RALLY", "&dRally", "#FF33FF", true),
            waypoint("FACTION_HOME", "&bHome", "#CC0000", true),
            waypoint("FOCUSED_FACTION_HOME", "&5Focused", "#990000", true)
        ));
        LunarWaypointService service = this.service();
        TestPlayer first = new TestPlayer("First");
        TestPlayer second = new TestPlayer("Second");
        this.players.byUuid.put(first.getUniqueId(), first.asPlayer());
        this.players.byUuid.put(second.getUniqueId(), second.asPlayer());
        this.factions.copyFactions = true;
        FakeLunarFaction faction = this.factions.create(UUID.randomUUID());
        faction.online.addAll(Arrays.asList(first.asPlayer(), second.asPlayer()));
        faction.home = this.location(1, 1, 1);
        faction.rallyLocation = this.location(2, 2, 2);
        faction.focusedHome = this.location(3, 3, 3);
        this.factions.assign(first.asPlayer(), faction);
        this.factions.assign(second.asPlayer(), faction);

        service.onFactionDisband(faction);

        List<FakeLunarPackets.WaypointCall> firstCalls = this.callsFor(first);
        assertEquals(3, firstCalls.size());
        assertEquals(Arrays.asList("§dRally", "§bHome", "§5Focused"), Arrays.asList(
            firstCalls.get(0).waypoint.getName(), firstCalls.get(1).waypoint.getName(),
            firstCalls.get(2).waypoint.getName()));
        assertEquals(3, this.callsFor(second).size());
        assertEquals(6, this.factions.lookups.size());

        this.packets.clear();
        this.factions.lookups.clear();
        service.onPlayerJoinFaction(first.asPlayer());
        assertEquals(6, this.packets.waypoints.size());
        assertEquals(3, this.factions.lookups.size());

        this.packets.clear();
        service.onPlayerLeaveFaction(null);
        assertTrue(this.packets.waypoints.isEmpty());
        assertEquals(3, this.factions.lookups.size());
    }

    @Test
    void kothStartAddsWaypointToLunarPlayersAndNewRegistrationsAndStopRemoves() {
        this.settings.forcedWaypoints.add(waypoint("KOTH", "&3<name> KoTH", "#00FFFF", true));
        LunarWaypointService service = this.service();
        TestPlayer first = this.addPlayer("First");
        TestPlayer second = this.addPlayer("Second");
        Location center = this.location(5, 70, 5);
        FakeLunarKoth koth = new FakeLunarKoth("Koth1", center);

        service.onKothStart(koth);

        assertEquals(1, koth.nameCalls);
        assertEquals(1, koth.centerCalls);
        assertEquals(2, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertTrue(call.add);
            assertEquals("§3Koth1 KoTH", call.waypoint.getName());
            assertEquals(center, call.waypoint.getLocation());
        }
        assertEquals(new HashSet<>(Arrays.asList(first.asPlayer(), second.asPlayer())),
            new HashSet<>(Arrays.asList(this.packets.waypoints.get(0).player,
                this.packets.waypoints.get(1).player)));

        this.packets.clear();
        TestPlayer third = this.addPlayer("Third");
        service.onPlayerRegister(third.asPlayer());
        assertEquals(1, this.packets.waypoints.size());
        assertEquals("§3Koth1 KoTH", this.packets.waypoints.get(0).waypoint.getName());
        assertEquals(third.asPlayer(), this.packets.waypoints.get(0).player);
        assertTrue(this.packets.waypoints.get(0).add);

        this.packets.clear();
        service.onKothStop(new FakeLunarKoth("Koth1", null));
        assertEquals(3, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertFalse(call.add);
        }

        this.packets.clear();
        service.onKothStop(new FakeLunarKoth("Missing", null));
        assertTrue(this.packets.waypoints.isEmpty());
    }

    @Test
    void kothHandlersIgnoreEverythingWhenKothWaypointIsNotConfigured() {
        LunarWaypointService service = this.service();
        FakeLunarKoth koth = new FakeLunarKoth("Koth1", this.location(1, 1, 1));
        this.addPlayer("Player");

        service.onKothStart(koth);
        service.onKothStop(koth);

        assertEquals(0, koth.nameCalls);
        assertEquals(0, koth.centerCalls);
        assertTrue(this.packets.waypoints.isEmpty());
    }

    @Test
    void spawnSetRemovesOldGlobalWaypointTwiceForRegisteredPlayersThenAddsNew() {
        Location oldSpawn = this.location(1, 1, 1);
        Location newSpawn = this.location(2, 2, 2);
        this.games.spawns.put(Environment.NORMAL, oldSpawn);
        this.settings.forcedWaypoints.add(waypoint("SPAWN", "&aSpawn", "#00FF00", true));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        this.packets.clear();

        this.games.spawns.put(Environment.NORMAL, newSpawn);
        service.onSpawnSet(Environment.NORMAL);

        assertEquals(3, this.packets.waypoints.size());
        assertFalse(this.packets.waypoints.get(0).add);
        assertEquals(oldSpawn, this.packets.waypoints.get(0).waypoint.getLocation());
        assertFalse(this.packets.waypoints.get(1).add);
        assertEquals(oldSpawn, this.packets.waypoints.get(1).waypoint.getLocation());
        assertTrue(this.packets.waypoints.get(2).add);
        assertEquals(newSpawn, this.packets.waypoints.get(2).waypoint.getLocation());
    }

    @Test
    void spawnSetMapsEnvironmentToWaypointTypeAndIgnoresMissingDefinition() {
        this.games.spawns.put(Environment.NETHER, this.location(1, 1, 1));
        this.games.spawns.put(Environment.THE_END, this.location(2, 2, 2));
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("NETHER_SPAWN", "&aNether", "#00FF00", true),
            waypoint("END_SPAWN", "&aEnd", "#00FF00", true)
        ));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        this.packets.clear();

        service.onSpawnSet(Environment.NORMAL);

        assertTrue(this.packets.waypoints.isEmpty());

        Location newNether = this.location(3, 3, 3);
        this.games.spawns.put(Environment.NETHER, newNether);
        service.onSpawnSet(Environment.NETHER);

        assertEquals(5, this.packets.waypoints.size());
        boolean foundNewNether = false;
        int removals = 0;
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            if(call.add && call.waypoint.getName().equals("§aNether")) {
                assertEquals(newNether, call.waypoint.getLocation());
                foundNewNether = true;
            }
            if(!call.add) removals++;
        }
        assertTrue(foundNewNether);
        assertEquals(3, removals);
    }

    @Test
    void exitSetUpdatesEndExitGlobalWaypoint() {
        Location oldExit = this.location(1, 1, 1);
        Location newExit = this.location(2, 2, 2);
        this.games.exits.put(Environment.THE_END, oldExit);
        this.settings.forcedWaypoints.add(waypoint("END_EXIT", "&fExit", "#FFFFFF", true));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        this.packets.clear();

        this.games.exits.put(Environment.THE_END, newExit);
        service.onExitSet();

        assertEquals(3, this.packets.waypoints.size());
        assertFalse(this.packets.waypoints.get(0).add);
        assertTrue(this.packets.waypoints.get(2).add);
        assertEquals("§fExit", this.packets.waypoints.get(2).waypoint.getName());
        assertEquals(newExit, this.packets.waypoints.get(2).waypoint.getLocation());
    }

    @Test
    void conquestStartAddsAllZonesAndStopRemovesThemWhenInactive() {
        this.games.conquestCenters.clear();
        for(LunarWaypointType type : Arrays.asList(LunarWaypointType.CONQUEST_RED,
            LunarWaypointType.CONQUEST_BLUE, LunarWaypointType.CONQUEST_GREEN,
            LunarWaypointType.CONQUEST_YELLOW)) {
            this.settings.forcedWaypoints.add(waypoint(type.name(), "&c" + type.name(),
                "#FF0000", true));
        }
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        assertTrue(this.packets.waypoints.isEmpty());
        this.games.conquestLookups.clear();

        for(LunarConquestZone zone : LunarConquestZone.values()) {
            this.games.conquestCenters.put(zone, this.location(zone.ordinal(), 10, 10));
        }
        service.onConquestStart();

        assertEquals(16, this.packets.waypoints.size());
        assertEquals(4, this.sentNames().size());
        this.packets.clear();
        this.games.conquestCenters.clear();
        service.onConquestStop();

        assertEquals(16, this.packets.waypoints.size());
        assertEquals(8, this.games.conquestLookups.size());
        this.packets.clear();
        service.onPlayerRegister(player.asPlayer());
        assertEquals(4, this.packets.waypoints.size());
        for(FakeLunarPackets.WaypointCall call : this.packets.waypoints) {
            assertFalse(call.add);
        }
        this.packets.clear();
        service.onPlayerRegister(player.asPlayer());
        assertTrue(this.packets.waypoints.isEmpty());
    }

    @Test
    void dtcStopStillUsesUpdateTrueAndReplacesWaypointWhenLocationAvailable() {
        this.settings.forcedWaypoints.add(waypoint("DTC", "&4DTC", "#202020", true));
        this.games.dtcLocation = null;
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        assertTrue(this.packets.waypoints.isEmpty());

        Location first = this.location(1, 10, 1);
        this.games.dtcLocation = first;
        service.onDtcStart();
        assertEquals(1, this.packets.waypoints.size());
        assertTrue(this.packets.waypoints.get(0).add);
        assertEquals("§4DTC", this.packets.waypoints.get(0).waypoint.getName());
        assertEquals(first, this.packets.waypoints.get(0).waypoint.getLocation());

        this.packets.clear();
        Location second = this.location(2, 10, 2);
        this.games.dtcLocation = second;
        service.onDtcStop();

        assertEquals(3, this.packets.waypoints.size());
        assertFalse(this.packets.waypoints.get(0).add);
        assertFalse(this.packets.waypoints.get(1).add);
        assertEquals(first, this.packets.waypoints.get(0).waypoint.getLocation());
        assertEquals(first, this.packets.waypoints.get(1).waypoint.getLocation());
        assertTrue(this.packets.waypoints.get(2).add);
        assertEquals(second, this.packets.waypoints.get(2).waypoint.getLocation());
    }

    @Test
    void dtcInactiveRemovesExistingWaypointOnStop() {
        this.settings.forcedWaypoints.add(waypoint("DTC", "&4DTC", "#202020", true));
        Location first = this.location(1, 10, 1);
        this.games.dtcLocation = first;
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        this.packets.clear();

        this.games.dtcLocation = null;
        service.onDtcStop();

        assertEquals(1, this.packets.waypoints.size());
        assertFalse(this.packets.waypoints.get(0).add);
        assertTrue(this.sentNames().isEmpty());
    }

    @Test
    void unregisterRemovesAllPlayerRowWaypointsIncludingOtherRowsAndKothWaypoints() {
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("SPAWN", "&aSpawn", "#00FF00", true),
            waypoint("FACTION_HOME", "&bHome", "#CC0000", true)
        ));
        this.games.spawns.put(Environment.NORMAL, this.location(0, 64, 0));
        LunarWaypointService service = this.service();
        TestPlayer first = this.addPlayer("First");
        TestPlayer second = this.addPlayer("Second");
        this.factions.copyFactions = true;
        FakeLunarFaction firstFaction = this.factions.create(UUID.randomUUID());
        FakeLunarFaction secondFaction = this.factions.create(UUID.randomUUID());
        Location firstHome = this.location(10, 64, 10);
        Location secondHome = this.location(20, 64, 20);
        firstFaction.home = firstHome;
        secondFaction.home = secondHome;
        firstFaction.online.add(first.asPlayer());
        secondFaction.online.add(second.asPlayer());
        this.factions.assign(first.asPlayer(), firstFaction);
        this.factions.assign(second.asPlayer(), secondFaction);
        service.onPlayerRegister(first.asPlayer());
        service.onPlayerRegister(second.asPlayer());
        this.packets.clear();

        service.onPlayerUnregister(first.asPlayer());

        List<FakeLunarPackets.WaypointCall> calls = this.callsFor(first);
        assertEquals(4, calls.size());
        Set<Location> removedHomes = new HashSet<>();
        for(FakeLunarPackets.WaypointCall call : calls) {
            assertFalse(call.add);
            if(call.waypoint.getName().equals("§bHome")) {
                removedHomes.add(call.waypoint.getLocation());
            }
        }
        assertEquals(new HashSet<>(Arrays.asList(firstHome, secondHome)), removedHomes);
        assertTrue(this.callsFor(second).isEmpty());
    }

    @Test
    void unregisterWithoutPlayerWaypointRowSkipsOtherRowsButStillClearsKothWaypoints() {
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("FACTION_HOME", "&bHome", "#CC0000", true),
            waypoint("KOTH", "&3<name> KoTH", "#00FFFF", true)
        ));
        LunarWaypointService service = this.service();
        TestPlayer first = this.addPlayer("First");
        TestPlayer second = this.addPlayer("Second");
        FakeLunarFaction faction = this.factions.create(UUID.randomUUID());
        faction.home = this.location(5, 64, 5);
        faction.online.add(second.asPlayer());
        this.factions.assign(second.asPlayer(), faction);
        service.onPlayerRegister(first.asPlayer());
        service.onPlayerRegister(second.asPlayer());
        service.onKothStart(new FakeLunarKoth("Koth1", this.location(1, 1, 1)));
        this.packets.clear();

        service.onPlayerUnregister(first.asPlayer());

        List<FakeLunarPackets.WaypointCall> firstCalls = this.callsFor(first);
        assertEquals(1, firstCalls.size());
        assertFalse(firstCalls.get(0).add);
        assertEquals("§3Koth1 KoTH", firstCalls.get(0).waypoint.getName());
        assertTrue(this.callsFor(second).isEmpty());

        this.packets.clear();
        service.onPlayerUnregister(second.asPlayer());
        assertEquals(2, this.callsFor(second).size());
    }

    @Test
    void disableClearsAllMapsAndStopsFutureRegistrations() {
        this.settings.forcedWaypoints.addAll(Arrays.asList(
            waypoint("SPAWN", "&aSpawn", "#00FF00", true),
            waypoint("KOTH", "&3<name> KoTH", "#00FFFF", true)
        ));
        this.games.spawns.put(Environment.NORMAL, this.location(0, 64, 0));
        LunarWaypointService service = this.service();
        TestPlayer player = this.addPlayer("Player");
        service.onPlayerRegister(player.asPlayer());
        service.onKothStart(new FakeLunarKoth("Koth1", this.location(1, 1, 1)));
        this.packets.clear();

        service.disable();

        service.onPlayerRegister(player.asPlayer());
        FakeLunarKoth koth = new FakeLunarKoth("Koth2", this.location(2, 2, 2));
        service.onKothStart(koth);
        service.onSpawnSet(Environment.NORMAL);

        assertTrue(this.packets.waypoints.isEmpty());
        assertEquals(0, koth.nameCalls);
        assertEquals(0, koth.centerCalls);
    }
}
