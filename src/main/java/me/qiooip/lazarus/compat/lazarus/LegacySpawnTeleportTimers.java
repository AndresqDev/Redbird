package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.TeleportTimer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacySpawnTeleportTimers implements SpawnTeleportTimers {

    @Override
    public boolean isActive(Player player) {
        return this.timer().isActive(player);
    }

    @Override
    public void activate(Player player, int delay, Location location) {
        this.timer().activate(player, delay, location);
    }

    @Override
    public void activate(Player player, int delay, Location location, Runnable callable) {
        this.timer().activate(player, delay, location, callable::run);
    }

    @Override
    public void cancel(Player player) {
        this.timer().cancel(player);
    }

    private TeleportTimer timer() {
        return TimerManager.getInstance().getTeleportTimer();
    }
}
