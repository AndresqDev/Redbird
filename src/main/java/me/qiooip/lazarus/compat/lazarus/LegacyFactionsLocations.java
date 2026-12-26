package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.FactionsLocations;
import me.qiooip.lazarus.utils.LocationUtils;
import org.bukkit.Location;

public final class LegacyFactionsLocations implements FactionsLocations {

    @Override
    public String locationToString(Location location) {
        return LocationUtils.locationToString(location);
    }

    @Override
    public Location stringToLocation(String locationString) {
        return LocationUtils.stringToLocation(locationString);
    }
}
