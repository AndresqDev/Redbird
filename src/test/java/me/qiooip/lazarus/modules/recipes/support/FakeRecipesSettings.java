package me.qiooip.lazarus.modules.recipes.support;

import me.qiooip.lazarus.modules.recipes.api.RecipesSettings;
import org.bukkit.Material;

public final class FakeRecipesSettings implements RecipesSettings {

    public boolean glisteringMelon = true;
    public boolean chainArmor = true;
    public Material chainArmorMaterial = Material.IRON_FENCE;

    @Override
    public boolean glisteringMelonEasyCrafting() {
        return this.glisteringMelon;
    }

    @Override
    public boolean chainArmorRecipeEnabled() {
        return this.chainArmor;
    }

    @Override
    public Material chainArmorMaterial() {
        return this.chainArmorMaterial;
    }
}
