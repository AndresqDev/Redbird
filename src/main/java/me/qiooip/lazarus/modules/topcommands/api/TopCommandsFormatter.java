package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.Location;

public interface TopCommandsFormatter {

    String joinArray(String[] array, String delimiter, int start);

    String worldName(Location location);

    String locationName(Location location);

    boolean isInteger(String value);
}
