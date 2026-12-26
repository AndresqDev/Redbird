package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.sotw.api.SotwSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;

public final class LegacySotwSettings implements SotwSettings {

    @Override
    public int defaultTimeMinutes() {
        return Config.SOTW_DEFAULT_TIME;
    }

    @Override
    public boolean hidePlayersDefault() {
        return Config.SOTW_HIDE_PLAYERS;
    }

    @Override
    public boolean spawnMobsFromSpawnersOnly() {
        return Config.SOTW_SPAWN_MOBS_FROM_SPAWNERS_ONLY;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return Config.WORLD_SPAWNS.get(environment);
    }
}
