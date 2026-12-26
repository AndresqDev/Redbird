package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;

public final class LegacyTopCommandsFormatter implements TopCommandsFormatter {

    @Override
    public String joinArray(String[] array, String delimiter, int start) {
        return StringUtils.joinArray(array, delimiter, start);
    }

    @Override
    public String worldName(Location location) {
        return StringUtils.getWorldName(location);
    }

    @Override
    public String locationName(Location location) {
        return StringUtils.getLocationName(location);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }
}
