package me.qiooip.lazarus.modules.autosmelt.support;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltItems;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeAutoSmeltItems implements AutoSmeltItems {

    public final Map<Material, ItemStack> items = new EnumMap<>(Material.class);
    public final List<Material> requested = new ArrayList<>();

    @Override
    public ItemStack createItem(Material material) {
        this.requested.add(material);
        return this.items.get(material);
    }
}
