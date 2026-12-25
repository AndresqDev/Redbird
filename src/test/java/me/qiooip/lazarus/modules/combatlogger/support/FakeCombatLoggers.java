package me.qiooip.lazarus.modules.combatlogger.support;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggers;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeCombatLoggers implements CombatLoggers {

    public int registerCalls;
    public CombatLoggerHandle nextHandle;
    public final List<Spawn> spawns = new ArrayList<>();

    @Override
    public void registerType() {
        this.registerCalls++;
    }

    @Override
    public CombatLoggerHandle spawn(World world, Player player) {
        this.spawns.add(new Spawn(world, player));
        return this.nextHandle;
    }

    public static final class Spawn {

        public final World world;
        public final Player player;

        private Spawn(World world, Player player) {
            this.world = world;
            this.player = player;
        }
    }
}
