package me.qiooip.lazarus.modules.bottle.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface BottleItems {

    ItemStack createBottle(String name, List<String> lore);

    void removeOneItem(Player player);

    void addToInventoryOrDrop(Player player, ItemStack item);
}
