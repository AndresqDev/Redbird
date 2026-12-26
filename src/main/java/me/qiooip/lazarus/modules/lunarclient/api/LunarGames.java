package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.Location;
import org.bukkit.World.Environment;

public interface LunarGames {

    Location worldSpawn(Environment environment);

    Location worldExit(Environment environment);

    Location conquestZoneCenter(LunarConquestZone zone);

    Location dtcLocation();
}
