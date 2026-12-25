package me.qiooip.lazarus.modules.salvage.api;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface SalvageRecipes {

    List<ItemStack> shapedRecipeIngredients(ItemStack reference);
}
