package me.qiooip.lazarus.modules.hologram.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface HologramPackets {

    void spawn(Player player, int entityId, Location location, String message);

    void teleport(Player player, int entityId, Location location);

    void updateMessage(Player player, int entityId, String message);

    void destroy(Player player, int entityId);
}
