package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.salvage.api.SalvageItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class LegacySalvageItems implements SalvageItems {

    @Override
    public boolean isSalvageable(Material material) {
        return ItemUtils.isSalvageable(material);
    }

    @Override
    public ItemStack cloneWithZeroDurability(ItemStack item) {
        return new ItemBuilder(item.clone()).setDurability(0).build();
    }

    @Override
    public void removeOneItem(Player player) {
        ItemUtils.removeOneItem(player);
    }

    @Override
    public ItemStack createItem(Material material, int amount) {
        return new ItemBuilder(material, amount).build();
    }

    @Override
    public ItemStack createEnchantedBook(Enchantment enchantment, int level) {
        return new ItemBuilder(Material.ENCHANTED_BOOK)
            .addStoredEnchantment(enchantment, level).build();
    }

    @Override
    public String itemName(ItemStack item) {
        return ItemUtils.getItemName(item);
    }
}
