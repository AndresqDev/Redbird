package me.qiooip.lazarus.modules.chat.api;

import org.bukkit.entity.Player;

public interface ChatCooldown {

    boolean isActive(Player player, String name);

    String getTimeLeft(Player player, String name);

    void activate(Player player, String name, int delay, String message);
}
