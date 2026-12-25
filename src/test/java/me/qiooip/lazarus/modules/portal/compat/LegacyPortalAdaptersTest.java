package me.qiooip.lazarus.modules.portal.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyPortalClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyPortalSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.factions.type.WildernessFaction;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyPortalAdaptersTest {

    @Test
    void settingsReadLiveConfigAndSpawnExitMaps() {
        boolean oldEnabled = Config.NETHER_PORTAL_TRANSLATION_ENABLED;
        int oldValue = Config.NETHER_PORTAL_TRANSLATION_VALUE;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        Map<Environment, Location> oldExits = Config.WORLD_EXITS;
        try {
            Config.NETHER_PORTAL_TRANSLATION_ENABLED = false;
            Config.NETHER_PORTAL_TRANSLATION_VALUE = 5;
            Location netherSpawn = new Location(mock(World.class), 1, 2, 3);
            Location endSpawn = new Location(mock(World.class), 4, 5, 6);
            Location netherExit = new Location(mock(World.class), 7, 8, 9);
            Location endExit = new Location(mock(World.class), 10, 11, 12);
            Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
            Map<Environment, Location> exits = new EnumMap<>(Environment.class);
            spawns.put(Environment.NETHER, netherSpawn);
            spawns.put(Environment.THE_END, endSpawn);
            exits.put(Environment.NETHER, netherExit);
            exits.put(Environment.THE_END, endExit);
            Config.WORLD_SPAWNS = spawns;
            Config.WORLD_EXITS = exits;
            LegacyPortalSettings settings = new LegacyPortalSettings();

            assertFalse(settings.netherTranslationEnabled());
            assertEquals(5, settings.netherTranslationValue());
            assertSame(netherSpawn, settings.netherSpawn());
            assertSame(endSpawn, settings.endSpawn());
            assertSame(netherExit, settings.netherExit());
            assertSame(endExit, settings.endExit());
            Config.NETHER_PORTAL_TRANSLATION_ENABLED = true;
            assertTrue(settings.netherTranslationEnabled());
        } finally {
            Config.NETHER_PORTAL_TRANSLATION_ENABLED = oldEnabled;
            Config.NETHER_PORTAL_TRANSLATION_VALUE = oldValue;
            Config.WORLD_SPAWNS = oldSpawns;
            Config.WORLD_EXITS = oldExits;
        }
    }

    @Test
    void claimsCheckSpawnFactionAtLocation() throws Exception {
        Field field = ClaimManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ClaimManager manager = mock(ClaimManager.class);
            Location location = new Location(mock(World.class), 1, 2, 3);
            Faction spawn = mock(SpawnFaction.class);
            Faction wilderness = mock(WildernessFaction.class);
            when(manager.getFactionAt(location)).thenReturn(spawn, wilderness);
            field.set(null, manager);
            LegacyPortalClaims claims = new LegacyPortalClaims();

            assertTrue(claims.isSpawnClaim(location));
            assertFalse(claims.isSpawnClaim(location));
        } finally {
            field.set(null, old);
        }
    }
}
