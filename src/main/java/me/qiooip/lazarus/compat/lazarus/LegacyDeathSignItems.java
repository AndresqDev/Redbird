package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacyDeathSignItems implements DeathSignItems {

    @Override
    public ItemStack create(String name, List<String> lore) {
        return new ItemBuilder(Material.SIGN, 1).setName(name).setLore(lore).build();
    }
}
