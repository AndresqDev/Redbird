package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.mapkit.api.MapkitInventoryFactory;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;

public final class LegacyMapkitInventoryFactory implements MapkitInventoryFactory {

    @Override
    public Inventory create(String name, int size) {
        return Bukkit.createInventory(null, size, name);
    }
}
