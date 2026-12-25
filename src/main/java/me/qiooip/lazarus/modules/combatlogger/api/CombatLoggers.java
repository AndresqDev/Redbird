package me.qiooip.lazarus.modules.combatlogger.api;

import org.bukkit.World;
import org.bukkit.entity.Player;

public interface CombatLoggers {

    void registerType();

    CombatLoggerHandle spawn(World world, Player player);
}
