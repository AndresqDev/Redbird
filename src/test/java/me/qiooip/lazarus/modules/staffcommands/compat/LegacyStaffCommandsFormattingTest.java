package me.qiooip.lazarus.modules.staffcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsFormatting;
import me.qiooip.lazarus.config.Language;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyStaffCommandsFormattingTest {

    private final LegacyStaffCommandsFormatting formatting = new LegacyStaffCommandsFormatting();

    @Test
    void delegatesParsingAndBooleanChecksToLegacyStringUtils() {
        assertEquals(30, this.formatting.parseSeconds("30"));
        assertEquals(0, this.formatting.parseSeconds("0s"));
        assertEquals(90, this.formatting.parseSeconds("1m30s"));
        assertEquals(90, this.formatting.parseSeconds("-90"));
        assertEquals(-1, this.formatting.parseSeconds("junk"));

        assertTrue(this.formatting.isInteger("10"));
        assertTrue(this.formatting.isInteger("-10"));
        assertFalse(this.formatting.isInteger("10x"));
        assertFalse(this.formatting.isInteger(""));

        assertTrue(this.formatting.isBoolean("TRUE"));
        assertTrue(this.formatting.isBoolean("false"));
        assertTrue(this.formatting.isBoolean("FaLsE"));
        assertFalse(this.formatting.isBoolean("yes"));
    }

    @Test
    void delegatesDurationWordsAndCapitalize() {
        assertEquals("0 seconds", this.formatting.formatDurationWords(0));
        assertEquals("1 minute", this.formatting.formatDurationWords(60000));
        assertEquals("Abc", this.formatting.capitalize("abc"));
        assertThrows(IndexOutOfBoundsException.class, () -> this.formatting.capitalize(""));
    }

    @Test
    void resolvesLiveWorldNamesAndTranslatesColors() {
        String oldOverworld = Language.WORLD_NAMES_OVERWORLD;
        String oldNether = Language.WORLD_NAMES_NETHER;
        String oldEnd = Language.WORLD_NAMES_THE_END;
        try {
            Language.WORLD_NAMES_OVERWORLD = "OW";
            Language.WORLD_NAMES_NETHER = "NE";
            Language.WORLD_NAMES_THE_END = "EN";
            World world = mock(World.class);
            when(world.getEnvironment()).thenReturn(Environment.NETHER);

            assertEquals("OW", this.formatting.worldName(Environment.NORMAL));
            assertEquals("NE", this.formatting.worldName(Environment.NETHER));
            assertEquals("EN", this.formatting.worldName(Environment.THE_END));
            assertEquals("NE", this.formatting.worldName(world));

            Language.WORLD_NAMES_NETHER = "CHANGED";
            assertEquals("CHANGED", this.formatting.worldName(world));
            assertEquals("\u00a7aHello", this.formatting.translate("&aHello"));
            assertEquals("plain", this.formatting.translate("plain"));
        } finally {
            Language.WORLD_NAMES_OVERWORLD = oldOverworld;
            Language.WORLD_NAMES_NETHER = oldNether;
            Language.WORLD_NAMES_THE_END = oldEnd;
        }
    }
}
