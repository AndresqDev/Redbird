package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;

public interface StaffTargetStats {

    double health(Player target);

    int foodLevel(Player target);

    int playTimeTicks(Player target);

    Collection<PotionEffect> activePotionEffects(Player target);
}
