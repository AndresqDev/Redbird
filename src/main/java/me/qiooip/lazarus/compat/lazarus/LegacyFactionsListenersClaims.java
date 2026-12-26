package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyFactionsListenersClaims implements FactionsListenersClaims {

    @Override
    public Faction getFactionAt(Location location) {
        return ClaimManager.getInstance().getFactionAt(location);
    }

    @Override
    public ClaimView getClaimAt(Location location) {
        Claim claim = ClaimManager.getInstance().getClaimAt(location);
        return claim == null ? null : new LegacyClaimView(claim);
    }

    @Override
    public Location getSafeLocation(Player player) {
        return ClaimManager.getInstance().getSafeLocation(player);
    }

    @Override
    public Location getSafeLocation(ClaimView claim) {
        if(!(claim instanceof LegacyClaimView)) {
            throw new IllegalArgumentException("claim is not a legacy claim");
        }
        return ClaimManager.getInstance().getSafeLocation(((LegacyClaimView) claim).claim);
    }

    private static final class LegacyClaimView implements ClaimView {

        private final Claim claim;

        private LegacyClaimView(Claim claim) {
            this.claim = claim;
        }

        @Override
        public Faction getOwner() {
            return this.claim.getOwner();
        }

        @Override
        public boolean contains(Location location) {
            return this.claim.contains(location);
        }
    }
}
