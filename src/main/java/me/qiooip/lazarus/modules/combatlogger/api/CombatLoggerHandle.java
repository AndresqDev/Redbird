package me.qiooip.lazarus.modules.combatlogger.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface CombatLoggerHandle {

    void removeCombatLogger();

    float getCombatLoggerHealth();

    Location getCombatLoggerLocation();

    void handleEffectChanges(Player player);
}
