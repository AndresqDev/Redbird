package me.qiooip.lazarus.modules.enderpearl.api;

import org.bukkit.entity.Player;

public interface EnderPearlTimers {

    boolean isActive(Player player);

    String timeLeft(Player player);

    void activate(Player player, int delay);

    void cancel(Player player);
}
