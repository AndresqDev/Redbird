package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LegacyHeadDropItems implements HeadDropItems {

    @Override
    public ItemStack createSkull(String name, String owner) {
        return new ItemBuilder(Material.SKULL_ITEM, 1, 3)
            .setName(name)
            .setSkullOwner(owner).build();
    }
}
