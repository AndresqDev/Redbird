package me.qiooip.lazarus.modules.spawnteleport.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface SpawnTeleportTimers {

    boolean isActive(Player player);

    void activate(Player player, int delay, Location location);

    void activate(Player player, int delay, Location location, Runnable callable);

    void cancel(Player player);
}
