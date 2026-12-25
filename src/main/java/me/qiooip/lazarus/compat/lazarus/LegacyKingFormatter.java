package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.king.api.KingFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;
import org.bukkit.Location;

public final class LegacyKingFormatter implements KingFormatter {

    @Override
    public String formatLocationWithWorld(Location location) {
        return StringUtils.getLocationNameWithWorld(location);
    }

    @Override
    public String formatWorld(Location location) {
        return StringUtils.getWorldName(location);
    }

    @Override
    public String formatLocationWithoutY(Location location) {
        return StringUtils.getLocationNameWithoutY(location);
    }

    @Override
    public String formatDuration(long elapsedMillis) {
        if(elapsedMillis < 60000L) {
            return StringUtils.formatTime(elapsedMillis, FormatType.MILLIS_TO_SECONDS) + "s";
        } else if(elapsedMillis < 3600000L) {
            return StringUtils.formatTime(elapsedMillis, FormatType.MILLIS_TO_MINUTES);
        } else {
            return StringUtils.formatTime(elapsedMillis, FormatType.MILLIS_TO_HOURS);
        }
    }
}
