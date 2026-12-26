package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersTeleport;
import me.qiooip.lazarus.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyTimersTeleport implements TimersTeleport {

    @Override
    public void teleportWithChunkLoad(Player player, Location location) {
        LocationUtils.teleportWithChunkLoad(player, location);
    }
}
