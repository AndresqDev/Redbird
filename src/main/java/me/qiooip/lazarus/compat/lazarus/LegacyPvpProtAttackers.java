package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtAttackers;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class LegacyPvpProtAttackers implements PvpProtAttackers {

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        return PlayerUtils.getAttacker(event);
    }
}
