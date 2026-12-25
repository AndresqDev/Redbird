package me.qiooip.lazarus.modules.combattag.api;

import org.bukkit.entity.Player;

public interface CombatTagTimers {

    boolean isActive(Player player);

    void activate(Player player);

    void cancel(Player player);
}
