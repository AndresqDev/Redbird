package me.qiooip.lazarus.modules.autosmelt.api;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface AutoSmeltDrops {

    void dropNaturally(Block block, ItemStack item);

    void addToInventoryOrDrop(Player player, ItemStack item);
}
