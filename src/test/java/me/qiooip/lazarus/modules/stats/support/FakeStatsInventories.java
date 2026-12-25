package me.qiooip.lazarus.modules.stats.support;

import me.qiooip.lazarus.modules.stats.api.StatsInventories;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public final class FakeStatsInventories implements StatsInventories {

    public Inventory nextInventory = mock(Inventory.class);
    public final List<Inventory> created = new ArrayList<>();
    public final List<Integer> sizes = new ArrayList<>();
    public final List<String> titles = new ArrayList<>();
    public RuntimeException failure;

    @Override
    public Inventory createInventory(int size, String title) {
        if(this.failure != null) {
            throw this.failure;
        }
        this.sizes.add(size);
        this.titles.add(title);
        this.created.add(this.nextInventory);
        return this.nextInventory;
    }
}
