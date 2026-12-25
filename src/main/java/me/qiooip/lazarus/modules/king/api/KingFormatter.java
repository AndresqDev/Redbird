package me.qiooip.lazarus.modules.king.api;

import org.bukkit.Location;

public interface KingFormatter {

    String formatLocationWithWorld(Location location);

    String formatWorld(Location location);

    String formatLocationWithoutY(Location location);

    String formatDuration(long elapsedMillis);
}
