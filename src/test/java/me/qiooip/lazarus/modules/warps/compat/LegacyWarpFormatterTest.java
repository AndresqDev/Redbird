package me.qiooip.lazarus.modules.warps.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyWarpFormatter;
import me.qiooip.lazarus.config.Language;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyWarpFormatterTest {

    @Test
    void capitalizeAndFormatWorldUseLegacyStringUtilsAndLiveLanguageNames() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;
        String oldNether = Language.WORLD_NAMES_NETHER;
        String oldEnd = Language.WORLD_NAMES_THE_END;

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            Language.WORLD_NAMES_NETHER = "NetherX";
            Language.WORLD_NAMES_THE_END = "EndX";
            LegacyWarpFormatter formatter = new LegacyWarpFormatter();

            assertEquals("Spawn", formatter.capitalize("spawn"));
            assertEquals("A", formatter.capitalize("a"));
            assertEquals("FFA", formatter.capitalize("FFA"));
            assertThrows(StringIndexOutOfBoundsException.class, () -> formatter.capitalize(""));

            World normal = mock(World.class);
            when(normal.getEnvironment()).thenReturn(World.Environment.NORMAL);
            World nether = mock(World.class);
            when(nether.getEnvironment()).thenReturn(World.Environment.NETHER);
            World end = mock(World.class);
            when(end.getEnvironment()).thenReturn(World.Environment.THE_END);
            assertEquals("Over", formatter.formatWorld(normal));
            assertEquals("NetherX", formatter.formatWorld(nether));
            assertEquals("EndX", formatter.formatWorld(end));

            Language.WORLD_NAMES_OVERWORLD = "Changed";
            assertEquals("Changed", formatter.formatWorld(normal));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
            Language.WORLD_NAMES_NETHER = oldNether;
            Language.WORLD_NAMES_THE_END = oldEnd;
        }
    }
}
