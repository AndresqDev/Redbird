package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.bottle.api.BottleItems;
import me.qiooip.lazarus.utils.PlayerUtils;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacyBottleItems implements BottleItems {

    @Override
    public ItemStack createBottle(String name, List<String> lore) {
        return new ItemBuilder(Material.EXP_BOTTLE).setName(name).setLore(lore).build();
    }

    @Override
    public void removeOneItem(Player player) {
        ItemUtils.removeOneItem(player);
    }

    @Override
    public void addToInventoryOrDrop(Player player, ItemStack item) {
        PlayerUtils.addToInventoryOrDropToFloor(player, item);
    }
}
