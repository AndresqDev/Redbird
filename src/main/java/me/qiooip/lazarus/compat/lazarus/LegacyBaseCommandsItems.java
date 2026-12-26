package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsItems;
import me.qiooip.lazarus.utils.PlayerUtils;
import me.qiooip.lazarus.utils.item.ItemBuilder;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.function.Consumer;

public final class LegacyBaseCommandsItems implements BaseCommandsItems {

    private final Consumer<Player> inventoryUpdater;

    public LegacyBaseCommandsItems() {
        this(ItemUtils::updateInventory);
    }

    public LegacyBaseCommandsItems(Consumer<Player> inventoryUpdater) {
        this.inventoryUpdater = inventoryUpdater;
    }

    @Override
    public ItemStack parseItem(String value) {
        return ItemUtils.parseItem(value);
    }

    @Override
    public String itemName(ItemStack item) {
        return ItemUtils.getItemName(item);
    }

    @Override
    public boolean isRepairable(Material material) {
        return ItemUtils.isRepairable(material);
    }

    @Override
    public void updateInventory(Player player) {
        this.inventoryUpdater.accept(player);
    }

    @Override
    public boolean removeSplashFromInventory(PlayerInventory inventory) {
        return PlayerUtils.removeSplashFromInventory(inventory);
    }

    @Override
    public void applyDisplayName(ItemStack item, String name) {
        item.setItemMeta(new ItemBuilder(item).setName(name).getItemMeta());
    }
}
