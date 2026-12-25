package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.mountain.api.MountainClaims;
import org.bukkit.Location;

public final class LegacyMountainClaims implements MountainClaims {

    @Override
    public boolean removeClaimAt(Location location) {
        Claim claim = ClaimManager.getInstance().getClaimAt(location);

        if(claim != null && !ClaimManager.getInstance().removeClaim(claim)) {
            return false;
        }

        return true;
    }
}
