package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.recipes.api.RecipesRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.List;

public final class LegacyRecipesRegistrar implements RecipesRegistrar {

    @Override
    public void registerShapeless(Material result, int amount, List<Material> ingredients) {
        ShapelessRecipe recipe = new ShapelessRecipe(new ItemStack(result, amount));

        for(Material ingredient : ingredients) {
            recipe.addIngredient(1, ingredient);
        }

        Bukkit.addRecipe(recipe);
    }

    @Override
    public void registerShaped(
        Material result,
        int amount,
        String[] shape,
        char key,
        Material ingredient
    ) {
        ShapedRecipe recipe = new ShapedRecipe(new ItemStack(result, amount));
        recipe.shape(shape);
        recipe.setIngredient(key, ingredient);
        Bukkit.addRecipe(recipe);
    }
}
