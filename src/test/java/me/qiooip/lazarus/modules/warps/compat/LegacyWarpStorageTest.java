package me.qiooip.lazarus.modules.warps.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyWarpStorage;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.warps.api.WarpEntry;
import me.qiooip.lazarus.modules.warps.support.TestBukkitServer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyWarpStorageTest {

    @Test
    void loadReturnsEmptyWhenSectionMissingAndSavesCreatingSection() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile utilities = mock(ConfigFile.class);
            when(plugin.getUtilitiesFile()).thenReturn(utilities);
            when(utilities.getSection("WARPS")).thenReturn(null);
            field.set(null, plugin);
            LegacyWarpStorage storage = new LegacyWarpStorage();

            assertEquals(0, storage.load().size());

            ConfigurationSection section = mock(ConfigurationSection.class);
            when(utilities.createSection("WARPS")).thenReturn(section);
            Map<String, Location> warps = new LinkedHashMap<>();
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            Location spawn = new Location(world, 1.12345D, 64.0D, 2.5678D, 90.556F, -45.444F);
            warps.put("Spawn", spawn);
            warps.put("Empty", null);

            storage.save(warps);

            verify(section).set("Spawn", "world|1.123|64.0|2.568|90.56|-45.44");
            verify(section).set("Empty", null);
            verify(utilities).save();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void loadReadsSectionKeysInOrderWithLegacyLocationParsing() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile utilities = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(server.server().getWorld("world")).thenReturn(world);
            when(plugin.getUtilitiesFile()).thenReturn(utilities);
            when(utilities.getSection("WARPS")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(Arrays.asList("Spawn", "Bad", "Null")));
            when(section.getString("Spawn")).thenReturn("world|10.5|64.0|20.5|90.0|-45.0");
            when(section.getString("Bad")).thenReturn("missing_world|1|2|3|0|0");
            when(section.getString("Null")).thenReturn(null);
            field.set(null, plugin);

            List<WarpEntry> entries = new LegacyWarpStorage().load();

            assertEquals(3, entries.size());
            assertEquals("Spawn", entries.get(0).getName());
            assertSame(world, entries.get(0).getLocation().getWorld());
            assertEquals(10.5D, entries.get(0).getLocation().getX());
            assertEquals(64.0D, entries.get(0).getLocation().getY());
            assertEquals(20.5D, entries.get(0).getLocation().getZ());
            assertEquals(90.0F, entries.get(0).getLocation().getYaw());
            assertEquals(-45.0F, entries.get(0).getLocation().getPitch());
            assertEquals("Bad", entries.get(1).getName());
            assertNull(entries.get(1).getLocation());
            assertEquals("Null", entries.get(2).getName());
            assertNull(entries.get(2).getLocation());
        } finally {
            field.set(null, old);
        }
    }
}
