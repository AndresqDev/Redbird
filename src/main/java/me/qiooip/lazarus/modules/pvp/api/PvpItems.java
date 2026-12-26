package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface PvpItems {

    ItemStack parseItem(String materialId);

    ItemStack createItem(ItemStack base, String name, List<String> lore, boolean glow);

    ItemStack potionItem(int durability);

    ItemStack airItem();

    int getItemAmount(Player player, ItemStack item);

    void removeOneItem(Player player);

    void updateInventory(Player player);
}
