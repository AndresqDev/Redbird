package me.qiooip.lazarus.modules.display.api;

import org.bukkit.Location;

public interface DisplayFormatting {

    String translate(String value);

    String formatMillis(long millis);

    String getLocationName(Location location);

    String getLocationNameWithoutY(Location location);

    String getWorldName(Location location);
}
