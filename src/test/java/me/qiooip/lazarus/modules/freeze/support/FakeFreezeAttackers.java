package me.qiooip.lazarus.modules.freeze.support;

import me.qiooip.lazarus.modules.freeze.api.FreezeAttackers;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class FakeFreezeAttackers implements FreezeAttackers {

    public Player attacker;

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        return this.attacker;
    }
}
