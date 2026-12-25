package me.qiooip.lazarus.modules.signelevator.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface SignElevatorClaims {

    boolean isInOwnClaim(Player player, Location location);
}
