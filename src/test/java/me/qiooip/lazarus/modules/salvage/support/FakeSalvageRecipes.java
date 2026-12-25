package me.qiooip.lazarus.modules.salvage.support;

import me.qiooip.lazarus.modules.salvage.api.SalvageRecipes;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeSalvageRecipes implements SalvageRecipes {

    public final List<ItemStack> references = new ArrayList<>();
    public List<ItemStack> ingredients;

    @Override
    public List<ItemStack> shapedRecipeIngredients(ItemStack reference) {
        this.references.add(reference);
        return this.ingredients;
    }
}
