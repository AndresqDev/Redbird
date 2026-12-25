package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.api.DragonFactory;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public final class FakeDragonFactory implements DragonFactory {

    public int registerCalls;
    public RuntimeException registerFailure;
    public RuntimeException spawnFailure;
    public EnderDragon spawned;
    public final List<Location> spawnLocations = new ArrayList<>();
    public final List<LootData> spawnLoots = new ArrayList<>();
    public final List<String> spawnNames = new ArrayList<>();
    public final List<Integer> spawnHealths = new ArrayList<>();

    @Override
    public void register() {
        this.registerCalls++;
        if(this.registerFailure != null) {
            throw this.registerFailure;
        }
    }

    @Override
    public EnderDragon spawn(Location location, LootData loot, String name, int health) {
        this.spawnLocations.add(location);
        this.spawnLoots.add(loot);
        this.spawnNames.add(name);
        this.spawnHealths.add(health);
        if(this.spawnFailure != null) {
            throw this.spawnFailure;
        }
        return this.spawned;
    }
}
