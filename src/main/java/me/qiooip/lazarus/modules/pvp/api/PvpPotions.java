package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public interface PvpPotions {

    void addPotionEffect(Player player, PotionEffect effect);

    void removePlayerEffect(Player player, PotionEffectType type);

    boolean hasActivePvpClass(Player player);
}
