package me.qiooip.lazarus.modules.king.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKingSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyKingSettingsTest {

    @Test
    void settingsReadLiveConfigField() {
        boolean oldDeny = Config.KILL_THE_KING_DENY_ITEM_DROP;

        try {
            Config.KILL_THE_KING_DENY_ITEM_DROP = false;
            LegacyKingSettings settings = new LegacyKingSettings();

            assertFalse(settings.denyItemDrop());

            Config.KILL_THE_KING_DENY_ITEM_DROP = true;

            assertTrue(settings.denyItemDrop());
        } finally {
            Config.KILL_THE_KING_DENY_ITEM_DROP = oldDeny;
        }
    }
}
