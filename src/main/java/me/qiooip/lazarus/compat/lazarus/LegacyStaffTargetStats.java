package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staff.api.StaffTargetStats;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.Collection;

public final class LegacyStaffTargetStats implements StaffTargetStats {

    @Override
    public double health(Player target) {
        return target.getHealth();
    }

    @Override
    public int foodLevel(Player target) {
        return target.getFoodLevel();
    }

    @Override
    public int playTimeTicks(Player target) {
        return target.getStatistic(Statistic.PLAY_ONE_TICK);
    }

    @Override
    public Collection<PotionEffect> activePotionEffects(Player target) {
        return target.getActivePotionEffects();
    }
}
