package me.qiooip.lazarus.modules.stattrak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStattrakSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyStattrakSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        boolean oldEnabled = Config.STATTRAK_ENABLED;
        String oldKills = Config.STATTRAK_KILLS_FORMAT;
        String oldKill = Config.STATTRAK_KILL_STRING;
        List<String> oldItems = Config.STATTRAK_TRACKING_ITEMS;
        try {
            Config.STATTRAK_ENABLED = true;
            Config.STATTRAK_KILLS_FORMAT = "§6Kills <kills>";
            Config.STATTRAK_KILL_STRING = "§e<player> killed by <killer>";
            Config.STATTRAK_TRACKING_ITEMS = new ArrayList<>(Arrays.asList("DIAMOND_SWORD", "IRON_SWORD"));
            LegacyStattrakSettings settings = new LegacyStattrakSettings();
            assertTrue(settings.enabled());
            assertEquals("§6Kills <kills>", settings.killsFormat());
            assertEquals("§e<player> killed by <killer>", settings.killString());
            assertEquals(Arrays.asList("DIAMOND_SWORD", "IRON_SWORD"), settings.trackingItems());

            Config.STATTRAK_ENABLED = false;
            Config.STATTRAK_KILLS_FORMAT = "Kills <kills>";
            Config.STATTRAK_KILL_STRING = "changed";
            Config.STATTRAK_TRACKING_ITEMS = new ArrayList<>(Arrays.asList("GOLD_SWORD"));
            assertFalse(settings.enabled());
            assertEquals("Kills <kills>", settings.killsFormat());
            assertEquals("changed", settings.killString());
            assertEquals(Arrays.asList("GOLD_SWORD"), settings.trackingItems());
        } finally {
            Config.STATTRAK_ENABLED = oldEnabled;
            Config.STATTRAK_KILLS_FORMAT = oldKills;
            Config.STATTRAK_KILL_STRING = oldKill;
            Config.STATTRAK_TRACKING_ITEMS = oldItems;
        }
    }
}
