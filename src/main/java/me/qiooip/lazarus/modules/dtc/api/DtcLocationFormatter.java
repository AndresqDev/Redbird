package me.qiooip.lazarus.modules.dtc.api;

import org.bukkit.Location;

public interface DtcLocationFormatter {

    String formatLocation(Location location);

    String formatDurationWords(long millis);
}
