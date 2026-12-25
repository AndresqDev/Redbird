package me.qiooip.lazarus.modules.border.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyBorderSettings;
import me.qiooip.lazarus.config.Config;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyBorderSettingsTest {

    @Test
    void settingsReadLiveBorderMap() {
        Map<World.Environment, Integer> old = Config.BORDER_SIZE;
        try {
            Map<World.Environment, Integer> sizes = new EnumMap<>(World.Environment.class);
            sizes.put(World.Environment.NORMAL, 120);
            sizes.put(World.Environment.NETHER, 80);
            sizes.put(World.Environment.THE_END, 40);
            Config.BORDER_SIZE = sizes;
            LegacyBorderSettings settings = new LegacyBorderSettings();
            assertEquals(120, settings.borderSize(World.Environment.NORMAL));
            assertEquals(80, settings.borderSize(World.Environment.NETHER));
            assertEquals(40, settings.borderSize(World.Environment.THE_END));
            sizes.put(World.Environment.NORMAL, 200);
            assertEquals(200, settings.borderSize(World.Environment.NORMAL));
        } finally {
            Config.BORDER_SIZE = old;
        }
    }
}
