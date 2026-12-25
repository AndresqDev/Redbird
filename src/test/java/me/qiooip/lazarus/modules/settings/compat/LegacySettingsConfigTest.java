package me.qiooip.lazarus.modules.settings.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacySettingsConfig;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.settings.api.SettingsEntry;
import me.qiooip.lazarus.modules.settings.support.TestBukkitServer;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacySettingsConfigTest {

    @Test
    void loadsEntriesSkippingInvalidItemsAndReadsInventoryLive() throws Exception {
        Field instance = Lazarus.class.getDeclaredField("instance");
        instance.setAccessible(true);
        Object oldInstance = instance.get(null);
        Field byName = ItemUtils.class.getDeclaredField("ITEMS_BY_NAME");
        Field byMaterial = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        byName.setAccessible(true);
        byMaterial.setAccessible(true);
        Object oldByName = byName.get(null);
        Object oldByMaterial = byMaterial.get(null);
        String oldName = Config.PLAYER_SETTINGS_INVENTORY_NAME;
        int oldSize = Config.PLAYER_SETTINGS_INVENTORY_SIZE;

        try(TestBukkitServer server = TestBukkitServer.install()) {
            byName.set(null, new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
            byMaterial.set(null, new HashMap<>());
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            when(plugin.getConfig()).thenReturn(config);
            when(config.getSection("PLAYER_SETTINGS.SETTINGS")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(Arrays.asList("ITEM_1", "ITEM_2", "ITEM_3")));
            when(section.getString(anyString())).thenAnswer(invocation -> {
                String key = invocation.getArgument(0);
                if(key.equals("ITEM_1.NAME")) return "&3&lToggle messages";
                if(key.equals("ITEM_1.MATERIAL_ID")) return "264:0";
                if(key.equals("ITEM_1.SETTING")) return "<messages>";
                if(key.equals("ITEM_1.COMMAND")) return "/togglemessages";
                if(key.equals("ITEM_2.NAME")) return "&cBroken";
                if(key.equals("ITEM_2.MATERIAL_ID")) return "bad";
                if(key.equals("ITEM_3.NAME")) return "&aToggle cobble";
                if(key.equals("ITEM_3.MATERIAL_ID")) return "1:0";
                if(key.equals("ITEM_3.SETTING")) return "<cobble>";
                if(key.equals("ITEM_3.COMMAND")) return "/togglecobble";
                return null;
            });
            when(section.getInt("ITEM_1.SLOT")).thenReturn(11);
            when(section.getInt("ITEM_3.SLOT")).thenReturn(13);
            when(section.getStringList("ITEM_1.TOGGLED_ON_LORE")).thenReturn(Arrays.asList("on1", "&aon2"));
            when(section.getStringList("ITEM_1.TOGGLED_OFF_LORE")).thenReturn(Collections.singletonList("&coff1"));
            when(section.getStringList("ITEM_3.TOGGLED_ON_LORE")).thenReturn(Collections.singletonList("cobble on"));
            when(section.getStringList("ITEM_3.TOGGLED_OFF_LORE")).thenReturn(Collections.singletonList("cobble off"));
            instance.set(null, plugin);
            Config.PLAYER_SETTINGS_INVENTORY_NAME = "Settings";
            Config.PLAYER_SETTINGS_INVENTORY_SIZE = 45;
            LegacySettingsConfig settingsConfig = new LegacySettingsConfig();

            assertEquals("Settings", settingsConfig.inventoryName());
            assertEquals(45, settingsConfig.inventorySize());
            List<SettingsEntry> entries = settingsConfig.loadEntries();

            assertEquals(2, entries.size());
            SettingsEntry first = entries.get(0);
            assertNotNull(first.getItem());
            assertEquals("§3§lToggle messages", first.getItem().getItemMeta().getDisplayName());
            assertEquals(10, first.getSlot());
            assertEquals("<messages>", first.getType());
            assertEquals("/togglemessages", first.getCommand());
            assertEquals(Arrays.asList("on1", "§aon2"), first.getToggledOnLore());
            assertEquals(Collections.singletonList("§coff1"), first.getToggledOffLore());
            SettingsEntry second = entries.get(1);
            assertEquals("§aToggle cobble", second.getItem().getItemMeta().getDisplayName());
            assertEquals(12, second.getSlot());
            assertEquals("<cobble>", second.getType());
            assertEquals("/togglecobble", second.getCommand());
            assertEquals(Collections.singletonList("cobble on"), second.getToggledOnLore());
            assertEquals(Collections.singletonList("cobble off"), second.getToggledOffLore());

            Config.PLAYER_SETTINGS_INVENTORY_NAME = "Changed";
            Config.PLAYER_SETTINGS_INVENTORY_SIZE = 27;
            assertEquals("Changed", settingsConfig.inventoryName());
            assertEquals(27, settingsConfig.inventorySize());
        } finally {
            Config.PLAYER_SETTINGS_INVENTORY_NAME = oldName;
            Config.PLAYER_SETTINGS_INVENTORY_SIZE = oldSize;
            byName.set(null, oldByName);
            byMaterial.set(null, oldByMaterial);
            instance.set(null, oldInstance);
        }
    }
}
