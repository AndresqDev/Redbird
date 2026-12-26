package me.qiooip.lazarus.modules.basecommands.api;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public interface BaseCommandsItems {

    ItemStack parseItem(String value);

    String itemName(ItemStack item);

    boolean isRepairable(Material material);

    void updateInventory(Player player);

    boolean removeSplashFromInventory(PlayerInventory inventory);

    void applyDisplayName(ItemStack item, String name);
}
