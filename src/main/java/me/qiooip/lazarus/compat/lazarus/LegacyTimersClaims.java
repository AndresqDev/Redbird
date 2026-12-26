package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.timers.api.TimersClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyTimersClaims implements TimersClaims {

    @Override
    public boolean isSafezone(Player player) {
        return ClaimManager.getInstance().getFactionAt(player).isSafezone();
    }

    @Override
    public boolean isSafezone(Location location) {
        return ClaimManager.getInstance().getFactionAt(location).isSafezone();
    }
}
