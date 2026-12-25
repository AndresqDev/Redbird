package me.qiooip.lazarus.modules.restore.api;

import org.bukkit.inventory.ItemStack;

public final class InventoryData {

    private final ItemStack[] contents;
    private final ItemStack[] armor;

    public InventoryData(ItemStack[] contents, ItemStack[] armor) {
        this.contents = contents;
        this.armor = armor;
    }

    public ItemStack[] getContents() {
        return this.contents;
    }

    public ItemStack[] getArmor() {
        return this.armor;
    }
}
