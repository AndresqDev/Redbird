package me.qiooip.lazarus.modules.stats.support;

import me.qiooip.lazarus.modules.stats.api.StatsItems;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FakeStatsItems implements StatsItems {

    public final Map<String, ItemStack> parsed = new HashMap<>();
    public final Set<Material> ores = EnumSet.of(Material.DIAMOND_ORE, Material.EMERALD_ORE,
        Material.GOLD_ORE, Material.IRON_ORE, Material.LAPIS_ORE, Material.REDSTONE_ORE,
        Material.GLOWING_REDSTONE_ORE, Material.COAL_ORE, Material.QUARTZ_ORE);
    public final List<String> namedItems = new ArrayList<>();
    public final List<ItemStack> namedBases = new ArrayList<>();
    public RuntimeException parseFailure;

    @Override
    public ItemStack parseItem(String materialId) {
        if(this.parseFailure != null) {
            throw this.parseFailure;
        }
        return this.parsed.get(materialId);
    }

    @Override
    public boolean isOre(Material material) {
        return this.ores.contains(material);
    }

    @Override
    public ItemStack createNamedItem(ItemStack baseItem, String name) {
        this.namedBases.add(baseItem);
        this.namedItems.add(name);
        return baseItem;
    }
}
