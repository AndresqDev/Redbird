package me.qiooip.lazarus.modules.portal.support;

import me.qiooip.lazarus.modules.portal.api.PortalClaims;
import org.bukkit.Location;

public final class FakePortalClaims implements PortalClaims {

    public boolean spawnClaim;

    @Override
    public boolean isSpawnClaim(Location location) {
        return this.spawnClaim;
    }
}
