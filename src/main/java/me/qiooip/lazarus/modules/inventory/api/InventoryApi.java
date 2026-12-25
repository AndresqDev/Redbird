package me.qiooip.lazarus.modules.inventory.api;

import org.bukkit.entity.Player;

public interface InventoryApi {

    void openInvseeInventory(Player player, Player target);

    void fillWaterBottles(Player player);
}
