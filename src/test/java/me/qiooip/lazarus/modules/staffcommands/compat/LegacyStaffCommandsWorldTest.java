package me.qiooip.lazarus.modules.staffcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsWorld;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.handlers.event.ExitSetEvent;
import me.qiooip.lazarus.handlers.event.SpawnSetEvent;
import me.qiooip.lazarus.modules.staffcommands.support.TestStaffCommandsBukkitServer;
import me.qiooip.lazarus.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyStaffCommandsWorldTest {

    @Test
    void readsAndWritesLiveWorldExitAndSpawnMaps() {
        Map<Environment, Location> oldExits = Config.WORLD_EXITS;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        try {
            Map<Environment, Location> exits = new EnumMap<>(Environment.class);
            Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
            Config.WORLD_EXITS = exits;
            Config.WORLD_SPAWNS = spawns;
            World world = mock(World.class);
            Location exit = new Location(world, 1, 2, 3);
            Location spawn = new Location(world, 4, 5, 6);
            LegacyStaffCommandsWorld adapter = new LegacyStaffCommandsWorld();

            assertNull(adapter.worldExit(Environment.NETHER));
            adapter.setWorldExit(Environment.NETHER, exit);
            assertSame(exit, exits.get(Environment.NETHER));
            assertSame(exit, adapter.worldExit(Environment.NETHER));

            adapter.setWorldSpawn(Environment.NORMAL, spawn);
            assertSame(spawn, spawns.get(Environment.NORMAL));
            assertNull(spawns.get(Environment.NETHER));
        } finally {
            Config.WORLD_EXITS = oldExits;
            Config.WORLD_SPAWNS = oldSpawns;
        }
    }

    @Test
    void firesLegacyExitAndSpawnEventsWithExactFields() {
        try(TestStaffCommandsBukkitServer handle = TestStaffCommandsBukkitServer.install()) {
            World world = mock(World.class);
            Player player = mock(Player.class);
            Location location = new Location(world, 10, 20, 30);
            LegacyStaffCommandsWorld adapter = new LegacyStaffCommandsWorld();

            adapter.fireExitSet(player, Environment.NETHER, location);
            assertEquals(1, handle.events.size());
            assertTrue(handle.events.get(0) instanceof ExitSetEvent);
            ExitSetEvent exitEvent = (ExitSetEvent) handle.events.get(0);
            assertSame(player, exitEvent.getPlayer());
            assertEquals(Environment.NETHER, exitEvent.getEnvironment());
            assertSame(location, exitEvent.getLocation());

            adapter.fireSpawnSet(player, Environment.THE_END, location);
            assertEquals(2, handle.events.size());
            assertTrue(handle.events.get(1) instanceof SpawnSetEvent);
            SpawnSetEvent spawnEvent = (SpawnSetEvent) handle.events.get(1);
            assertSame(player, spawnEvent.getPlayer());
            assertEquals(Environment.THE_END, spawnEvent.getEnvironment());
            assertSame(location, spawnEvent.getLocation());
        }
    }

    @Test
    void persistsUtilitiesEntriesThroughLegacyPluginFile() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile file = mock(ConfigFile.class);
            when(plugin.getUtilitiesFile()).thenReturn(file);
            field.set(null, plugin);
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            Location location = new Location(world, 1.25D, 2.5D, 3.75D, 90.0F, 45.0F);
            String serialized = LocationUtils.locationToString(location);
            LegacyStaffCommandsWorld adapter = new LegacyStaffCommandsWorld();

            adapter.saveExit("NETHER", location);
            verify(file).set("NETHER_EXIT", serialized);
            verify(file).save();

            adapter.saveSpawn("WORLD", location);
            verify(file).set("WORLD_SPAWN", serialized);
            verify(plugin, times(4)).getUtilitiesFile();
            verify(file, times(2)).save();
            assertEquals("world|1.25|2.5|3.75|90.0|45.0", serialized);
        } finally {
            field.set(null, old);
        }
    }
}
