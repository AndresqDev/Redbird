package me.qiooip.lazarus.modules.timers.support;

import me.qiooip.lazarus.modules.timers.api.TimersClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FakeTimersClaims implements TimersClaims {

    public boolean safezonePlayers;
    public boolean safezoneLocations;
    public final Map<UUID, Boolean> playerResults = new HashMap<>();
    public final Map<Location, Boolean> locationResults = new HashMap<>();

    @Override
    public boolean isSafezone(Player player) {
        Boolean value = this.playerResults.get(player.getUniqueId());
        return value != null ? value : this.safezonePlayers;
    }

    @Override
    public boolean isSafezone(Location location) {
        Boolean value = this.locationResults.get(location);
        return value != null ? value : this.safezoneLocations;
    }
}
