package me.qiooip.lazarus.modules.chatcontrol.api;

import org.bukkit.entity.Player;

public interface ChatControlCooldowns {

    boolean isActive(Player player, String name);

    String getTimeLeft(Player player, String name);

    void activate(Player player, String name, int delay);
}
