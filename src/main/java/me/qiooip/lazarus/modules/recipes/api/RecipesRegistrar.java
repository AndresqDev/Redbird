package me.qiooip.lazarus.modules.recipes.api;

import org.bukkit.Material;

import java.util.List;

public interface RecipesRegistrar {

    void registerShapeless(Material result, int amount, List<Material> ingredients);

    void registerShaped(Material result, int amount, String[] shape, char key, Material ingredient);
}
