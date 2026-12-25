package me.qiooip.lazarus.modules.goldenapple.api;

import org.bukkit.entity.Player;

public interface GoldenAppleTimers {

    boolean isNormalActive(Player player);

    void activateNormal(Player player);

    String normalTimeLeft(Player player);

    String normalDynamicTimeLeft(Player player);

    boolean isEnchantedActive(Player player);

    void activateEnchanted(Player player);

    String enchantedDynamicTimeLeft(Player player);
}
