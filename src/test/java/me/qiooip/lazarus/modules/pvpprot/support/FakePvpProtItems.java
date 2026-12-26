package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtItems;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakePvpProtItems implements PvpProtItems {

    public String name = "FakeItem";
    public final List<ItemStack> requested = new ArrayList<>();

    @Override
    public String getItemName(ItemStack item) {
        this.requested.add(item);
        return this.name;
    }
}
