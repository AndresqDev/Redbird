package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public interface GlassWorld {

    boolean isChunkLoaded(Location location);

    void getChunkAtAsync(Location location, Runnable callback);

    Material blockType(Location location);

    byte blockData(Location location);

    void sendBlockChange(Player player, Location location, Material material, byte data);
}
