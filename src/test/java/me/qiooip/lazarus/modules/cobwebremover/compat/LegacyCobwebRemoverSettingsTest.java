package me.qiooip.lazarus.modules.cobwebremover.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCobwebRemoverSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyCobwebRemoverSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldEnabled = Config.COBWEB_REMOVER_ENABLED;
        int oldRemoveAfter = Config.COBWEB_REMOVER_REMOVE_AFTER;
        try {
            Config.COBWEB_REMOVER_ENABLED = false;
            Config.COBWEB_REMOVER_REMOVE_AFTER = 12;
            LegacyCobwebRemoverSettings settings = new LegacyCobwebRemoverSettings();
            assertFalse(settings.enabled());
            assertEquals(12, settings.removeAfterSeconds());
            Config.COBWEB_REMOVER_ENABLED = true;
            Config.COBWEB_REMOVER_REMOVE_AFTER = 34;
            assertTrue(settings.enabled());
            assertEquals(34, settings.removeAfterSeconds());
        } finally {
            Config.COBWEB_REMOVER_ENABLED = oldEnabled;
            Config.COBWEB_REMOVER_REMOVE_AFTER = oldRemoveAfter;
        }
    }
}
