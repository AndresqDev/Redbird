package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyPvpProtClaims implements PvpProtClaims {

    @Override
    public boolean isSafezoneAt(Player player) {
        return ClaimManager.getInstance().getFactionAt(player).isSafezone();
    }

    @Override
    public boolean cancelsPvpTimerEntrance(Location location, Player player) {
        return ClaimManager.getInstance().getFactionAt(location).shouldCancelPvpTimerEntrance(player);
    }

    @Override
    public PvpProtClaim claimAt(Location location) {
        Claim claim = ClaimManager.getInstance().getClaimAt(location);
        return claim == null ? null : new LegacyPvpProtClaim(claim);
    }
}
