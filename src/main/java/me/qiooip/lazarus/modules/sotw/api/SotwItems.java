package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface SotwItems {

    void damageItemInHand(Player player);

    List<ItemStack> blockDrops(ItemStack item, Block block);

    boolean hasEnchantment(ItemStack item, Enchantment enchantment);

    boolean isOre(Material material);

    void increaseMineBlockStatistic(Player player, Material material);
}
