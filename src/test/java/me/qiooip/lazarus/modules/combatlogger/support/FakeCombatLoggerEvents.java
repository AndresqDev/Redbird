package me.qiooip.lazarus.modules.combatlogger.support;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerEvents;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeCombatLoggerEvents implements CombatLoggerEvents {

    public boolean cancelled;
    public final List<Player> players = new ArrayList<>();

    @Override
    public boolean isSpawnCancelled(Player player) {
        this.players.add(player);
        return this.cancelled;
    }
}
