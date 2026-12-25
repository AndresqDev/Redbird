package me.qiooip.lazarus.modules.spawnteleport.support;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;

import java.util.EnumMap;
import java.util.Map;

public final class FakeSpawnTeleportSettings implements SpawnTeleportSettings {

    public int spawnCreditsDelay = 10;
    public int kitmapDelay = 5;
    public boolean kitmapMode;
    public final Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
    public final Map<Environment, String> names = new EnumMap<>(Environment.class);

    public FakeSpawnTeleportSettings() {
        this.names.put(Environment.NORMAL, "world");
        this.names.put(Environment.NETHER, "world_nether");
        this.names.put(Environment.THE_END, "world_the_end");
    }

    @Override
    public int spawnCreditsDelay() {
        return this.spawnCreditsDelay;
    }

    @Override
    public int kitmapDelay() {
        return this.kitmapDelay;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return this.kitmapMode;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return this.spawns.get(environment);
    }

    @Override
    public Location normalSpawn() {
        return this.spawns.get(Environment.NORMAL);
    }

    @Override
    public String worldName(Environment environment) {
        return this.names.get(environment);
    }
}
