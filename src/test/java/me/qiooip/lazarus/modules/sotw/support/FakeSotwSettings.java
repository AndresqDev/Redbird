package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;

import java.util.EnumMap;
import java.util.Map;

public final class FakeSotwSettings implements SotwSettings {

    public int defaultMinutes = 2;
    public boolean hidePlayersDefault = true;
    public boolean spawnersOnly = true;
    public final Map<Environment, Location> spawns = new EnumMap<>(Environment.class);

    @Override
    public int defaultTimeMinutes() {
        return this.defaultMinutes;
    }

    @Override
    public boolean hidePlayersDefault() {
        return this.hidePlayersDefault;
    }

    @Override
    public boolean spawnMobsFromSpawnersOnly() {
        return this.spawnersOnly;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return this.spawns.get(environment);
    }
}
