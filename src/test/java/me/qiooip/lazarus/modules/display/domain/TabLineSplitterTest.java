package me.qiooip.lazarus.modules.display.domain;

import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TabLineSplitterTest {

    @Test
    void shortLineIsEntirePrefixWithEmptySuffix() {
        TabLineSplitter.Split split = TabLineSplitter.split("§aHello", ChatColor::getLastColors);

        assertEquals("§aHello", split.getPrefix());
        assertEquals("", split.getSuffix());
    }

    @Test
    void longLineWithoutColorAtFifteenSplitsAtSixteen() {
        TabLineSplitter.Split split = TabLineSplitter.split("§a" + "123456789012345678", ChatColor::getLastColors);

        assertEquals("§a12345678901234", split.getPrefix());
        assertEquals("§a5678", split.getSuffix());
    }

    @Test
    void longLineWithColorCharAtFifteenSplitsAtFifteenAndReappliesLastColors() {
        String line = "123456789012345§cRestOfLineLongerThanSixteen";
        TabLineSplitter.Split split = TabLineSplitter.split(line, ChatColor::getLastColors);

        assertEquals("123456789012345", split.getPrefix());
        assertEquals("§cRestOfLineLong", split.getSuffix());
    }

    @Test
    void suffixKeepsLegacyLastColorsAndTruncatesToSixteen() {
        String line = "§l1234567890123§cLongSuffixLonger";
        TabLineSplitter.Split split = TabLineSplitter.split(line, ChatColor::getLastColors);

        assertEquals("§l1234567890123", split.getPrefix());
        assertEquals("§l§cLongSuffixLo", split.getSuffix());
    }

    @Test
    void compassDirectionMatchesLegacyFacesTable() {
        assertEquals("S", CompassDirection.fromYaw(0f));
        assertEquals("SW", CompassDirection.fromYaw(45f));
        assertEquals("W", CompassDirection.fromYaw(90f));
        assertEquals("NW", CompassDirection.fromYaw(135f));
        assertEquals("N", CompassDirection.fromYaw(180f));
        assertEquals("NE", CompassDirection.fromYaw(-135f));
        assertEquals("E", CompassDirection.fromYaw(-90f));
        assertEquals("SE", CompassDirection.fromYaw(-45f));
        assertEquals("S", CompassDirection.fromYaw(360f));
    }
}
