package me.qiooip.lazarus.modules.display.api;

import org.bukkit.entity.Player;

import java.util.Map;

public interface ScoreboardAbilities {

    boolean isGlobalCooldownActive(Player player);

    String globalCooldownTimeLeft(Player player);

    Map<String, String> activeAbilities(Player player);
}
