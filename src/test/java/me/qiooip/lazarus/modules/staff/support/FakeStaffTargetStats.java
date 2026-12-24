package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffTargetStats;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class FakeStaffTargetStats implements StaffTargetStats {

    public double health = 20.0D;
    public int foodLevel = 20;
    public int playTimeTicks;
    public final List<PotionEffect> effects = new ArrayList<>();

    @Override
    public double health(Player target) {
        return this.health;
    }

    @Override
    public int foodLevel(Player target) {
        return this.foodLevel;
    }

    @Override
    public int playTimeTicks(Player target) {
        return this.playTimeTicks;
    }

    @Override
    public Collection<PotionEffect> activePotionEffects(Player target) {
        return new ArrayList<>(this.effects);
    }
}
