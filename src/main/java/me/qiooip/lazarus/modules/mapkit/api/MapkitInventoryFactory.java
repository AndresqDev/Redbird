package me.qiooip.lazarus.modules.mapkit.api;

import org.bukkit.inventory.Inventory;

public interface MapkitInventoryFactory {

    Inventory create(String name, int size);
}
