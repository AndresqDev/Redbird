package me.qiooip.lazarus.modules.crowbar.support;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestCrowbarItem {

    private final ItemStack item;
    private final ItemMeta meta;

    public TestCrowbarItem(Material type, String displayName, String... lore) {
        this.item = mock(ItemStack.class);
        this.meta = mock(ItemMeta.class);
        when(this.item.getType()).thenReturn(type);
        when(this.item.getItemMeta()).thenReturn(this.meta);
        when(this.meta.hasDisplayName()).thenReturn(displayName != null);
        when(this.meta.getDisplayName()).thenReturn(displayName);
        List<String> lines = new ArrayList<>(Arrays.asList(lore));
        when(this.meta.getLore()).thenReturn(lines);
    }

    public ItemStack item() {
        return this.item;
    }

    public ItemMeta meta() {
        return this.meta;
    }
}
