package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.modules.mountain.api.MountainClaims;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public final class FakeMountainClaims implements MountainClaims {

    public boolean removeResult = true;
    public final List<Location> locations = new ArrayList<>();

    @Override
    public boolean removeClaimAt(Location location) {
        this.locations.add(location);
        return this.removeResult;
    }
}
