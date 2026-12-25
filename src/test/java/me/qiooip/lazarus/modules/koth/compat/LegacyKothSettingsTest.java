package me.qiooip.lazarus.modules.koth.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKothSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyKothSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldDefaultCap = Config.KOTH_DEFAULT_CAP_TIME;
        int oldCapping = Config.KOTH_CAPPING_MESSAGE_INTERVAL;
        int oldNobody = Config.KOTH_NOBODY_CAPPING_MESSAGE_INTERVAL;
        long oldAntiSpam = Config.KOTH_ANTI_SPAM_MESSAGE_DELAY;
        int oldMax = Config.KOTH_MAX_RUNNING_KOTHS_AT_THE_SAME_TIME;
        int oldPoints = Config.FACTION_TOP_KOTH_CAP;
        boolean oldSignEnabled = Config.KOTH_CAPPED_SIGN_ENABLED;
        String oldSignName = Config.KOTH_CAPPED_SIGN_NAME;
        List<String> oldSignLore = Config.KOTH_CAPPED_SIGN_LORE;

        try {
            Config.KOTH_DEFAULT_CAP_TIME = 120;
            Config.KOTH_CAPPING_MESSAGE_INTERVAL = 15;
            Config.KOTH_NOBODY_CAPPING_MESSAGE_INTERVAL = 30;
            Config.KOTH_ANTI_SPAM_MESSAGE_DELAY = 4500L;
            Config.KOTH_MAX_RUNNING_KOTHS_AT_THE_SAME_TIME = 4;
            Config.FACTION_TOP_KOTH_CAP = 25;
            Config.KOTH_CAPPED_SIGN_ENABLED = false;
            Config.KOTH_CAPPED_SIGN_NAME = "&6Sign";
            Config.KOTH_CAPPED_SIGN_LORE = Arrays.asList("a", "b");
            LegacyKothSettings settings = new LegacyKothSettings();

            assertEquals(120, settings.defaultCapTime());
            assertEquals(15, settings.cappingMessageInterval());
            assertEquals(30, settings.nobodyCappingMessageInterval());
            assertEquals(4500L, settings.antiSpamMessageDelayMillis());
            assertEquals(4, settings.maxRunningKothsAtSameTime());
            assertEquals(25, settings.factionTopKothCap());
            assertFalse(settings.cappedSignEnabled());
            assertEquals("&6Sign", settings.cappedSignName());
            assertSame(Config.KOTH_CAPPED_SIGN_LORE, settings.cappedSignLore());

            Config.KOTH_DEFAULT_CAP_TIME = 900;
            Config.KOTH_CAPPING_MESSAGE_INTERVAL = 45;
            Config.KOTH_NOBODY_CAPPING_MESSAGE_INTERVAL = 90;
            Config.KOTH_ANTI_SPAM_MESSAGE_DELAY = 0L;
            Config.KOTH_MAX_RUNNING_KOTHS_AT_THE_SAME_TIME = 1;
            Config.FACTION_TOP_KOTH_CAP = 10;
            Config.KOTH_CAPPED_SIGN_ENABLED = true;
            Config.KOTH_CAPPED_SIGN_NAME = "Changed";
            Config.KOTH_CAPPED_SIGN_LORE = Arrays.asList("x", "y", "z");

            assertEquals(900, settings.defaultCapTime());
            assertEquals(45, settings.cappingMessageInterval());
            assertEquals(90, settings.nobodyCappingMessageInterval());
            assertEquals(0L, settings.antiSpamMessageDelayMillis());
            assertEquals(1, settings.maxRunningKothsAtSameTime());
            assertEquals(10, settings.factionTopKothCap());
            assertTrue(settings.cappedSignEnabled());
            assertEquals("Changed", settings.cappedSignName());
            assertSame(Config.KOTH_CAPPED_SIGN_LORE, settings.cappedSignLore());
        } finally {
            Config.KOTH_DEFAULT_CAP_TIME = oldDefaultCap;
            Config.KOTH_CAPPING_MESSAGE_INTERVAL = oldCapping;
            Config.KOTH_NOBODY_CAPPING_MESSAGE_INTERVAL = oldNobody;
            Config.KOTH_ANTI_SPAM_MESSAGE_DELAY = oldAntiSpam;
            Config.KOTH_MAX_RUNNING_KOTHS_AT_THE_SAME_TIME = oldMax;
            Config.FACTION_TOP_KOTH_CAP = oldPoints;
            Config.KOTH_CAPPED_SIGN_ENABLED = oldSignEnabled;
            Config.KOTH_CAPPED_SIGN_NAME = oldSignName;
            Config.KOTH_CAPPED_SIGN_LORE = oldSignLore;
        }
    }
}
