package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarConquestZone;
import me.qiooip.lazarus.modules.lunarclient.api.LunarGames;
import org.bukkit.Location;
import org.bukkit.World.Environment;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeLunarGames implements LunarGames {

    public final Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
    public final Map<Environment, Location> exits = new EnumMap<>(Environment.class);
    public final Map<LunarConquestZone, Location> conquestCenters = new EnumMap<>(LunarConquestZone.class);
    public Location dtcLocation;
    public RuntimeException conquestFailure;
    public RuntimeException dtcFailure;
    public final List<LunarConquestZone> conquestLookups = new ArrayList<>();
    public int dtcLookups;

    @Override
    public Location worldSpawn(Environment environment) {
        return this.spawns.get(environment);
    }

    @Override
    public Location worldExit(Environment environment) {
        return this.exits.get(environment);
    }

    @Override
    public Location conquestZoneCenter(LunarConquestZone zone) {
        this.conquestLookups.add(zone);
        if(this.conquestFailure != null) throw this.conquestFailure;
        return this.conquestCenters.get(zone);
    }

    @Override
    public Location dtcLocation() {
        this.dtcLookups++;
        if(this.dtcFailure != null) throw this.dtcFailure;
        return this.dtcLocation;
    }
}
