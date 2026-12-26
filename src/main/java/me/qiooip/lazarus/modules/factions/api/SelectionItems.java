package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface SelectionItems {

    ItemStack parseItem(String value);

    ItemStack defaultWand();

    ItemStack applyWand(ItemStack base, String name, List<String> lore);
}
