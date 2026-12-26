package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.entity.Player;

public interface DynamicTimers {

    boolean isCommandCooldownActive(Player player);

    void activateCommandCooldown(Player player, int seconds);
}
