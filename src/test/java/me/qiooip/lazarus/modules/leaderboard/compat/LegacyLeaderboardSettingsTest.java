package me.qiooip.lazarus.modules.leaderboard.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyLeaderboardSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyLeaderboardSettingsTest {

    @Test
    void kitmapModeReadsLiveConfigField() {
        boolean old = Config.KITMAP_MODE_ENABLED;

        try {
            LegacyLeaderboardSettings settings = new LegacyLeaderboardSettings();
            Config.KITMAP_MODE_ENABLED = false;
            assertFalse(settings.kitmapModeEnabled());
            Config.KITMAP_MODE_ENABLED = true;
            assertTrue(settings.kitmapModeEnabled());
        } finally {
            Config.KITMAP_MODE_ENABLED = old;
        }
    }
}
