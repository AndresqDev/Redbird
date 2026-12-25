package me.qiooip.lazarus.modules.combattag.api;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface CombatTagAttackers {

    Player getAttacker(EntityDamageByEntityEvent event);
}
