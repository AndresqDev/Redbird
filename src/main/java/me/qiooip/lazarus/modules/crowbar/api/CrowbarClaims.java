package me.qiooip.lazarus.modules.crowbar.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface CrowbarClaims {

    boolean isWarzone(Location location);

    boolean isSystemClaim(Location location);

    boolean isProtectedOtherFaction(Player player, Location location);

    String displayName(Player player, Location location);
}
