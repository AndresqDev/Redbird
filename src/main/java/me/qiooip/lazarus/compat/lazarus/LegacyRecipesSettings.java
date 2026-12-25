package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.recipes.api.RecipesSettings;
import org.bukkit.Material;

public final class LegacyRecipesSettings implements RecipesSettings {

    @Override
    public boolean glisteringMelonEasyCrafting() {
        return Config.GLISTERING_MELON_CRAFTING;
    }

    @Override
    public boolean chainArmorRecipeEnabled() {
        return Config.CHAIN_ARMOR_RECIPE_ENABLED;
    }

    @Override
    public Material chainArmorMaterial() {
        return Config.CHAIN_ARMOR_RECIPE_MATERIAL;
    }
}
