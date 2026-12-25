package me.qiooip.lazarus.modules.warps.support;

import me.qiooip.lazarus.modules.warps.api.WarpFormatter;
import org.bukkit.World;

public final class FakeWarpFormatter implements WarpFormatter {

    @Override
    public String capitalize(String value) {
        return String.valueOf(value.charAt(0)).toUpperCase() + value.substring(1);
    }

    @Override
    public String formatWorld(World world) {
        return "W:" + world.getName();
    }
}
