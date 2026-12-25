package me.qiooip.lazarus.modules.mapkit.api;

import org.bukkit.inventory.ItemStack;

public interface MapkitCodec {

    ItemStack[] decode(String data);

    String encode(ItemStack[] contents);
}
