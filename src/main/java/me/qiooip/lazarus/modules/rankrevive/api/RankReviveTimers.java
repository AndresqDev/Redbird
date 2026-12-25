package me.qiooip.lazarus.modules.rankrevive.api;

import org.bukkit.entity.Player;

public interface RankReviveTimers {

    boolean isActive(Player player);

    String dynamicTimeLeft(Player player);

    void activate(Player player, int seconds);
}
