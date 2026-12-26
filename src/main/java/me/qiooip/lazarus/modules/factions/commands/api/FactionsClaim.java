package me.qiooip.lazarus.modules.factions.commands.api;

import me.qiooip.lazarus.factions.Faction;
import org.bukkit.Location;

public interface FactionsClaim {

    Faction getOwner();

    String getWorldName();

    int getMinX();

    int getMaxX();

    int getMinZ();

    int getMaxZ();

    boolean contains(Location location);

    Location getCenter();

    Location getMinimumPoint();

    Location getMaximumPoint();

    default int sizeX() {
        return Math.abs(this.getMaxX() - this.getMinX());
    }

    default int sizeZ() {
        return Math.abs(this.getMaxZ() - this.getMinZ());
    }
}
