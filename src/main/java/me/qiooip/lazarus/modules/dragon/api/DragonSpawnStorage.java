package me.qiooip.lazarus.modules.dragon.api;

import org.bukkit.Location;

public interface DragonSpawnStorage {

    Location load();

    void save(Location location);
}
