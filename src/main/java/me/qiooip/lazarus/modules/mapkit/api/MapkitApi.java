package me.qiooip.lazarus.modules.mapkit.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public interface MapkitApi {

    void setEditingMapkit(Player player);

    Inventory getMapkitInventory();
}
