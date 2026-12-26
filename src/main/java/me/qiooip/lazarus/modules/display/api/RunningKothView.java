package me.qiooip.lazarus.modules.display.api;

import org.bukkit.Location;

public interface RunningKothView {

    String scoreboardEntry();

    String kothName();

    String coloredName();

    String capTimeLeft();

    Location capzoneCenter();
}
