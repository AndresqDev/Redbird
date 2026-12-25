package me.qiooip.lazarus.modules.potionlimiter.api;

import org.bukkit.potion.Potion;
import org.bukkit.potion.PotionEffect;

public interface PotionLimiterApi {

    boolean shouldNotCancelEffect(Potion potion);

    boolean shouldNotCancelEffect(PotionEffect effect);
}
