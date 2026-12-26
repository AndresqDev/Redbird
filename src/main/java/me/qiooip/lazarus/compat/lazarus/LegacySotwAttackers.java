package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwAttackers;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class LegacySotwAttackers implements SotwAttackers {

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        return PlayerUtils.getAttacker(event);
    }
}
