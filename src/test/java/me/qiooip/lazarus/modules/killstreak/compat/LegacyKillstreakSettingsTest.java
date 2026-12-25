package me.qiooip.lazarus.modules.killstreak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyKillstreakSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        boolean oldKitmap = Config.KITMAP_MODE_ENABLED;
        boolean oldEnabled = Config.KITMAP_KILLSTREAK_ENABLED;
        try {
            Config.KITMAP_MODE_ENABLED = true;
            Config.KITMAP_KILLSTREAK_ENABLED = false;
            LegacyKillstreakSettings settings = new LegacyKillstreakSettings();
            assertTrue(settings.kitmapEnabled());
            assertFalse(settings.killstreakEnabled());

            Config.KITMAP_MODE_ENABLED = false;
            Config.KITMAP_KILLSTREAK_ENABLED = true;
            assertFalse(settings.kitmapEnabled());
            assertTrue(settings.killstreakEnabled());
        } finally {
            Config.KITMAP_MODE_ENABLED = oldKitmap;
            Config.KITMAP_KILLSTREAK_ENABLED = oldEnabled;
        }
    }
}
