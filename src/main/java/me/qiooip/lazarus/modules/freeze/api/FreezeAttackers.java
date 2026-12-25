package me.qiooip.lazarus.modules.freeze.api;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface FreezeAttackers {

    Player getAttacker(EntityDamageByEntityEvent event);
}
