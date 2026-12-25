package me.qiooip.lazarus.modules.mapkit.support;

import me.qiooip.lazarus.modules.mapkit.api.MapkitInventoryFactory;
import org.bukkit.inventory.Inventory;

public final class FakeMapkitInventoryFactory implements MapkitInventoryFactory {

    public Inventory inventory;
    public String createdName;
    public int createdSize;
    public int calls;
    public RuntimeException failure;

    @Override
    public Inventory create(String name, int size) {
        this.calls++;
        this.createdName = name;
        this.createdSize = size;
        if(this.failure != null) {
            throw this.failure;
        }
        return this.inventory;
    }
}
