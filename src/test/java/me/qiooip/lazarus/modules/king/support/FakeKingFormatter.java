package me.qiooip.lazarus.modules.king.support;

import me.qiooip.lazarus.modules.king.api.KingFormatter;
import org.bukkit.Location;

public final class FakeKingFormatter implements KingFormatter {

    @Override
    public String formatLocationWithWorld(Location location) {
        return location.getWorld().getName() + ":" + location.getBlockX() + "," + location.getBlockY()
            + "," + location.getBlockZ();
    }

    @Override
    public String formatWorld(Location location) {
        return location.getWorld().getName();
    }

    @Override
    public String formatLocationWithoutY(Location location) {
        return location.getBlockX() + "," + location.getBlockZ();
    }

    @Override
    public String formatDuration(long elapsedMillis) {
        return "D" + elapsedMillis;
    }
}
