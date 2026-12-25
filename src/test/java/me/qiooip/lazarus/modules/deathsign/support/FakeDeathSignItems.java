package me.qiooip.lazarus.modules.deathsign.support;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignItems;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public final class FakeDeathSignItems implements DeathSignItems {

    public final List<String> names = new ArrayList<>();
    public final List<List<String>> lores = new ArrayList<>();
    public final List<ItemStack> results = new ArrayList<>();
    public int calls;

    @Override
    public ItemStack create(String name, List<String> lore) {
        this.calls++;
        this.names.add(name);
        this.lores.add(new ArrayList<>(lore));
        ItemStack result = mock(ItemStack.class);
        this.results.add(result);
        return result;
    }
}
