package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffAttackers;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.HashMap;
import java.util.Map;

public final class FakeStaffAttackers implements StaffAttackers {

    private final Map<Entity, Player> attackers = new HashMap<>();

    public FakeStaffAttackers map(Entity damager, Player attacker) {
        this.attackers.put(damager, attacker);
        return this;
    }

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        return this.attackers.get(event.getDamager());
    }
}
