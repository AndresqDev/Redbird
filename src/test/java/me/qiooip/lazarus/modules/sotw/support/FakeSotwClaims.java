package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwClaims;
import org.bukkit.Location;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

public final class FakeSotwClaims implements SotwClaims {

    public final Set<Location> safezones = Collections.newSetFromMap(new IdentityHashMap<>());
    public boolean sameFaction = true;
    public int sameFactionCalls;
    public int safezoneCalls;
    public Location lastFrom;
    public Location lastTo;
    public Location lastSafezoneLocation;

    @Override
    public boolean isSameFaction(Location from, Location to) {
        this.sameFactionCalls++;
        this.lastFrom = from;
        this.lastTo = to;
        return this.sameFaction;
    }

    @Override
    public boolean isSafezone(Location location) {
        this.safezoneCalls++;
        this.lastSafezoneLocation = location;
        return this.safezones.contains(location);
    }
}
