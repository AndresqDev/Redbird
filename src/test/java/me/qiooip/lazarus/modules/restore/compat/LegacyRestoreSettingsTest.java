package me.qiooip.lazarus.modules.restore.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRestoreSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyRestoreSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldEnabled = Config.INVENTORY_RESTORE_ENABLED;
        int oldCache = Config.INVENTORY_RESTORE_FILE_CACHE;

        try {
            Config.INVENTORY_RESTORE_ENABLED = false;
            Config.INVENTORY_RESTORE_FILE_CACHE = 12;
            LegacyRestoreSettings settings = new LegacyRestoreSettings();

            assertFalse(settings.enabled());
            assertEquals(12, settings.fileCacheHours());

            Config.INVENTORY_RESTORE_ENABLED = true;
            Config.INVENTORY_RESTORE_FILE_CACHE = 72;

            assertTrue(settings.enabled());
            assertEquals(72, settings.fileCacheHours());
        } finally {
            Config.INVENTORY_RESTORE_ENABLED = oldEnabled;
            Config.INVENTORY_RESTORE_FILE_CACHE = oldCache;
        }
    }
}
