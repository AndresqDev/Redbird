package me.qiooip.lazarus.modules.deathsign.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyDeathSignSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        boolean oldEnabled = Config.DEATH_SIGN_ENABLED;
        String oldName = Config.DEATH_SIGN_NAME;
        List<String> oldLore = Config.DEATH_SIGN_LORE;
        try {
            Config.DEATH_SIGN_ENABLED = true;
            Config.DEATH_SIGN_NAME = "§6Sign";
            Config.DEATH_SIGN_LORE = new ArrayList<>(Arrays.asList("a", "killed", "c", "d"));
            LegacyDeathSignSettings settings = new LegacyDeathSignSettings();
            assertTrue(settings.enabled());
            assertEquals("§6Sign", settings.name());
            assertEquals(Arrays.asList("a", "killed", "c", "d"), settings.lore());

            Config.DEATH_SIGN_ENABLED = false;
            Config.DEATH_SIGN_NAME = "§cOther";
            Config.DEATH_SIGN_LORE = new ArrayList<>(Arrays.asList("x", "y"));
            assertFalse(settings.enabled());
            assertEquals("§cOther", settings.name());
            assertEquals(Arrays.asList("x", "y"), settings.lore());
        } finally {
            Config.DEATH_SIGN_ENABLED = oldEnabled;
            Config.DEATH_SIGN_NAME = oldName;
            Config.DEATH_SIGN_LORE = oldLore;
        }
    }
}
