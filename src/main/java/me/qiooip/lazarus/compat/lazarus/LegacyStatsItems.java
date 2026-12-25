package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.stats.api.StatsItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class LegacyStatsItems implements StatsItems {

    @Override
    public ItemStack parseItem(String materialId) {
        return ItemUtils.parseItem(materialId);
    }

    @Override
    public boolean isOre(Material material) {
        return ItemUtils.isOre(material);
    }

    @Override
    public ItemStack createNamedItem(ItemStack baseItem, String name) {
        return new ItemBuilder(baseItem).setName(name).build();
    }
}
