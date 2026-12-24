package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.hologram.api.HologramLocationFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;

public final class LegacyHologramLocationFormatter implements HologramLocationFormatter {

    @Override
    public String withWorld(Location location) {
        return StringUtils.getLocationNameWithWorld(location);
    }
}
