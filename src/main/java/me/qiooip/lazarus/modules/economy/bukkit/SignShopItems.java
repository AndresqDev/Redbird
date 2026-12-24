package me.qiooip.lazarus.modules.economy.bukkit;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public interface SignShopItems {

    ItemStack parseItem(String value);

    String itemName(ItemStack item);

    ItemStack crowbar();

    ItemStack withAmount(ItemStack item, int amount);

    int itemAmount(Player player, ItemStack item);

    void removeItem(Inventory inventory, ItemStack item, int amount);
}
