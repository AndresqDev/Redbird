package me.qiooip.lazarus.modules.dragon.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDragonFormatter;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyDragonFormatterTest {

    @Test
    void delegatesIntegerCheckAndFormatsLocationsAndSpawnPlaceholders() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;
        String oldEnd = Language.WORLD_NAMES_THE_END;
        int oldHealth = Config.ENDER_DRAGON_HEALTH;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            Language.WORLD_NAMES_THE_END = "End";
            Config.ENDER_DRAGON_HEALTH = 777;
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            Location spawn = new Location(world, 10.5D, 64.25D, 20.5D, 15.0F, -30.0F);
            LegacyDragonFormatter formatter = new LegacyDragonFormatter();

            assertTrue(formatter.isInteger("12"));
            assertTrue(formatter.isInteger("-7"));
            assertTrue(formatter.isInteger("2147483647"));
            assertFalse(formatter.isInteger("1.5"));
            assertFalse(formatter.isInteger("2147483648"));
            assertFalse(formatter.isInteger(""));

            assertEquals("10, 64, 20", formatter.formatLocation(spawn));
            assertEquals("10, 64, 20 (Over)", formatter.formatLocationWithWorld(spawn));
            assertEquals("H=777 W=Over X=10 Y=64 Z=20 KEEP",
                formatter.formatSpawnPlaceholders(spawn,
                    "H=<health> W=<world> X=<x> Y=<y> Z=<z> KEEP"));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
            Language.WORLD_NAMES_THE_END = oldEnd;
            Config.ENDER_DRAGON_HEALTH = oldHealth;
        }
    }
}
