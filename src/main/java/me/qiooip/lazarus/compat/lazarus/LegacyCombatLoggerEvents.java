package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.handlers.event.CombatLoggerSpawnEvent;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerEvents;
import org.bukkit.entity.Player;

public final class LegacyCombatLoggerEvents implements CombatLoggerEvents {

    @Override
    public boolean isSpawnCancelled(Player player) {
        return new CombatLoggerSpawnEvent(player).isCancelled();
    }
}
