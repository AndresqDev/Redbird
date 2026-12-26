package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsFormatting;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.LocationUtils;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyFactionsCommandsFormatting implements FactionsCommandsFormatting {

    @Override
    public String translate(String value) {
        return Color.translate(value);
    }

    @Override
    public boolean isAlphaNumeric(String value) {
        return StringUtils.isAlphaNumeric(value);
    }

    @Override
    public boolean isDouble(String value) {
        return StringUtils.isDouble(value);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }

    @Override
    public String formatDurationWords(long millis) {
        return StringUtils.formatDurationWords(millis);
    }

    @Override
    public String formatTimeSecondsToMinutes(long seconds) {
        return StringUtils.formatTime(seconds, StringUtils.FormatType.SECONDS_TO_MINUTES);
    }

    @Override
    public String joinArray(String[] array, String delimiter, int start) {
        return StringUtils.joinArray(array, delimiter, start);
    }

    @Override
    public String locationNameWithoutY(Location location) {
        return StringUtils.getLocationNameWithoutY(location);
    }

    @Override
    public String locationNameWithWorld(Location location) {
        return StringUtils.getLocationNameWithWorld(location);
    }

    @Override
    public String locationNameWithWorldWithoutY(Location location) {
        return StringUtils.getLocationNameWithWorldWithoutY(location);
    }

    @Override
    public void teleportWithChunkLoad(Player player, Location location) {
        LocationUtils.teleportWithChunkLoad(player, location);
    }
}
