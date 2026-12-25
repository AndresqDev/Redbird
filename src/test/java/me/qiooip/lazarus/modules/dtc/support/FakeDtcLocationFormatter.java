package me.qiooip.lazarus.modules.dtc.support;

import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import org.bukkit.Location;

public final class FakeDtcLocationFormatter implements DtcLocationFormatter {

    @Override
    public String formatLocation(Location location) {
        return location.getWorld().getName() + ":" + location.getBlockX() + ","
            + location.getBlockY() + "," + location.getBlockZ();
    }

    @Override
    public String formatDurationWords(long millis) {
        return "D" + millis;
    }
}
