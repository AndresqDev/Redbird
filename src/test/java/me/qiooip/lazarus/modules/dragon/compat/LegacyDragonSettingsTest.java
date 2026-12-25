package me.qiooip.lazarus.modules.dragon.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDragonSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDragonSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        String oldName = Config.ENDER_DRAGON_NAME;
        int oldHealth = Config.ENDER_DRAGON_HEALTH;

        try {
            Config.ENDER_DRAGON_NAME = "&5&lEnder dragon";
            Config.ENDER_DRAGON_HEALTH = 600;
            LegacyDragonSettings settings = new LegacyDragonSettings();

            assertEquals("&5&lEnder dragon", settings.name());
            assertEquals(600, settings.health());

            Config.ENDER_DRAGON_NAME = "Changed";
            Config.ENDER_DRAGON_HEALTH = 1234;
            assertEquals("Changed", settings.name());
            assertEquals(1234, settings.health());
        } finally {
            Config.ENDER_DRAGON_NAME = oldName;
            Config.ENDER_DRAGON_HEALTH = oldHealth;
        }
    }
}
