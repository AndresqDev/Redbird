package me.qiooip.lazarus.modules.potionlimiter.support;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterPotions;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;

import java.util.HashMap;
import java.util.Map;

public final class FakePotionLimiterPotions implements PotionLimiterPotions {

    public final Map<ItemStack, Potion> potions = new HashMap<>();
    public int calls;

    @Override
    public Potion fromItemStack(ItemStack item) {
        this.calls++;
        return this.potions.get(item);
    }
}
