package me.qiooip.lazarus.modules.logout.api;

import org.bukkit.entity.Player;

public interface LogoutTimers {

    boolean isActive(Player player);

    void cancel(Player player);

    void activate(Player player);
}
