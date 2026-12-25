package me.qiooip.lazarus.modules.stats.api;

import org.bukkit.inventory.Inventory;

public interface StatsInventories {

    Inventory createInventory(int size, String title);
}
