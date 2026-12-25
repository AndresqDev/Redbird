package me.qiooip.lazarus.modules.bottle.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBottleSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyBottleSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        String oldName = Config.BOTTLE_NAME;
        List<String> oldLore = Config.BOTTLE_LORE;
        boolean oldDrop = Config.BOTTLE_DROP_ON_DEATH;
        try {
            List<String> lore = Arrays.asList("l1", "l2");
            Config.BOTTLE_NAME = "Live";
            Config.BOTTLE_LORE = lore;
            Config.BOTTLE_DROP_ON_DEATH = false;
            LegacyBottleSettings settings = new LegacyBottleSettings();
            assertEquals("Live", settings.name());
            assertSame(lore, settings.lore());
            assertFalse(settings.dropOnDeath());
            Config.BOTTLE_NAME = "Changed";
            Config.BOTTLE_DROP_ON_DEATH = true;
            assertEquals("Changed", settings.name());
            assertTrue(settings.dropOnDeath());
        } finally {
            Config.BOTTLE_NAME = oldName;
            Config.BOTTLE_LORE = oldLore;
            Config.BOTTLE_DROP_ON_DEATH = oldDrop;
        }
    }
}
