package me.qiooip.lazarus.modules.disenchant.support;

import me.qiooip.lazarus.modules.disenchant.api.DisenchantItems;
import org.bukkit.inventory.ItemStack;

public final class FakeDisenchantItems implements DisenchantItems {

    public ItemStack book;
    public int calls;

    @Override
    public ItemStack createBook() {
        this.calls++;
        return this.book;
    }
}
