package me.qiooip.lazarus.modules.deathmessage.api;

import org.bukkit.inventory.ItemStack;

public interface DeathMessageItems {

    String itemName(ItemStack item);

    String entityName(String typeName);
}
