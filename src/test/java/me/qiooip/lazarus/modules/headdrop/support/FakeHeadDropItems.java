package me.qiooip.lazarus.modules.headdrop.support;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropItems;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

public final class FakeHeadDropItems implements HeadDropItems {

    public final List<String> names = new ArrayList<>();
    public final List<String> owners = new ArrayList<>();
    public final List<ItemStack> results = new ArrayList<>();
    public int calls;

    @Override
    public ItemStack createSkull(String name, String owner) {
        this.calls++;
        this.names.add(name);
        this.owners.add(owner);
        ItemStack result = mock(ItemStack.class);
        this.results.add(result);
        return result;
    }
}
