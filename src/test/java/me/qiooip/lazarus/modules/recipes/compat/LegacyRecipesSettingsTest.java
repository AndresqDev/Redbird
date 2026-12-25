package me.qiooip.lazarus.modules.recipes.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRecipesSettings;
import me.qiooip.lazarus.config.Config;
import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyRecipesSettingsTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldMelon = Config.GLISTERING_MELON_CRAFTING;
        boolean oldEnabled = Config.CHAIN_ARMOR_RECIPE_ENABLED;
        Material oldMaterial = Config.CHAIN_ARMOR_RECIPE_MATERIAL;
        try {
            Config.GLISTERING_MELON_CRAFTING = false;
            Config.CHAIN_ARMOR_RECIPE_ENABLED = true;
            Config.CHAIN_ARMOR_RECIPE_MATERIAL = Material.IRON_FENCE;
            LegacyRecipesSettings settings = new LegacyRecipesSettings();
            assertFalse(settings.glisteringMelonEasyCrafting());
            assertTrue(settings.chainArmorRecipeEnabled());
            assertEquals(Material.IRON_FENCE, settings.chainArmorMaterial());

            Config.GLISTERING_MELON_CRAFTING = true;
            Config.CHAIN_ARMOR_RECIPE_ENABLED = false;
            Config.CHAIN_ARMOR_RECIPE_MATERIAL = Material.STRING;
            assertTrue(settings.glisteringMelonEasyCrafting());
            assertFalse(settings.chainArmorRecipeEnabled());
            assertEquals(Material.STRING, settings.chainArmorMaterial());
        } finally {
            Config.GLISTERING_MELON_CRAFTING = oldMelon;
            Config.CHAIN_ARMOR_RECIPE_ENABLED = oldEnabled;
            Config.CHAIN_ARMOR_RECIPE_MATERIAL = oldMaterial;
        }
    }
}
