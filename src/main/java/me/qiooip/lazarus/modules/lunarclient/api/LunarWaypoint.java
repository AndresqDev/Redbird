package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.Location;

import java.util.Objects;

public final class LunarWaypoint {

    private final String name;
    private final Location location;
    private final int rgbColor;
    private final boolean forced;

    public LunarWaypoint(String name, Location location, int rgbColor, boolean forced) {
        Location source = Objects.requireNonNull(location, "location");
        Location copy = source.clone();
        this.name = name;
        this.location = copy == null ? source : copy;
        this.rgbColor = rgbColor;
        this.forced = forced;
    }

    public String getName() {
        return this.name;
    }

    public Location getLocation() {
        return this.location;
    }

    public int getRgbColor() {
        return this.rgbColor;
    }

    public boolean isForced() {
        return this.forced;
    }
}
