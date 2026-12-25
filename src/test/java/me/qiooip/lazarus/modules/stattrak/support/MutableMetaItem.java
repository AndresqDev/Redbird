package me.qiooip.lazarus.modules.stattrak.support;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class MutableMetaItem {

    private final ItemStack item;
    private final ItemMeta meta;
    private List<String> lore;
    public int setItemMetaCalls;
    public int setLoreCalls;

    public MutableMetaItem(Material material, List<String> initialLore) {
        this.item = mock(ItemStack.class);
        this.meta = mock(ItemMeta.class);
        this.lore = initialLore == null ? null : new ArrayList<>(initialLore);

        when(this.item.getType()).thenReturn(material);
        when(this.item.getItemMeta()).thenReturn(this.meta);
        when(this.meta.hasLore()).thenAnswer(invocation -> this.lore != null);
        when(this.meta.getLore()).thenAnswer(invocation -> this.lore);
        doAnswer(invocation -> {
            this.setLoreCalls++;
            List<String> value = invocation.getArgument(0);
            this.lore = value == null ? null : new ArrayList<>(value);
            return null;
        }).when(this.meta).setLore(any());
        doAnswer(invocation -> {
            this.setItemMetaCalls++;
            return true;
        }).when(this.item).setItemMeta(this.meta);
    }

    public ItemStack item() {
        return this.item;
    }

    public ItemMeta meta() {
        return this.meta;
    }

    public List<String> lore() {
        return this.lore == null ? null : new ArrayList<>(this.lore);
    }

    public void lore(List<String> value) {
        this.lore = value == null ? null : new ArrayList<>(value);
    }
}
