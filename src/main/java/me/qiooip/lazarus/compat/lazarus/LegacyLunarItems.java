package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.lunarclient.api.LunarItems;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LegacyLunarItems implements LunarItems {

    @Override
    public Material parseMaterial(String value) {
        ItemStack itemStack = ItemUtils.parseItem(value);
        return itemStack == null ? null : itemStack.getType();
    }
}
