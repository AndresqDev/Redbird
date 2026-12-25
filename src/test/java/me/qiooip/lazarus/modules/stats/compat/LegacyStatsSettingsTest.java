package me.qiooip.lazarus.modules.stats.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyStatsSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.stats.api.StatsItemTemplate;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyStatsSettingsTest {

    @Test
    void settingsReadLiveConfigAndSectionTemplatesWithSlotMinusOne() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        String oldName = Config.STATS_INVENTORY_NAME;
        int oldSize = Config.STATS_INVENTORY_SIZE;

        try {
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            when(plugin.getConfig()).thenReturn(config);
            when(config.getSection("STATS_COMMAND.INVENTORY_ITEMS")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(Arrays.asList("ITEM_1", "ITEM_2")));
            when(section.getString(anyString())).thenAnswer(invocation -> {
                String key = invocation.getArgument(0);
                if(key.equals("ITEM_1.NAME")) return "&aKills: &7";
                if(key.equals("ITEM_1.REPLACE")) return "<kills>";
                if(key.equals("ITEM_1.MATERIAL_ID")) return "264:0";
                if(key.equals("ITEM_2.NAME")) return "&cDeaths: &7";
                if(key.equals("ITEM_2.REPLACE")) return "<deaths>";
                if(key.equals("ITEM_2.MATERIAL_ID")) return "351:1";
                return null;
            });
            when(section.getInt("ITEM_1.SLOT")).thenReturn(13);
            when(section.getInt("ITEM_2.SLOT")).thenReturn(14);
            field.set(null, plugin);
            Config.STATS_INVENTORY_NAME = "&cStats &7- &6<player>";
            Config.STATS_INVENTORY_SIZE = 45;
            LegacyStatsSettings settings = new LegacyStatsSettings();

            assertEquals("&cStats &7- &6<player>", settings.inventoryName());
            assertEquals(45, settings.inventorySize());
            List<StatsItemTemplate> templates = settings.itemTemplates();
            assertEquals(2, templates.size());
            StatsItemTemplate first = templates.get(0);
            assertEquals("&aKills: &7", first.getName());
            assertEquals("<kills>", first.getReplace());
            assertEquals("264:0", first.getMaterialId());
            assertEquals(12, first.getSlot());
            StatsItemTemplate second = templates.get(1);
            assertEquals("&cDeaths: &7", second.getName());
            assertEquals("<deaths>", second.getReplace());
            assertEquals("351:1", second.getMaterialId());
            assertEquals(13, second.getSlot());

            Config.STATS_INVENTORY_NAME = "Changed";
            Config.STATS_INVENTORY_SIZE = 54;
            assertEquals("Changed", settings.inventoryName());
            assertEquals(54, settings.inventorySize());

            when(config.getSection("STATS_COMMAND.INVENTORY_ITEMS")).thenReturn(null);
            assertThrows(NullPointerException.class, settings::itemTemplates);
        } finally {
            Config.STATS_INVENTORY_NAME = oldName;
            Config.STATS_INVENTORY_SIZE = oldSize;
            field.set(null, old);
        }
    }
}
