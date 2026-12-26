package me.qiooip.lazarus.modules.factions.commands.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface FactionsCommandsFormatting {

    String translate(String value);

    boolean isAlphaNumeric(String value);

    boolean isDouble(String value);

    boolean isInteger(String value);

    int parseSeconds(String value);

    String formatDurationWords(long millis);

    String formatTimeSecondsToMinutes(long seconds);

    String joinArray(String[] array, String delimiter, int start);

    String locationNameWithoutY(Location location);

    String locationNameWithWorld(Location location);

    String locationNameWithWorldWithoutY(Location location);

    void teleportWithChunkLoad(Player player, Location location);
}
