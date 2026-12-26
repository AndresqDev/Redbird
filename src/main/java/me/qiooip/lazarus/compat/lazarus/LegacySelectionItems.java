package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.SelectionItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacySelectionItems implements SelectionItems {

    @Override
    public ItemStack parseItem(String value) {
        return ItemUtils.parseItem(value);
    }

    @Override
    public ItemStack defaultWand() {
        return new ItemBuilder(Material.GOLD_HOE).build();
    }

    @Override
    public ItemStack applyWand(ItemStack base, String name, List<String> lore) {
        ItemBuilder builder = new ItemBuilder(base);
        builder.setName(name);
        builder.setLore(lore);
        return builder.build();
    }
}
