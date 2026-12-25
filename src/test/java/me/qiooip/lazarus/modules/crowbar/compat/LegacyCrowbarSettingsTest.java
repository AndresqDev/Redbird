package me.qiooip.lazarus.modules.crowbar.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarSettings;
import me.qiooip.lazarus.config.Config;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class LegacyCrowbarSettingsTest {

    @Test
    void readsLiveConfigStatics() {
        ItemStack oldItem = Config.CROWBAR_ITEM;
        String oldName = Config.CROWBAR_NAME;
        List<String> oldLore = Config.CROWBAR_LORE;
        int oldSpawner = Config.CROWBAR_SPAWNER_USES;
        int oldPortal = Config.CROWBAR_PORTAL_USES;
        String oldColor = Config.CROWBAR_SPAWNER_NAME_COLOR;
        boolean oldWarzone = Config.CROWBAR_DISABLE_IN_WARZONE;
        try {
            ItemStack item = mock(ItemStack.class);
            Config.CROWBAR_ITEM = item;
            Config.CROWBAR_NAME = "§3§lCrowbar";
            Config.CROWBAR_LORE = new ArrayList<>(Arrays.asList("a", "b"));
            Config.CROWBAR_SPAWNER_USES = 2;
            Config.CROWBAR_PORTAL_USES = 5;
            Config.CROWBAR_SPAWNER_NAME_COLOR = "§a§l";
            Config.CROWBAR_DISABLE_IN_WARZONE = true;
            LegacyCrowbarSettings settings = new LegacyCrowbarSettings();
            assertSame(item, settings.item());
            assertEquals("§3§lCrowbar", settings.name());
            assertEquals(Arrays.asList("a", "b"), settings.lore());
            assertEquals(2, settings.spawnerUses());
            assertEquals(5, settings.portalUses());
            assertEquals("§a§l", settings.spawnerNameColor());
            assertTrue(settings.disableInWarzone());

            Config.CROWBAR_NAME = "Other";
            Config.CROWBAR_SPAWNER_USES = 0;
            Config.CROWBAR_PORTAL_USES = 0;
            Config.CROWBAR_SPAWNER_NAME_COLOR = "§c";
            Config.CROWBAR_DISABLE_IN_WARZONE = false;
            assertEquals("Other", settings.name());
            assertEquals(0, settings.spawnerUses());
            assertEquals(0, settings.portalUses());
            assertEquals("§c", settings.spawnerNameColor());
            assertFalse(settings.disableInWarzone());
        } finally {
            Config.CROWBAR_ITEM = oldItem;
            Config.CROWBAR_NAME = oldName;
            Config.CROWBAR_LORE = oldLore;
            Config.CROWBAR_SPAWNER_USES = oldSpawner;
            Config.CROWBAR_PORTAL_USES = oldPortal;
            Config.CROWBAR_SPAWNER_NAME_COLOR = oldColor;
            Config.CROWBAR_DISABLE_IN_WARZONE = oldWarzone;
        }
    }
}
