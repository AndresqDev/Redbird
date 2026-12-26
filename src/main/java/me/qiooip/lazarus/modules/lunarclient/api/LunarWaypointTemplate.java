package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.Location;

import java.awt.Color;

public final class LunarWaypointTemplate {

    private String name;
    private int rgbColor;
    private boolean forced;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getRgbColor() {
        return this.rgbColor;
    }

    public boolean isForced() {
        return this.forced;
    }

    public void setForced(boolean forced) {
        this.forced = forced;
    }

    public void setRgbColor(String colorString) {
        this.rgbColor = Color.decode(colorString).getRGB();
    }

    public LunarWaypoint createWaypoint(Location location, String replace) {
        return new LunarWaypoint(this.name.replace("<name>", replace), location, this.rgbColor, this.forced);
    }

    public LunarWaypoint createWaypoint(Location location) {
        return new LunarWaypoint(this.name, location, this.rgbColor, this.forced);
    }
}
