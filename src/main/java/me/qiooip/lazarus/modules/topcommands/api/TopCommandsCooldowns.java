package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.entity.Player;

public interface TopCommandsCooldowns {

    Cooldown cooldown();

    interface Cooldown {

        boolean isActive(Player player, String name);

        String timeLeft(Player player, String name);

        void activate(Player player, String name, int delay, String message);
    }
}
