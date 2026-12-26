package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.entity.Player;

public interface GlassTimers {

    boolean isCombatTagActive(Player player);

    boolean isPvpProtActive(Player player);
}
