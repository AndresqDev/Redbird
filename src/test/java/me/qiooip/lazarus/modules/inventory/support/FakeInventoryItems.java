package me.qiooip.lazarus.modules.inventory.support;

import me.qiooip.lazarus.modules.inventory.api.InventoryItems;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public final class FakeInventoryItems implements InventoryItems {

    public final List<ItemStack> bottles = new ArrayList<>();

    @Override
    public ItemStack createWaterBottle() {
        ItemStack item = mock(ItemStack.class);
        this.bottles.add(item);
        return item;
    }
}
