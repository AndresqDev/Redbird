package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.modules.portal.api.PortalClaims;
import org.bukkit.Location;

public final class LegacyPortalClaims implements PortalClaims {

    @Override
    public boolean isSpawnClaim(Location location) {
        return ClaimManager.getInstance().getFactionAt(location) instanceof SpawnFaction;
    }
}
