package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsFormatter;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.topcommands.support.TestWorld;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyTopCommandsFormatterTest {

    @Test
    void joinsArraysFromStartAndTranslatesDelimiter() {
        LegacyTopCommandsFormatter formatter = new LegacyTopCommandsFormatter();
        assertEquals("b-c", formatter.joinArray(new String[] {"a", "b", "c"}, "-", 2));
        assertEquals("a-b-c", formatter.joinArray(new String[] {"a", "b", "c"}, "-", 1));
        assertEquals("", formatter.joinArray(new String[] {"a"}, "-", 2));
        assertEquals("a§4b", formatter.joinArray(new String[] {"a", "b"}, "&4", 1));
    }

    @Test
    void recognizesIntegersLikeLegacyStringUtils() {
        LegacyTopCommandsFormatter formatter = new LegacyTopCommandsFormatter();
        assertTrue(formatter.isInteger("0"));
        assertTrue(formatter.isInteger("-2147483648"));
        assertTrue(formatter.isInteger("2147483647"));
        assertTrue(formatter.isInteger("+5"));
        assertFalse(formatter.isInteger("2147483648"));
        assertFalse(formatter.isInteger("1.0"));
        assertFalse(formatter.isInteger("abc"));
        assertFalse(formatter.isInteger(""));
        assertFalse(formatter.isInteger(null));
    }

    @Test
    void formatsWorldNamesAndBlockLocations() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;
        String oldNether = Language.WORLD_NAMES_NETHER;
        String oldEnd = Language.WORLD_NAMES_THE_END;
        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            Language.WORLD_NAMES_NETHER = "Net";
            Language.WORLD_NAMES_THE_END = "End";
            LegacyTopCommandsFormatter formatter = new LegacyTopCommandsFormatter();
            World normal = new TestWorld("world", World.Environment.NORMAL).asWorld();
            World nether = new TestWorld("world_nether", World.Environment.NETHER).asWorld();
            World end = new TestWorld("world_the_end", World.Environment.THE_END).asWorld();

            assertEquals("Over", formatter.worldName(new Location(normal, 1.0D, 2.0D, 3.0D)));
            assertEquals("Net", formatter.worldName(new Location(nether, 1.0D, 2.0D, 3.0D)));
            assertEquals("End", formatter.worldName(new Location(end, 1.0D, 2.0D, 3.0D)));

            Location location = new Location(normal, 10.7D, 64.0D, -20.2D);
            assertEquals("10, 64, -21", formatter.locationName(location));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
            Language.WORLD_NAMES_NETHER = oldNether;
            Language.WORLD_NAMES_THE_END = oldEnd;
        }
    }
}
