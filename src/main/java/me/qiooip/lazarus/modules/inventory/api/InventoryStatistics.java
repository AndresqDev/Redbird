package me.qiooip.lazarus.modules.inventory.api;

import org.bukkit.Material;
import org.bukkit.entity.Player;

public interface InventoryStatistics {

    void increaseMineBlock(Player player, Material material);
}
