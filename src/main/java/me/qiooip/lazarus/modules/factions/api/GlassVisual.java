package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.Location;
import org.bukkit.Material;

public final class GlassVisual {

    private final GlassKind kind;
    private final Location location;
    private final Material material;
    private final byte data;

    public GlassVisual(GlassKind kind, Location location, Material material, byte data) {
        this.kind = kind;
        this.location = location;
        this.material = material;
        this.data = data;
    }

    public GlassKind getKind() {
        return this.kind;
    }

    public Location getLocation() {
        return this.location;
    }

    public Material getMaterial() {
        return this.material;
    }

    public byte getData() {
        return this.data;
    }
}
