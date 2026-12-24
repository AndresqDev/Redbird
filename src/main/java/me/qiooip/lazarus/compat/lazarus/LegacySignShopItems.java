package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.economy.bukkit.SignShopItems;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public final class LegacySignShopItems implements SignShopItems {

    @Override
    public ItemStack parseItem(String value) {
        return ItemUtils.parseItem(value);
    }

    @Override
    public String itemName(ItemStack item) {
        return ItemUtils.getItemName(item);
    }

    @Override
    public ItemStack crowbar() {
        return Lazarus.getInstance().getCrowbarHandler().getNewCrowbar();
    }

    @Override
    public ItemStack withAmount(ItemStack item, int amount) {
        return new ItemBuilder(item).setAmount(amount).build();
    }

    @Override
    public int itemAmount(Player player, ItemStack item) {
        return ItemUtils.getItemAmount(player, item.getData());
    }

    @Override
    public void removeItem(Inventory inventory, ItemStack item, int amount) {
        ItemUtils.removeItem(inventory, item.getData(), amount);
    }
}
