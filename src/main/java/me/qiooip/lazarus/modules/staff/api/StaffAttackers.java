package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface StaffAttackers {

    Player getAttacker(EntityDamageByEntityEvent event);
}
