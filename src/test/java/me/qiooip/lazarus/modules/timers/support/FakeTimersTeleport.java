package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersTeleport;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeTimersTeleport implements TimersTeleport {

    public final List<TeleportCall> calls = new ArrayList<>();

    @Override
    public void teleportWithChunkLoad(Player player, Location location) {
        this.calls.add(new TeleportCall(player, location));
    }

    public static final class TeleportCall {

        public final Player player;
        public final Location location;

        private TeleportCall(Player player, Location location) {
            this.player = player;
            this.location = location;
        }
    }
}
