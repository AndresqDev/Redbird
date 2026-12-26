package me.qiooip.lazarus.lunarclient.waypoint;

import com.lunarclient.bukkitapi.object.LCWaypoint;
import org.bukkit.Location;

import java.awt.Color;

public class LunarClientWaypoint {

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

    public LCWaypoint createWaypoint(Location location, String replace) {
        return new LCWaypoint(this.name.replace("<name>", replace), location, this.rgbColor, this.forced);
    }

    public LCWaypoint createWaypoint(Location location) {
        return new LCWaypoint(this.name, location, this.rgbColor, this.forced);
    }
}
