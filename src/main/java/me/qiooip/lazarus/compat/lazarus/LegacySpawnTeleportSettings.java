package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportSettings;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;
import org.bukkit.World.Environment;

public final class LegacySpawnTeleportSettings implements SpawnTeleportSettings {

    @Override
    public int spawnCreditsDelay() {
        return Config.SPAWN_CREDITS_SPAWN_TELEPORT_DELAY;
    }

    @Override
    public int kitmapDelay() {
        return Config.KITMAP_SPAWN_TELEPORT_DELAY;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return Config.WORLD_SPAWNS.get(environment);
    }

    @Override
    public Location normalSpawn() {
        return Config.WORLD_SPAWNS.get(Environment.NORMAL);
    }

    @Override
    public String worldName(Environment environment) {
        return StringUtils.getWorldName(environment);
    }
}
