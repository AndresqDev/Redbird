package me.qiooip.lazarus.modules.foundore.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFoundOreSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyFoundOreSettingsTest {

    @Test
    void settingsReadLiveConfigAndUseLegacyRelatives() {
        boolean old = Config.FOUND_ORE_ENABLED;
        try {
            Config.FOUND_ORE_ENABLED = false;
            LegacyFoundOreSettings settings = new LegacyFoundOreSettings();
            assertFalse(settings.enabled());
            assertSame(ItemUtils.BLOCK_RELATIVES, settings.blockRelatives());
            Config.FOUND_ORE_ENABLED = true;
            assertTrue(settings.enabled());
        } finally {
            Config.FOUND_ORE_ENABLED = old;
        }
    }
}
