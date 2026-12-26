package me.qiooip.lazarus.modules.basecommands.api;

import org.bukkit.entity.Player;

public interface BaseCommandsVitals {

    double maxHealth(Player player);

    void setHealth(Player player, double health);
}
