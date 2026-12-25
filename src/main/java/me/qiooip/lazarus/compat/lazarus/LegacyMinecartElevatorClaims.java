package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyMinecartElevatorClaims implements MinecartElevatorClaims {

    @Override
    public boolean isOwnClaim(Player player, Location location) {
        return FactionsManager.getInstance().getPlayerFaction(player)
            == ClaimManager.getInstance().getFactionAt(location);
    }
}
