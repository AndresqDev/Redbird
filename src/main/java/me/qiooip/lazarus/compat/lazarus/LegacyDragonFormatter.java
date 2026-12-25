package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.Placeholder;
import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;

public final class LegacyDragonFormatter implements DragonFormatter {

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }

    @Override
    public String formatLocation(Location location) {
        return StringUtils.getLocationName(location);
    }

    @Override
    public String formatLocationWithWorld(Location location) {
        return StringUtils.getLocationNameWithWorld(location);
    }

    @Override
    public String formatSpawnPlaceholders(Location spawnLocation, String message) {
        return Placeholder.EnderDragonReplacer.parse(spawnLocation, message);
    }
}
