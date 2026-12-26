package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

public interface PvpNms {

    void addPotionEffect(Player player, PotionEffect effect);

    PotionEffect getPotionEffect(Player player, PotionEffectType type);

    void removeInfinitePotionEffect(Player player, PotionEffect effect);

    void updateArmor(Player player, boolean remove);

    void updateArmorFor(Player viewer, Player target, boolean remove);

    Set<Material> exoticBoneClickables();
}
