package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.settings.api.SettingsInventories;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacySettingsInventories implements SettingsInventories {

    @Override
    public Inventory createInventory(Player player, int size, String title) {
        return Bukkit.createInventory(player, size, title);
    }

    @Override
    public ItemStack applyLore(ItemStack item, List<String> lore) {
        return new ItemBuilder(item).setLore(lore).build();
    }
}
