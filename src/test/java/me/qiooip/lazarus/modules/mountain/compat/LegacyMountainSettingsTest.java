package me.qiooip.lazarus.modules.mountain.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMountainSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyMountainSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldRespawn = Config.MOUNTAIN_RESPAWN_INTERVAL;
        int oldMessage = Config.MOUNTAIN_MESSAGE_INTERVAL;

        try {
            Config.MOUNTAIN_RESPAWN_INTERVAL = 120;
            Config.MOUNTAIN_MESSAGE_INTERVAL = 15;
            LegacyMountainSettings settings = new LegacyMountainSettings();

            assertEquals(120, settings.respawnIntervalSeconds());
            assertEquals(15, settings.messageIntervalSeconds());

            Config.MOUNTAIN_RESPAWN_INTERVAL = 1800;
            Config.MOUNTAIN_MESSAGE_INTERVAL = 300;

            assertEquals(1800, settings.respawnIntervalSeconds());
            assertEquals(300, settings.messageIntervalSeconds());
        } finally {
            Config.MOUNTAIN_RESPAWN_INTERVAL = oldRespawn;
            Config.MOUNTAIN_MESSAGE_INTERVAL = oldMessage;
        }
    }
}
