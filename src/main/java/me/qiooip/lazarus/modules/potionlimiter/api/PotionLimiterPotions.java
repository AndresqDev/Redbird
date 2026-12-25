package me.qiooip.lazarus.modules.potionlimiter.api;

import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.Potion;

public interface PotionLimiterPotions {

    Potion fromItemStack(ItemStack item);
}
