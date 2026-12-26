package me.qiooip.lazarus.modules.pvpprot.api;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public interface PvpProtAttackers {

    Player getAttacker(EntityDamageByEntityEvent event);
}
