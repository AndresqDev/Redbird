package me.qiooip.lazarus.modules.staffcommands.api;

import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

public interface StaffWorld {

    Location worldExit(Environment environment);

    void setWorldExit(Environment environment, Location location);

    void fireExitSet(Player player, Environment environment, Location location);

    void saveExit(String world, Location location);

    void setWorldSpawn(Environment environment, Location location);

    void fireSpawnSet(Player player, Environment environment, Location location);

    void saveSpawn(String world, Location location);
}
