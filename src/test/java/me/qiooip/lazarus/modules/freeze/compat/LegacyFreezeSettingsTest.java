package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LegacyFreezeSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldInterval = Config.FREEZE_MESSAGE_INTERVAL;
        List<String> oldCommands = Config.FREEZE_DISABLED_COMMANDS;

        try {
            Config.FREEZE_MESSAGE_INTERVAL = 7;
            List<String> commands = Arrays.asList("/f home", "/logout");
            Config.FREEZE_DISABLED_COMMANDS = commands;
            LegacyFreezeSettings settings = new LegacyFreezeSettings();

            assertEquals(7, settings.messageInterval());
            assertSame(commands, settings.disabledCommands());

            Config.FREEZE_MESSAGE_INTERVAL = 3;
            Config.FREEZE_DISABLED_COMMANDS = Collections.singletonList("/tp");
            assertEquals(3, settings.messageInterval());
            assertEquals(Collections.singletonList("/tp"), settings.disabledCommands());
        } finally {
            Config.FREEZE_MESSAGE_INTERVAL = oldInterval;
            Config.FREEZE_DISABLED_COMMANDS = oldCommands;
        }
    }
}
