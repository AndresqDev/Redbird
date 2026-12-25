package me.qiooip.lazarus.modules.combatlogger.api;

import org.bukkit.entity.Player;

public interface CombatLoggerProtections {

    boolean isZeroHealth(Player player);

    boolean isPvpProtectionActive(Player player);

    boolean isUnderSotwProtection(Player player);

    boolean isInStaffModeOrVanished(Player player);

    boolean isSafezone(Player player);
}
