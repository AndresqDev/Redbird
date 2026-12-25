package me.qiooip.lazarus.modules.headdrop.support;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropDrops;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeHeadDropDrops implements HeadDropDrops {

    public final List<Location> locations = new ArrayList<>();
    public final List<ItemStack> items = new ArrayList<>();
    public int calls;

    @Override
    public void dropNaturally(Location location, ItemStack item) {
        this.calls++;
        this.locations.add(location);
        this.items.add(item);
    }
}
