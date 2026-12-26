package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.Location;
import org.bukkit.World.Environment;

public interface SotwSettings {

    int defaultTimeMinutes();

    boolean hidePlayersDefault();

    boolean spawnMobsFromSpawnersOnly();

    Location worldSpawn(Environment environment);
}
