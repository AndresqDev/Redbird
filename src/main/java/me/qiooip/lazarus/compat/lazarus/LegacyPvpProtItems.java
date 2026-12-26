package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtItems;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.inventory.ItemStack;

public final class LegacyPvpProtItems implements PvpProtItems {

    @Override
    public String getItemName(ItemStack item) {
        return ItemUtils.getItemName(item);
    }
}
