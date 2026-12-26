package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;

public final class LegacyDisplayFormatting implements DisplayFormatting {

    @Override
    public String translate(String value) {
        return Color.translate(value);
    }

    @Override
    public String formatMillis(long millis) {
        return StringUtils.formatMillis(millis);
    }

    @Override
    public String getLocationName(Location location) {
        return StringUtils.getLocationName(location);
    }

    @Override
    public String getLocationNameWithoutY(Location location) {
        return StringUtils.getLocationNameWithoutY(location);
    }

    @Override
    public String getWorldName(Location location) {
        return StringUtils.getWorldName(location);
    }
}
