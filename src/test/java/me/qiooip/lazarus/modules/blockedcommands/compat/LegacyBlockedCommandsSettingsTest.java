package me.qiooip.lazarus.modules.blockedcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBlockedCommandsSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyBlockedCommandsSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldDisableColon = Config.BLOCKED_COMMANDS_DISABLE_COLON;
        List<String> oldCommands = Config.BLOCKED_COMMANDS;

        try {
            Config.BLOCKED_COMMANDS_DISABLE_COLON = false;
            List<String> commands = Arrays.asList("/op", "/reload");
            Config.BLOCKED_COMMANDS = commands;
            LegacyBlockedCommandsSettings settings = new LegacyBlockedCommandsSettings();

            assertFalse(settings.disableColon());
            assertSame(commands, settings.blockedCommands());

            Config.BLOCKED_COMMANDS_DISABLE_COLON = true;
            Config.BLOCKED_COMMANDS = Collections.singletonList("/custom");
            assertTrue(settings.disableColon());
            assertEquals(Collections.singletonList("/custom"), settings.blockedCommands());
        } finally {
            Config.BLOCKED_COMMANDS_DISABLE_COLON = oldDisableColon;
            Config.BLOCKED_COMMANDS = oldCommands;
        }
    }
}
