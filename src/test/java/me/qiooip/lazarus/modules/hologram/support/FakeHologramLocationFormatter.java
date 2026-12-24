package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramLocationFormatter;
import org.bukkit.Location;

public final class FakeHologramLocationFormatter implements HologramLocationFormatter {

    @Override
    public String withWorld(Location location) {
        return location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ()
            + " (" + location.getWorld().getName() + ")";
    }
}
