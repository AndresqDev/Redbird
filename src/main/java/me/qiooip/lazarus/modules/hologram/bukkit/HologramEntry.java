package me.qiooip.lazarus.modules.hologram.bukkit;

import org.bukkit.Location;

public final class HologramEntry {

    private int entityId;
    private String message;
    private Location location;

    public HologramEntry() {
    }

    public HologramEntry(int entityId, String message, Location location) {
        this.entityId = entityId;
        this.message = message;
        this.location = location;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Location getLocation() {
        return this.location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}
