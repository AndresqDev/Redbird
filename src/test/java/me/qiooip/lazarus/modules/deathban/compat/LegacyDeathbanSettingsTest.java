package me.qiooip.lazarus.modules.deathban.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDeathbanSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.deathban.domain.BanTimeRule;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyDeathbanSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldEnabled = Config.DEATHBAN_ENABLED;
        boolean oldKitmap = Config.KITMAP_MODE_ENABLED;
        boolean oldDisable = Config.KITMAP_MODE_DISABLE_DEATHBAN;
        int oldDefault = Config.DEATHBAN_DEFAULT_BAN_TIME;

        try {
            Config.DEATHBAN_ENABLED = false;
            Config.KITMAP_MODE_ENABLED = true;
            Config.KITMAP_MODE_DISABLE_DEATHBAN = true;
            Config.DEATHBAN_DEFAULT_BAN_TIME = 90;

            LegacyDeathbanSettings settings = new LegacyDeathbanSettings();
            assertEquals(false, settings.enabled());
            assertEquals(true, settings.kitmapModeEnabled());
            assertEquals(true, settings.kitmapDisableDeathban());
            assertEquals(90, settings.defaultBanMinutes());

            Config.DEATHBAN_ENABLED = true;
            Config.KITMAP_MODE_ENABLED = false;
            Config.KITMAP_MODE_DISABLE_DEATHBAN = false;
            Config.DEATHBAN_DEFAULT_BAN_TIME = 180;

            assertEquals(true, settings.enabled());
            assertEquals(false, settings.kitmapModeEnabled());
            assertEquals(false, settings.kitmapDisableDeathban());
            assertEquals(180, settings.defaultBanMinutes());
        } finally {
            Config.DEATHBAN_ENABLED = oldEnabled;
            Config.KITMAP_MODE_ENABLED = oldKitmap;
            Config.KITMAP_MODE_DISABLE_DEATHBAN = oldDisable;
            Config.DEATHBAN_DEFAULT_BAN_TIME = oldDefault;
        }
    }

    @Test
    void banTimesReadSectionOrderAndValues() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);

        try {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("DEATHBAN.BAN_TIMES.30", "lazarus.deathban.30");
            yaml.set("DEATHBAN.BAN_TIMES.45", "lazarus.deathban.45");
            ConfigurationSection section = yaml.getConfigurationSection("DEATHBAN.BAN_TIMES");
            ConfigFile config = mock(ConfigFile.class);
            when(config.getSection("DEATHBAN.BAN_TIMES")).thenReturn(section);
            Lazarus plugin = mock(Lazarus.class);
            when(plugin.getConfig()).thenReturn(config);
            instanceField.set(null, plugin);

            List<BanTimeRule> rules = new LegacyDeathbanSettings().banTimes();

            assertEquals(Arrays.asList(
                new BanTimeRule(30, "lazarus.deathban.30"),
                new BanTimeRule(45, "lazarus.deathban.45")), rules);
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void invalidBanTimeKeyKeepsLegacyNumberFormatFailure() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);

        try {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("DEATHBAN.BAN_TIMES.bad", "permission");
            ConfigurationSection section = yaml.getConfigurationSection("DEATHBAN.BAN_TIMES");
            ConfigFile config = mock(ConfigFile.class);
            when(config.getSection("DEATHBAN.BAN_TIMES")).thenReturn(section);
            Lazarus plugin = mock(Lazarus.class);
            when(plugin.getConfig()).thenReturn(config);
            instanceField.set(null, plugin);

            assertThrows(NumberFormatException.class, () -> new LegacyDeathbanSettings().banTimes());
        } finally {
            instanceField.set(null, oldInstance);
        }
    }
}
