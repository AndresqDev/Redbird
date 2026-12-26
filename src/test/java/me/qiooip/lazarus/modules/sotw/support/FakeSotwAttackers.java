package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwAttackers;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class FakeSotwAttackers implements SotwAttackers {

    public Player attacker;
    public int calls;

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        this.calls++;
        return this.attacker;
    }
}
