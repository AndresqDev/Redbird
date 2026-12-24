package me.qiooip.lazarus.modules.kits.storage;

import org.bukkit.inventory.ItemStack;

public interface KitItemCodec {

    String toBase64(ItemStack[] items);

    ItemStack[] fromBase64(String data);
}
