package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.World;

public final class LegacyWarpFormatter implements WarpFormatter {

    @Override
    public String capitalize(String value) {
        return StringUtils.capitalize(value);
    }

    @Override
    public String formatWorld(World world) {
        return StringUtils.getWorldName(world);
    }
}
