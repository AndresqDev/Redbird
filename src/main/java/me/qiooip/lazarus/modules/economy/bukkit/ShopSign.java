package me.qiooip.lazarus.modules.economy.bukkit;

import org.bukkit.inventory.ItemStack;

public final class ShopSign {

    private final SignShopType type;
    private final String materialName;
    private final ItemStack item;
    private final int amount;
    private final int price;

    public ShopSign(SignShopType type, String materialName, ItemStack item, int amount, int price) {
        this.type = type;
        this.materialName = materialName;
        this.item = item;
        this.amount = amount;
        this.price = price;
    }

    public SignShopType getType() {
        return this.type;
    }

    public String getMaterialName() {
        return this.materialName;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public int getAmount() {
        return this.amount;
    }

    public int getPrice() {
        return this.price;
    }
}
