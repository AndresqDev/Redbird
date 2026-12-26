package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffcommands.api.StaffFormatting;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.World;
import org.bukkit.World.Environment;

public final class LegacyStaffCommandsFormatting implements StaffFormatting {

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }

    @Override
    public boolean isBoolean(String value) {
        return StringUtils.isBoolean(value);
    }

    @Override
    public String formatDurationWords(long duration) {
        return StringUtils.formatDurationWords(duration);
    }

    @Override
    public String worldName(Environment environment) {
        return StringUtils.getWorldName(environment);
    }

    @Override
    public String worldName(World world) {
        return StringUtils.getWorldName(world);
    }

    @Override
    public String capitalize(String value) {
        return StringUtils.capitalize(value);
    }

    @Override
    public String translate(String text) {
        return Color.translate(text);
    }
}
