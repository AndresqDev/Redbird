package me.qiooip.lazarus.modules.sotw.api;

import org.bukkit.Location;

public interface SotwClaims {

    boolean isSameFaction(Location from, Location to);

    boolean isSafezone(Location location);
}
