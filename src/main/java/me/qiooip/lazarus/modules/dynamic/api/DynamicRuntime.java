package me.qiooip.lazarus.modules.dynamic.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface DynamicRuntime {

    void resetWeatherDurations();

    void installListeners();

    boolean isSpigot18();

    void strikeLightningEffect(Player player, Location location);
}
