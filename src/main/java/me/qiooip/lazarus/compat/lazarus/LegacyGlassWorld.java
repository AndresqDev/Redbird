package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.GlassWorld;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public final class LegacyGlassWorld implements GlassWorld {

    @Override
    public boolean isChunkLoaded(Location location) {
        return location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    @Override
    public void getChunkAtAsync(Location location, Runnable callback) {
        location.getWorld().getChunkAtAsync(location.getBlockX() >> 4, location.getBlockZ() >> 4,
            chunk -> callback.run());
    }

    @Override
    public Material blockType(Location location) {
        return location.getBlock().getType();
    }

    @Override
    public byte blockData(Location location) {
        return location.getBlock().getData();
    }

    @Override
    public void sendBlockChange(Player player, Location location, Material material, byte data) {
        player.sendBlockChange(location, material, data);
    }
}
