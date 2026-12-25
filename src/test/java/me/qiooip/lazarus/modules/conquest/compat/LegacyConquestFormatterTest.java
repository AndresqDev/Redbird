package me.qiooip.lazarus.modules.conquest.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyConquestFormatter;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.ZoneType;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyConquestFormatterTest {

    @Test
    void delegatesIntegerCheckAndFormatsConquestPlaceholders() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;
        int oldCap = me.qiooip.lazarus.config.Config.CONQUEST_CAP_TIME;
        int oldWin = me.qiooip.lazarus.config.Config.CONQUEST_POINTS_TO_WIN;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            me.qiooip.lazarus.config.Config.CONQUEST_CAP_TIME = 30;
            me.qiooip.lazarus.config.Config.CONQUEST_POINTS_TO_WIN = 300;
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            Location center = new Location(world, 10.5D, 64.5D, 20.5D);
            Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
            for(ZoneType type : ZoneType.values()) {
                Cuboid cuboid = mock(Cuboid.class);
                when(cuboid.getCenter()).thenReturn(center);
                cuboids.put(type, cuboid);
            }
            ConquestData data = mock(ConquestData.class);
            when(data.getCuboids()).thenReturn(cuboids);
            for(ZoneType type : ZoneType.values()) {
                when(data.getLocationString(type)).thenReturn("Over 10, 20");
            }
            LegacyConquestFormatter formatter = new LegacyConquestFormatter();

            assertTrue(formatter.isInteger("12"));
            assertTrue(formatter.isInteger("-7"));
            assertFalse(formatter.isInteger("1.5"));

            assertEquals("30|300|Over 10, 20|Over 10, 20|Over 10, 20|Over 10, 20",
                formatter.formatConquest(data,
                    "<captime>|<points>|<red_location>|<blue_location>|<green_location>|<yellow_location>"));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
            me.qiooip.lazarus.config.Config.CONQUEST_CAP_TIME = oldCap;
            me.qiooip.lazarus.config.Config.CONQUEST_POINTS_TO_WIN = oldWin;
        }
    }
}
