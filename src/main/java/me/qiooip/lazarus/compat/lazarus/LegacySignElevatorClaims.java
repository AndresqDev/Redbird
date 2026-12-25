package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.signelevator.api.SignElevatorClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacySignElevatorClaims implements SignElevatorClaims {

    @Override
    public boolean isInOwnClaim(Player player, Location location) {
        return FactionsManager.getInstance().getPlayerFaction(player)
            == ClaimManager.getInstance().getFactionAt(location);
    }
}
