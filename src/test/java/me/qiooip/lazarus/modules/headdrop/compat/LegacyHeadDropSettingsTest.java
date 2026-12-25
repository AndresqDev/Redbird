package me.qiooip.lazarus.modules.headdrop.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyHeadDropSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyHeadDropSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        boolean oldEnabled = Config.HEAD_DROP_ENABLED;
        String oldFormat = Config.HEAD_DROP_NAME_FORMAT;
        try {
            Config.HEAD_DROP_ENABLED = true;
            Config.HEAD_DROP_NAME_FORMAT = "§b<player>'s head";
            LegacyHeadDropSettings settings = new LegacyHeadDropSettings();
            assertTrue(settings.enabled());
            assertEquals("§b<player>'s head", settings.nameFormat());

            Config.HEAD_DROP_ENABLED = false;
            Config.HEAD_DROP_NAME_FORMAT = "§cOther <player>";
            assertFalse(settings.enabled());
            assertEquals("§cOther <player>", settings.nameFormat());
        } finally {
            Config.HEAD_DROP_ENABLED = oldEnabled;
            Config.HEAD_DROP_NAME_FORMAT = oldFormat;
        }
    }
}
