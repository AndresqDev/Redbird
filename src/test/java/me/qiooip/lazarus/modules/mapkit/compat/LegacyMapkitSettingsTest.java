package me.qiooip.lazarus.modules.mapkit.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMapkitSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyMapkitSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        String oldName = Config.MAPKIT_INVENTORY_NAME;
        int oldSize = Config.MAPKIT_INVENTORY_SIZE;
        try {
            Config.MAPKIT_INVENTORY_NAME = "§aKit";
            Config.MAPKIT_INVENTORY_SIZE = 9;
            LegacyMapkitSettings settings = new LegacyMapkitSettings();
            assertEquals("§aKit", settings.inventoryName());
            assertEquals(9, settings.inventorySize());

            Config.MAPKIT_INVENTORY_NAME = "§bOther";
            Config.MAPKIT_INVENTORY_SIZE = 27;
            assertEquals("§bOther", settings.inventoryName());
            assertEquals(27, settings.inventorySize());
        } finally {
            Config.MAPKIT_INVENTORY_NAME = oldName;
            Config.MAPKIT_INVENTORY_SIZE = oldSize;
        }
    }
}
