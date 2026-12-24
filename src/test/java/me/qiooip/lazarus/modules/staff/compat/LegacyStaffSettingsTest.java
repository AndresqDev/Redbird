package me.qiooip.lazarus.modules.staff.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.support.TestBukkitServer;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyStaffSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldStaff = Config.STAFF_MODE_ON_JOIN_ENABLED;
        boolean oldVanish = Config.VANISH_ON_JOIN_ENABLED;
        boolean oldList = Config.LIST_SHOW_VANISHED_STAFF;
        String oldNoStaff = Config.LIST_NO_STAFF_ONLINE;

        try {
            Config.STAFF_MODE_ON_JOIN_ENABLED = true;
            Config.VANISH_ON_JOIN_ENABLED = false;
            Config.LIST_SHOW_VANISHED_STAFF = true;
            Config.LIST_NO_STAFF_ONLINE = "None";

            LegacyStaffSettings settings = new LegacyStaffSettings();
            assertEquals(true, settings.staffModeOnJoinEnabled());
            assertEquals(false, settings.vanishOnJoinEnabled());
            assertEquals(true, settings.listShowVanishedStaff());
            assertEquals("None", settings.listNoStaffOnline());

            Config.STAFF_MODE_ON_JOIN_ENABLED = false;
            Config.VANISH_ON_JOIN_ENABLED = true;
            Config.LIST_SHOW_VANISHED_STAFF = false;
            Config.LIST_NO_STAFF_ONLINE = "No staff";

            assertEquals(false, settings.staffModeOnJoinEnabled());
            assertEquals(true, settings.vanishOnJoinEnabled());
            assertEquals(false, settings.listShowVanishedStaff());
            assertEquals("No staff", settings.listNoStaffOnline());
        } finally {
            Config.STAFF_MODE_ON_JOIN_ENABLED = oldStaff;
            Config.VANISH_ON_JOIN_ENABLED = oldVanish;
            Config.LIST_SHOW_VANISHED_STAFF = oldList;
            Config.LIST_NO_STAFF_ONLINE = oldNoStaff;
        }
    }

    @Test
    void staffItemsParseSectionAndSkipNullMaterials() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Field namesField = ItemUtils.class.getDeclaredField("ITEMS_BY_NAME");
        Field materialsField = ItemUtils.class.getDeclaredField("ITEMS_BY_MATERIAL");
        namesField.setAccessible(true);
        materialsField.setAccessible(true);
        Object oldNames = namesField.get(null);
        Object oldMaterials = materialsField.get(null);

        try(TestBukkitServer server = TestBukkitServer.install()) {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.set("STAFF_MODE_ITEMS.ITEM_1.MATERIAL_ID", "20:0");
            yaml.set("STAFF_MODE_ITEMS.ITEM_1.SLOT", 7);
            yaml.set("STAFF_MODE_ITEMS.ITEM_1.COMMAND", "vanish");
            yaml.set("STAFF_MODE_ITEMS.ITEM_1.USAGE", "VANISH_ON");
            yaml.set("STAFF_MODE_ITEMS.ITEM_1.REPLACEMENT_ITEM", "VANISH_OFF");
            yaml.set("STAFF_MODE_ITEMS.ITEM_1.NAME", "&aVanish");
            yaml.set("STAFF_MODE_ITEMS.ITEM_2.MATERIAL_ID", "not-an-item");
            yaml.set("STAFF_MODE_ITEMS.ITEM_2.SLOT", 2);
            yaml.set("STAFF_MODE_ITEMS.ITEM_2.USAGE", "TELEPORTER");
            yaml.set("STAFF_MODE_ITEMS.ITEM_3.MATERIAL_ID", "1:0");
            yaml.set("STAFF_MODE_ITEMS.ITEM_3.SLOT", 1);
            yaml.set("STAFF_MODE_ITEMS.ITEM_3.USAGE", "TELEPORTER");
            yaml.set("STAFF_MODE_ITEMS.ITEM_3.NAME", "&cStone");
            ConfigurationSection section = yaml.getConfigurationSection("STAFF_MODE_ITEMS");

            ConfigFile config = mock(ConfigFile.class);
            ConfigFile itemsFile = mock(ConfigFile.class);
            when(config.getSection("STAFF_MODE_ITEMS")).thenReturn(section);
            when(config.getStringList("STAFF_MODE_ITEMS.ITEM_1.LORE"))
                .thenReturn(Collections.singletonList("\u00a7bLore"));
            when(config.getStringList("STAFF_MODE_ITEMS.ITEM_3.LORE"))
                .thenReturn(Collections.emptyList());
            when(itemsFile.getKeys(anyBoolean())).thenReturn(Collections.emptySet());
            when(itemsFile.getString(anyString())).thenReturn(null);
            Lazarus plugin = mock(Lazarus.class);
            when(plugin.getConfig()).thenReturn(config);
            when(plugin.getItemsFile()).thenReturn(itemsFile);
            instanceField.set(null, plugin);
            ItemUtils.setupItemStackMaps();

            LegacyStaffSettings settings = new LegacyStaffSettings();
            List<StaffItemConfig> items = settings.staffItems();

            assertEquals(2, items.size());
            StaffItemConfig first = items.get(0);
            assertEquals(6, first.getSlot());
            assertEquals("vanish", first.getCommand());
            assertEquals("VANISH_ON", first.getUsage());
            assertEquals("VANISH_OFF", first.getReplacementItem());
            assertEquals(Material.GLASS, first.getItem().getType());
            assertEquals((short) 0, first.getItem().getDurability());
            assertEquals("\u00a7aVanish", first.getItem().getItemMeta().getDisplayName());
            assertEquals(Collections.singletonList("\u00a7bLore"), first.getItem().getItemMeta().getLore());

            StaffItemConfig third = items.get(1);
            assertEquals(0, third.getSlot());
            assertNull(third.getCommand());
            assertEquals("TELEPORTER", third.getUsage());
            assertNull(third.getReplacementItem());
            assertEquals(Material.STONE, third.getItem().getType());
            assertEquals("\u00a7cStone", third.getItem().getItemMeta().getDisplayName());
            assertEquals(Collections.emptyList(), third.getItem().getItemMeta().getLore());
        } finally {
            instanceField.set(null, oldInstance);
            namesField.set(null, oldNames);
            materialsField.set(null, oldMaterials);
        }
    }
}
