package me.qiooip.lazarus.modules.dragon.api;

import org.bukkit.Location;

public interface DragonFormatter {

    boolean isInteger(String value);

    String formatLocation(Location location);

    String formatLocationWithWorld(Location location);

    String formatSpawnPlaceholders(Location spawnLocation, String message);
}
