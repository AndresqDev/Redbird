package me.qiooip.lazarus.modules.autosmelt.api;

import org.bukkit.Material;
import org.bukkit.entity.Player;

public interface AutoSmeltStatistics {

    void increaseMineBlock(Player player, Material material);
}
