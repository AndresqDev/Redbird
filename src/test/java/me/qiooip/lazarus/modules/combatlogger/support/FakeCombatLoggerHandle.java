package me.qiooip.lazarus.modules.combatlogger.support;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeCombatLoggerHandle implements CombatLoggerHandle {

    public float health = 12.5F;
    public Location location;
    public int removeCalls;
    public final List<Player> effectPlayers = new ArrayList<>();

    @Override
    public void removeCombatLogger() {
        this.removeCalls++;
    }

    @Override
    public float getCombatLoggerHealth() {
        return this.health;
    }

    @Override
    public Location getCombatLoggerLocation() {
        return this.location;
    }

    @Override
    public void handleEffectChanges(Player player) {
        this.effectPlayers.add(player);
    }
}
