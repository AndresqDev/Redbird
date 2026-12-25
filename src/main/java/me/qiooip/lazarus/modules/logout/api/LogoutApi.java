package me.qiooip.lazarus.modules.logout.api;

import org.bukkit.entity.Player;

public interface LogoutApi {

    boolean isActive(Player player);

    void activate(Player player);

    void cancel(Player player);
}
