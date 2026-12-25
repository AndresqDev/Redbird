package me.qiooip.lazarus.modules.conquest.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyConquestSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyConquestSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldCap = Config.CONQUEST_CAP_TIME;
        int oldPerCap = Config.CONQUEST_POINTS_PER_CAP;
        int oldPenalty = Config.CONQUEST_DEATH_PENALTY;
        int oldWin = Config.CONQUEST_POINTS_TO_WIN;
        boolean oldNegative = Config.CONQUEST_ALLOW_NEGATIVE_POINTS;
        int oldFactionTop = Config.FACTION_TOP_CONQUEST_CAP;
        boolean oldSignEnabled = Config.CONQUEST_CAPPED_SIGN_ENABLED;
        String oldSignName = Config.CONQUEST_CAPPED_SIGN_NAME;
        List<String> oldSignLore = Config.CONQUEST_CAPPED_SIGN_LORE;

        try {
            Config.CONQUEST_CAP_TIME = 45;
            Config.CONQUEST_POINTS_PER_CAP = 2;
            Config.CONQUEST_DEATH_PENALTY = 15;
            Config.CONQUEST_POINTS_TO_WIN = 120;
            Config.CONQUEST_ALLOW_NEGATIVE_POINTS = true;
            Config.FACTION_TOP_CONQUEST_CAP = 80;
            Config.CONQUEST_CAPPED_SIGN_ENABLED = false;
            Config.CONQUEST_CAPPED_SIGN_NAME = "&5Sign";
            Config.CONQUEST_CAPPED_SIGN_LORE = Arrays.asList("a", "b");
            LegacyConquestSettings settings = new LegacyConquestSettings();

            assertEquals(45, settings.capTime());
            assertEquals(2, settings.pointsPerCap());
            assertEquals(15, settings.deathPenalty());
            assertEquals(120, settings.pointsToWin());
            assertTrue(settings.allowNegativePoints());
            assertEquals(80, settings.factionTopConquestCap());
            assertFalse(settings.cappedSignEnabled());
            assertEquals("&5Sign", settings.cappedSignName());
            assertSame(Config.CONQUEST_CAPPED_SIGN_LORE, settings.cappedSignLore());

            Config.CONQUEST_CAP_TIME = 30;
            Config.CONQUEST_POINTS_PER_CAP = 3;
            Config.CONQUEST_DEATH_PENALTY = 25;
            Config.CONQUEST_POINTS_TO_WIN = 300;
            Config.CONQUEST_ALLOW_NEGATIVE_POINTS = false;
            Config.FACTION_TOP_CONQUEST_CAP = 100;
            Config.CONQUEST_CAPPED_SIGN_ENABLED = true;
            Config.CONQUEST_CAPPED_SIGN_NAME = "Changed";
            Config.CONQUEST_CAPPED_SIGN_LORE = Arrays.asList("x", "y", "z");

            assertEquals(30, settings.capTime());
            assertEquals(3, settings.pointsPerCap());
            assertEquals(25, settings.deathPenalty());
            assertEquals(300, settings.pointsToWin());
            assertFalse(settings.allowNegativePoints());
            assertEquals(100, settings.factionTopConquestCap());
            assertTrue(settings.cappedSignEnabled());
            assertEquals("Changed", settings.cappedSignName());
            assertSame(Config.CONQUEST_CAPPED_SIGN_LORE, settings.cappedSignLore());
        } finally {
            Config.CONQUEST_CAP_TIME = oldCap;
            Config.CONQUEST_POINTS_PER_CAP = oldPerCap;
            Config.CONQUEST_DEATH_PENALTY = oldPenalty;
            Config.CONQUEST_POINTS_TO_WIN = oldWin;
            Config.CONQUEST_ALLOW_NEGATIVE_POINTS = oldNegative;
            Config.FACTION_TOP_CONQUEST_CAP = oldFactionTop;
            Config.CONQUEST_CAPPED_SIGN_ENABLED = oldSignEnabled;
            Config.CONQUEST_CAPPED_SIGN_NAME = oldSignName;
            Config.CONQUEST_CAPPED_SIGN_LORE = oldSignLore;
        }
    }
}
