package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.Location;

public interface FactionsLocations {

    String locationToString(Location location);

    Location stringToLocation(String locationString);
}
