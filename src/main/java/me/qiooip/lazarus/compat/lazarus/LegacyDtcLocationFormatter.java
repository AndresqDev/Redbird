package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dtc.api.DtcLocationFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;

public final class LegacyDtcLocationFormatter implements DtcLocationFormatter {

    @Override
    public String formatLocation(Location location) {
        return StringUtils.getLocationNameWithWorld(location);
    }

    @Override
    public String formatDurationWords(long millis) {
        return StringUtils.formatDurationWords(millis);
    }
}
