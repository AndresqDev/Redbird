package me.qiooip.lazarus.modules.staffcommands.api;

import org.bukkit.World;
import org.bukkit.World.Environment;

public interface StaffFormatting {

    int parseSeconds(String value);

    boolean isInteger(String value);

    boolean isBoolean(String value);

    String formatDurationWords(long duration);

    String worldName(Environment environment);

    String worldName(World world);

    String capitalize(String value);

    String translate(String text);
}
