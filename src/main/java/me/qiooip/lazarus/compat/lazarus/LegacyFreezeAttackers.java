package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.freeze.api.FreezeAttackers;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public final class LegacyFreezeAttackers implements FreezeAttackers {

    @Override
    public Player getAttacker(EntityDamageByEntityEvent event) {
        return PlayerUtils.getAttacker(event);
    }
}
