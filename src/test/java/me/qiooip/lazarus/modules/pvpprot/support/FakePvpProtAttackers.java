package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtAttackers;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class FakePvpProtAttackers implements PvpProtAttackers {

    public Player attacker;
    public int calls;

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        this.calls++;
        return this.attacker;
    }
}
