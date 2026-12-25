package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.salvage.api.SalvageRecipes;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public final class LegacySalvageRecipes implements SalvageRecipes {

    @Override
    public List<ItemStack> shapedRecipeIngredients(ItemStack reference) {
        ShapedRecipe recipe = (ShapedRecipe) Bukkit.getRecipesFor(reference).stream()
            .filter(recipeEntry -> recipeEntry instanceof ShapedRecipe).findFirst().orElse(null);

        return recipe == null ? null : new ArrayList<>(recipe.getIngredientMap().values());
    }
}
