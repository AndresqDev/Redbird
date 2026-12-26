package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.entity.Player;

public interface DynamicProfiles {

    void updateLastLocation(Player player);

    void updateDeathStats(Player player, String deathMessage);

    void updateKillStats(Player killer, String deathMessage);
}
