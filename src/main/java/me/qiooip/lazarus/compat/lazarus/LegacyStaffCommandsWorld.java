package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.handlers.event.ExitSetEvent;
import me.qiooip.lazarus.handlers.event.SpawnSetEvent;
import me.qiooip.lazarus.modules.staffcommands.api.StaffWorld;
import me.qiooip.lazarus.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

public final class LegacyStaffCommandsWorld implements StaffWorld {

    @Override
    public Location worldExit(Environment environment) {
        return Config.WORLD_EXITS.get(environment);
    }

    @Override
    public void setWorldExit(Environment environment, Location location) {
        Config.WORLD_EXITS.put(environment, location);
    }

    @Override
    public void fireExitSet(Player player, Environment environment, Location location) {
        new ExitSetEvent(player, environment, location);
    }

    @Override
    public void saveExit(String world, Location location) {
        Lazarus.getInstance().getUtilitiesFile().set(world + "_EXIT", LocationUtils.locationToString(location));
        Lazarus.getInstance().getUtilitiesFile().save();
    }

    @Override
    public void setWorldSpawn(Environment environment, Location location) {
        Config.WORLD_SPAWNS.put(environment, location);
    }

    @Override
    public void fireSpawnSet(Player player, Environment environment, Location location) {
        new SpawnSetEvent(player, environment, location);
    }

    @Override
    public void saveSpawn(String world, Location location) {
        Lazarus.getInstance().getUtilitiesFile().set(world + "_SPAWN", LocationUtils.locationToString(location));
        Lazarus.getInstance().getUtilitiesFile().save();
    }
}
