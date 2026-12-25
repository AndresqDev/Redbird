package me.qiooip.lazarus.modules.koth.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKothFormatter;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.games.Capzone;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyKothFormatterTest {

    @Test
    void delegatesDurationParsingAndIntegerChecksToLegacyStringUtils() {
        LegacyKothFormatter formatter = new LegacyKothFormatter();

        assertEquals("00:00", formatter.formatDuration(0));
        assertEquals("00:59", formatter.formatDuration(59));
        assertEquals("01:00", formatter.formatDuration(60));
        assertEquals("30:00", formatter.formatDuration(1800));
        assertEquals(0, formatter.parseSeconds("0s"));
        assertEquals(60, formatter.parseSeconds("1m"));
        assertEquals(90, formatter.parseSeconds("1m30s"));
        assertEquals(-1, formatter.parseSeconds("bad"));
        assertEquals(0, formatter.parseSeconds("0"));
        assertEquals(5, formatter.parseSeconds("-5"));
        assertTrue(formatter.isInteger("-12"));
        assertTrue(formatter.isInteger("0"));
        assertFalse(formatter.isInteger("12x"));
        assertFalse(formatter.isInteger(""));
    }

    @Test
    void formatsRunningAndStaticKothPlaceholdersThroughLegacyReplacers() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(world.getName()).thenReturn("world");
            Location center = new Location(world, 10.5D, 64.5D, 20.5D);
            Cuboid cuboid = mock(Cuboid.class);
            when(cuboid.getCenter()).thenReturn(center);
            KothData data = mock(KothData.class);
            when(data.getColoredName()).thenReturn("&6Alpha");
            when(data.getCaptime()).thenReturn(90);
            when(data.getFactionPoints()).thenReturn(20);
            when(data.getCuboid()).thenReturn(cuboid);
            Capzone capzone = mock(Capzone.class);
            when(capzone.getCapperName()).thenReturn("Player");
            when(capzone.getTimeLeft()).thenReturn("10:00");
            RunningKoth running = mock(RunningKoth.class);
            when(running.getKothData()).thenReturn(data);
            when(running.getCapzone()).thenReturn(capzone);
            LegacyKothFormatter formatter = new LegacyKothFormatter();

            assertEquals("&6Alpha|Player|10:00",
                formatter.formatRunning(running, "<koth>|<capper>|<time>"));
            assertEquals("Over|10|64|20",
                formatter.formatRunning(running, "<world>|<x>|<y>|<z>"));
            assertEquals("&6Alpha|1m 30s|20|Over|10|64|20",
                formatter.formatKoth(data, "<koth>|<captime>|<points>|<world>|<x>|<y>|<z>"));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
        }
    }
}
