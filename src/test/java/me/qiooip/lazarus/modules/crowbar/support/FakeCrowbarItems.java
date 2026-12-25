package me.qiooip.lazarus.modules.crowbar.support;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarItems;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public final class FakeCrowbarItems implements CrowbarItems {

    public final List<EntityType> spawnerTypes = new ArrayList<>();
    public final List<String> spawnerNames = new ArrayList<>();
    public final List<ItemStack> spawnerItems = new ArrayList<>();
    public final List<ItemStack> metaItems = new ArrayList<>();
    public final List<String> metaNames = new ArrayList<>();
    public final List<List<String>> metaLores = new ArrayList<>();

    @Override
    public ItemStack createSpawner(EntityType entityType, String name) {
        this.spawnerTypes.add(entityType);
        this.spawnerNames.add(name);
        ItemStack result = mock(ItemStack.class);
        this.spawnerItems.add(result);
        return result;
    }

    @Override
    public void applyMeta(ItemStack item, String name, List<String> lore) {
        this.metaItems.add(item);
        this.metaNames.add(name);
        this.metaLores.add(new ArrayList<>(lore));
    }
}
