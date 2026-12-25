package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterPotions;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;

public final class LegacyPotionLimiterPotions implements PotionLimiterPotions {

    @Override
    public Potion fromItemStack(ItemStack item) {
        return Potion.fromItemStack(item);
    }
}
