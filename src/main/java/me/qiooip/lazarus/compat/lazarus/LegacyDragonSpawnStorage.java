package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.dragon.api.DragonSpawnStorage;
import me.qiooip.lazarus.utils.LocationUtils;
import org.bukkit.Location;

public final class LegacyDragonSpawnStorage implements DragonSpawnStorage {

    @Override
    public Location load() {
        return LocationUtils.stringToLocation(Lazarus.getInstance().getUtilitiesFile()
            .getString("ENDER_DRAGON_SPAWN"));
    }

    @Override
    public void save(Location location) {
        ConfigFile utilities = Lazarus.getInstance().getUtilitiesFile();
        utilities.set("ENDER_DRAGON_SPAWN", LocationUtils.locationToString(location));
        utilities.save();
    }
}
