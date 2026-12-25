package me.qiooip.lazarus.modules.salvage.api;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface SalvageItems {

    boolean isSalvageable(Material material);

    ItemStack cloneWithZeroDurability(ItemStack item);

    void removeOneItem(Player player);

    ItemStack createItem(Material material, int amount);

    ItemStack createEnchantedBook(Enchantment enchantment, int level);

    String itemName(ItemStack item);
}
