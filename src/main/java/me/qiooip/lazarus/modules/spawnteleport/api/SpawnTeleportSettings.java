package me.qiooip.lazarus.modules.spawnteleport.api;

import org.bukkit.Location;
import org.bukkit.World.Environment;

public interface SpawnTeleportSettings {

    int spawnCreditsDelay();

    int kitmapDelay();

    boolean kitmapModeEnabled();

    Location worldSpawn(Environment environment);

    Location normalSpawn();

    String worldName(Environment environment);
}
