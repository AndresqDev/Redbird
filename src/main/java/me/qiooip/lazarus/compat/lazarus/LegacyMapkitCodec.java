package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.mapkit.api.MapkitCodec;
import me.qiooip.lazarus.utils.InventoryUtils;
import org.bukkit.inventory.ItemStack;

public final class LegacyMapkitCodec implements MapkitCodec {

    @Override
    public ItemStack[] decode(String data) {
        return InventoryUtils.itemStackArrayFromBase64(data);
    }

    @Override
    public String encode(ItemStack[] contents) {
        return InventoryUtils.itemStackArrayToBase64(contents);
    }
}
