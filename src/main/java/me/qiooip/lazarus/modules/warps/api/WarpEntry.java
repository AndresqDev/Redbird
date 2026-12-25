package me.qiooip.lazarus.modules.warps.api;

import org.bukkit.Location;

public final class WarpEntry {

    private final String name;
    private final Location location;

    public WarpEntry(String name, Location location) {
        this.name = name;
        this.location = location;
    }

    public String getName() {
        return this.name;
    }

    public Location getLocation() {
        return this.location;
    }
}
