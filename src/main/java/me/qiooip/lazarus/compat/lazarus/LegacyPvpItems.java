package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpItems;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.stream.Collectors;

public final class LegacyPvpItems implements PvpItems {

    @Override
    public ItemStack parseItem(String materialId) {
        return ItemUtils.parseItem(materialId);
    }

    @Override
    public ItemStack createItem(ItemStack base, String name, List<String> lore, boolean glow) {
        List<String> translatedLore = lore.stream().map(Color::translate).collect(Collectors.toList());
        ItemBuilder builder = new ItemBuilder(base).setName(name).setLore(translatedLore);
        if(glow) {
            builder = builder.addFakeGlow();
        }
        return builder.build();
    }

    @Override
    public ItemStack potionItem(int durability) {
        return new ItemBuilder(Material.POTION).setDurability(durability).build();
    }

    @Override
    public ItemStack airItem() {
        return new ItemStack(Material.AIR);
    }

    @Override
    public int getItemAmount(Player player, ItemStack item) {
        return ItemUtils.getItemAmount(player, item.getData());
    }

    @Override
    public void removeOneItem(Player player) {
        ItemUtils.removeOneItem(player);
    }

    @Override
    public void updateInventory(Player player) {
        ItemUtils.updateInventory(player);
    }
}
