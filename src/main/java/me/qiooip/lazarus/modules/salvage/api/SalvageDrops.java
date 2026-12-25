package me.qiooip.lazarus.modules.salvage.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface SalvageDrops {

    void addToInventoryOrDrop(Player player, ItemStack item);
}
