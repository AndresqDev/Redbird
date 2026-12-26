package me.qiooip.lazarus.modules.timers.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface TimersTeleport {

    void teleportWithChunkLoad(Player player, Location location);
}
