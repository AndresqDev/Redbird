package me.qiooip.lazarus.modules.lunarclient;

import com.lunarclient.bukkitapi.cooldown.LCCooldown;
import com.lunarclient.bukkitapi.event.LCPlayerRegisterEvent;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarWiring;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.lunarclient.LunarClientManager;
import me.qiooip.lazarus.lunarclient.cooldown.CooldownType;
import me.qiooip.lazarus.lunarclient.cooldown.LunarClientCooldown;
import me.qiooip.lazarus.lunarclient.waypoint.LunarClientWaypoint;
import me.qiooip.lazarus.lunarclient.waypoint.PlayerWaypointType;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarClientEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarColors;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarEvents;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarFactions;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarGames;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarItems;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPackets;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarPlayers;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarScheduler;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarSettings;
import me.qiooip.lazarus.modules.lunarclient.support.FakeLunarTimers;
import me.qiooip.lazarus.modules.lunarclient.support.TestBukkitServer;
import me.qiooip.lazarus.modules.lunarclient.support.TestPlayer;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LunarFacadeTest {

    private FakeLunarSettings settings;
    private FakeLunarColors colors;
    private FakeLunarItems items;
    private FakeLunarPlayers players;
    private FakeLunarFactions factions;
    private FakeLunarGames games;
    private FakeLunarPackets packets;
    private FakeLunarScheduler scheduler;
    private FakeLunarTimers timers;
    private FakeLunarEvents events;

    private LunarModule newModule() {
        this.settings = new FakeLunarSettings();
        this.colors = new FakeLunarColors();
        this.items = new FakeLunarItems();
        this.players = new FakeLunarPlayers();
        this.factions = new FakeLunarFactions();
        this.games = new FakeLunarGames();
        this.packets = new FakeLunarPackets();
        this.scheduler = new FakeLunarScheduler();
        this.timers = new FakeLunarTimers();
        this.events = new FakeLunarEvents();
        return new LunarModule(this.settings, this.colors, this.items, this.players,
            this.factions, this.games, this.packets, this.scheduler, this.timers, this.events);
    }

    @Test
    void facadeExposesComponentWrappersDelegatesEventsAndStopsAttachedModule() {
        LunarModule module = this.newModule();
        module.start();
        LunarClientManager manager = LunarClientManager.attach(module);
        TestPlayer player = new TestPlayer("Player");

        assertNotNull(manager.getCooldownManager());
        assertNotNull(manager.getWaypointManager());
        assertNotNull(manager.getTeamViewTask());
        assertFalse(manager.isOnLunarClient(player.asPlayer()));

        manager.onPlayerRegisterLC(new LCPlayerRegisterEvent(player.asPlayer()));

        assertTrue(manager.isOnLunarClient(player.asPlayer()));
        assertTrue(manager.getPlayers().contains(player.getUniqueId()));

        manager.onPlayerRegisterLC(new LCPlayerRegisterEvent(player.asPlayer()));
        assertTrue(manager.getPlayers().contains(player.getUniqueId()));

        manager.disable();

        assertTrue(manager.getPlayers().isEmpty());
        assertEquals(1, this.scheduler.tasks.get(0).cancels);
        assertNotNull(manager.getCooldownManager());
    }

    @Test
    void facadeAttachWithNonModuleApiThrowsOnDisableAndDelegatesEvents() {
        FakeLunarClientEvents api = new FakeLunarClientEvents();
        LunarClientManager manager = LunarClientManager.attach(api);
        TestPlayer player = new TestPlayer("Player");

        assertNull(manager.getCooldownManager());
        assertNull(manager.getWaypointManager());
        assertNull(manager.getTeamViewTask());
        manager.onPlayerRegisterLC(new LCPlayerRegisterEvent(player.asPlayer()));
        manager.onPlayerUnregisterLC(new com.lunarclient.bukkitapi.event.LCPlayerUnregisterEvent(player.asPlayer()));
        manager.onStaffModeToggle(mock(me.qiooip.lazarus.staffmode.event.StaffModeToggleEvent.class));

        assertEquals(Arrays.asList(player.asPlayer()), api.registered);
        assertEquals(Arrays.asList(player.asPlayer()), api.unregistered);
        assertThrows(IllegalStateException.class, manager::disable);
    }

    @Test
    void wiringIfEnabledHonorsConfigAndPluginNameAndDoesNotStartModule() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Field instance = Lazarus.class.getDeclaredField("instance");
            instance.setAccessible(true);
            Object oldInstance = instance.get(null);
            boolean oldEnabled = Config.LUNAR_CLIENT_API_ENABLED;
            try {
                Lazarus plugin = mock(Lazarus.class);
                instance.set(null, plugin);
                Plugin bukkitPlugin = mock(Plugin.class);
                when(bukkit.pluginManager().isPluginEnabled("LunarClient-API")).thenReturn(false);

                Config.LUNAR_CLIENT_API_ENABLED = false;
                assertNull(LegacyLunarWiring.createModuleIfEnabled(bukkitPlugin));

                Config.LUNAR_CLIENT_API_ENABLED = true;
                assertNull(LegacyLunarWiring.createModuleIfEnabled(bukkitPlugin));

                when(bukkit.pluginManager().isPluginEnabled("LunarClient-API")).thenReturn(true);
                LunarModule module = LegacyLunarWiring.createModuleIfEnabled(plugin);
                assertNotNull(module);
                assertEquals("lunarclient", module.name());
                assertTrue(bukkit.listeners().isEmpty());
            } finally {
                Config.LUNAR_CLIENT_API_ENABLED = oldEnabled;
                instance.set(null, oldInstance);
            }
        }
    }

    @Test
    void legacyFacadeNoArgAutoWiresAndStartsModule() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Field instance = Lazarus.class.getDeclaredField("instance");
            instance.setAccessible(true);
            Object oldInstance = instance.get(null);
            boolean oldCooldowns = Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED;
            boolean oldWaypoints = Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED;
            boolean oldTeamView = Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED;
            List<String> oldMods = Config.LUNAR_CLIENT_FORCE_DISABLED_MODS;
            try {
                YamlConfiguration yaml = new YamlConfiguration();
                yaml.loadFromString("SERVER_RULES: {}\n");
                ConfigFile config = mock(ConfigFile.class);
                when(config.getSection("SERVER_RULES")).thenReturn(yaml.getConfigurationSection("SERVER_RULES"));
                Lazarus plugin = mock(Lazarus.class);
                when(plugin.getConfig()).thenReturn(config);
                instance.set(null, plugin);
                Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED = false;
                Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED = false;
                Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED = false;
                Config.LUNAR_CLIENT_FORCE_DISABLED_MODS = new java.util.ArrayList<>();

                LunarClientManager manager = new LunarClientManager();

                assertNull(manager.getCooldownManager());
                assertNull(manager.getWaypointManager());
                assertNull(manager.getTeamViewTask());
                assertEquals(1, bukkit.listeners().size());
                manager.disable();
                assertTrue(manager.getPlayers().isEmpty());
            } finally {
                Config.LUNAR_CLIENT_API_COOLDOWNS_ENABLED = oldCooldowns;
                Config.LUNAR_CLIENT_API_FORCED_WAYPOINTS_ENABLED = oldWaypoints;
                Config.LUNAR_CLIENT_API_TEAM_VIEW_ENABLED = oldTeamView;
                Config.LUNAR_CLIENT_FORCE_DISABLED_MODS = oldMods;
                instance.set(null, oldInstance);
            }
        }
    }

    @Test
    void legacyPublicModelsKeepTheirFrozenSurface() {
        assertEquals(Arrays.asList("APPLE", "COMBAT_TAG", "ENDERPEARL", "HOME", "LOGOUT", "STUCK"),
            Arrays.asList(Arrays.stream(CooldownType.values()).map(Enum::name).toArray(String[]::new)));
        assertEquals(13, PlayerWaypointType.values().length);
        assertEquals(me.qiooip.lazarus.games.conquest.ZoneType.RED,
            PlayerWaypointType.CONQUEST_RED.getConquestZone());
        assertEquals(me.qiooip.lazarus.games.conquest.ZoneType.YELLOW,
            PlayerWaypointType.CONQUEST_YELLOW.getConquestZone());
        assertNull(PlayerWaypointType.SPAWN.getConquestZone());

        LunarClientWaypoint waypoint = new LunarClientWaypoint();
        waypoint.setName("&aSpawn");
        waypoint.setRgbColor("#00FF00");
        waypoint.setForced(true);
        assertEquals("&aSpawn", waypoint.getName());
        assertEquals(java.awt.Color.decode("#00FF00").getRGB(), waypoint.getRgbColor());
        assertTrue(waypoint.isForced());
        assertThrows(NumberFormatException.class, () -> waypoint.setRgbColor("bad"));

        LunarClientCooldown cooldown = new LunarClientCooldown();
        cooldown.setName("Apple");
        cooldown.setMaterial(Material.GOLDEN_APPLE);
        assertEquals("Apple", cooldown.getName());
        assertEquals(Material.GOLDEN_APPLE, cooldown.getMaterial());
        LCCooldown active = cooldown.createCooldown(5);
        assertEquals("Apple", active.getName());
        assertEquals(5000L, active.getMillis());
        LCCooldown clear = cooldown.clearCooldown();
        assertEquals(1000L, clear.getMillis());
    }
}
