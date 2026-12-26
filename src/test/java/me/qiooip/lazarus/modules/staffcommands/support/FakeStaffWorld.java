package me.qiooip.lazarus.modules.staffcommands.support;

import me.qiooip.lazarus.modules.staffcommands.api.StaffWorld;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeStaffWorld implements StaffWorld {

    public final Map<Environment, Location> exits = new EnumMap<>(Environment.class);
    public final Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
    public final List<String> trace = new ArrayList<>();
    public final Map<String, Location> savedExits = new java.util.HashMap<>();
    public final Map<String, Location> savedSpawns = new java.util.HashMap<>();
    public Player lastExitPlayer;
    public Player lastSpawnPlayer;

    @Override
    public Location worldExit(Environment environment) {
        this.trace.add("worldExit:" + environment.name());
        return this.exits.get(environment);
    }

    @Override
    public void setWorldExit(Environment environment, Location location) {
        this.trace.add("setWorldExit:" + environment.name());
        this.exits.put(environment, location);
    }

    @Override
    public void fireExitSet(Player player, Environment environment, Location location) {
        this.trace.add("fireExitSet:" + environment.name());
        this.lastExitPlayer = player;
    }

    @Override
    public void saveExit(String world, Location location) {
        this.trace.add("saveExit:" + world);
        this.savedExits.put(world, location);
    }

    @Override
    public void setWorldSpawn(Environment environment, Location location) {
        this.trace.add("setWorldSpawn:" + environment.name());
        this.spawns.put(environment, location);
    }

    @Override
    public void fireSpawnSet(Player player, Environment environment, Location location) {
        this.trace.add("fireSpawnSet:" + environment.name());
        this.lastSpawnPlayer = player;
    }

    @Override
    public void saveSpawn(String world, Location location) {
        this.trace.add("saveSpawn:" + world);
        this.savedSpawns.put(world, location);
    }
}
