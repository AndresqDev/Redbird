package me.qiooip.lazarus.modules.combatlogger.api;

import org.bukkit.entity.Player;

public interface CombatLoggerMetadata {

    void removeLoginLogoutMetadata(Player player);

    boolean hasLogoutMetadata(Player player);

    void removeLogoutMetadata(Player player);
}
