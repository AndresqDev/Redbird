package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsItems;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FakeBaseCommandsItems implements BaseCommandsItems {

    public final Map<String, ItemStack> parsedItems = new HashMap<>();
    public final Map<ItemStack, String> itemNames = new IdentityHashMap<>();
    public final Set<Material> repairable = new HashSet<>();
    public final List<Player> updatedInventories = new ArrayList<>();
    public final List<PlayerInventory> splashInventories = new ArrayList<>();
    public final List<DisplayName> displayNames = new ArrayList<>();
    public boolean removeSplashResult;

    @Override
    public ItemStack parseItem(String value) {
        return this.parsedItems.get(value);
    }

    @Override
    public String itemName(ItemStack item) {
        String name = this.itemNames.get(item);
        return name != null ? name : "ItemName";
    }

    @Override
    public boolean isRepairable(Material material) {
        return this.repairable.contains(material);
    }

    @Override
    public void updateInventory(Player player) {
        this.updatedInventories.add(player);
    }

    @Override
    public boolean removeSplashFromInventory(PlayerInventory inventory) {
        this.splashInventories.add(inventory);
        return this.removeSplashResult;
    }

    @Override
    public void applyDisplayName(ItemStack item, String name) {
        this.displayNames.add(new DisplayName(item, name));
    }

    public static final class DisplayName {

        public final ItemStack item;
        public final String name;

        private DisplayName(ItemStack item, String name) {
            this.item = item;
            this.name = name;
        }
    }
}
