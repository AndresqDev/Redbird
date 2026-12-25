package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.stats.api.StatsInventories;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

public final class LegacyStatsInventories implements StatsInventories {

    @Override
    public Inventory createInventory(int size, String title) {
        return Bukkit.createInventory(null, size, title);
    }
}
