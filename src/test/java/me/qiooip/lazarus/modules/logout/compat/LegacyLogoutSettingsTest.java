package me.qiooip.lazarus.modules.logout.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyLogoutSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyLogoutSettingsTest {

    @Test
    void delayReadsLiveConfigField() {
        int old = Config.LOGOUT_DELAY;
        try {
            Config.LOGOUT_DELAY = 17;
            LegacyLogoutSettings settings = new LegacyLogoutSettings();
            assertEquals(17, settings.delay());
            Config.LOGOUT_DELAY = 42;
            assertEquals(42, settings.delay());
        } finally {
            Config.LOGOUT_DELAY = old;
        }
    }
}
