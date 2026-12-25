package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.disenchant.api.DisenchantItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LegacyDisenchantItems implements DisenchantItems {

    @Override
    public ItemStack createBook() {
        return new ItemBuilder(Material.BOOK).build();
    }
}
