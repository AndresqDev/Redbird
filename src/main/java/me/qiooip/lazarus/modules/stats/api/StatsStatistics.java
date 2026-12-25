package me.qiooip.lazarus.modules.stats.api;

import org.bukkit.Material;
import org.bukkit.entity.Player;

public interface StatsStatistics {

    void decreaseMined(Player player, Material material);
}
