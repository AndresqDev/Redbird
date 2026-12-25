package me.qiooip.lazarus.modules.settings.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface SettingsInventories {

    Inventory createInventory(Player player, int size, String title);

    ItemStack applyLore(ItemStack item, List<String> lore);
}
