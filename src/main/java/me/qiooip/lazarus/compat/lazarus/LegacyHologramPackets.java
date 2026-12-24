package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.hologram.api.HologramPackets;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyHologramPackets implements HologramPackets {

    @Override
    public void spawn(Player player, int entityId, Location location, String message) {
        NmsUtils.getInstance().sendHologramSpawnPacket(player, entityId, location, message);
    }

    @Override
    public void teleport(Player player, int entityId, Location location) {
        NmsUtils.getInstance().sendHologramTeleportPacket(player, entityId, location);
    }

    @Override
    public void updateMessage(Player player, int entityId, String message) {
        NmsUtils.getInstance().sendHologramMessagePacket(player, entityId, message);
    }

    @Override
    public void destroy(Player player, int entityId) {
        NmsUtils.getInstance().sendHologramDestroyPacket(player, entityId);
    }
}
