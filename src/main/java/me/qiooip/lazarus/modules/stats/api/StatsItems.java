package me.qiooip.lazarus.modules.stats.api;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public interface StatsItems {

    ItemStack parseItem(String materialId);

    boolean isOre(Material material);

    ItemStack createNamedItem(ItemStack baseItem, String name);
}
