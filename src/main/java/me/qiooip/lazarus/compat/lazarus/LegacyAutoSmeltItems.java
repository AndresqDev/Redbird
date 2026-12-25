package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LegacyAutoSmeltItems implements AutoSmeltItems {

    @Override
    public ItemStack createItem(Material material) {
        return new ItemBuilder(material).build();
    }
}
