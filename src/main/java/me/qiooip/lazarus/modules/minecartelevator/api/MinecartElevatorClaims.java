package me.qiooip.lazarus.modules.minecartelevator.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface MinecartElevatorClaims {

    boolean isOwnClaim(Player player, Location location);
}
