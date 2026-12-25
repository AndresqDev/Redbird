package me.qiooip.lazarus.modules.chatcontrol.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyChatControlSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyChatControlSettingsTest {

    @Test
    void defaultDelayReadsLiveConfigField() {
        int old = Config.DEFAULT_CHAT_DELAY;
        try {
            Config.DEFAULT_CHAT_DELAY = 4;
            LegacyChatControlSettings settings = new LegacyChatControlSettings();
            assertEquals(4, settings.defaultDelay());
            Config.DEFAULT_CHAT_DELAY = 9;
            assertEquals(9, settings.defaultDelay());
        } finally {
            Config.DEFAULT_CHAT_DELAY = old;
        }
    }
}
