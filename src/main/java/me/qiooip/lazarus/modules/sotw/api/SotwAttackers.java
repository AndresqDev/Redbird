package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface SotwAttackers {

    Player getAttacker(EntityDamageByEntityEvent event);
}
