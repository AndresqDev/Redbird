package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.inventory.api.InventoryItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LegacyInventoryItems implements InventoryItems {

    @Override
    public ItemStack createWaterBottle() {
        return new ItemBuilder(Material.POTION).build();
    }
}
