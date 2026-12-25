package me.qiooip.lazarus.modules.dragon.api;

import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import org.bukkit.Location;

public interface DragonFactory {

    void register();

    EnderDragon spawn(Location location, LootData loot, String name, int health);
}
