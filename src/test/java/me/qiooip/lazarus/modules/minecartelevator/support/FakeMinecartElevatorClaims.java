package me.qiooip.lazarus.modules.minecartelevator.support;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class FakeMinecartElevatorClaims implements MinecartElevatorClaims {

    public boolean ownClaim = true;

    @Override
    public boolean isOwnClaim(Player player, Location location) {
        return this.ownClaim;
    }
}
