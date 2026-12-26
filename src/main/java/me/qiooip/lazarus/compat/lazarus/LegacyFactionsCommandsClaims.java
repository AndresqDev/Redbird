package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaim;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsClaimChangeReason;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsClaims;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyFactionsCommandsClaims implements FactionsCommandsClaims {

    @Override
    public Faction getFactionAt(Location location) {
        return ClaimManager.getInstance().getFactionAt(location);
    }

    @Override
    public FactionsClaim getClaimAt(Location location) {
        return wrap(ClaimManager.getInstance().getClaimAt(location));
    }

    @Override
    public List<FactionsClaim> getClaimsInSelection(Location posOne, Location posTwo) {
        List<FactionsClaim> claims = new ArrayList<>();
        for(Claim claim : ClaimManager.getInstance().getClaimsInSelection(posOne, posTwo)) {
            claims.add(wrap(claim));
        }
        return claims;
    }

    @Override
    public boolean isSelectionConnected(Faction faction, FactionsClaim claim) {
        return ClaimManager.getInstance().isSelectionConnected(faction, unwrap(claim));
    }

    @Override
    public boolean canClaimSelection(Faction faction, FactionsClaim claim, Player player, boolean claimChunk) {
        return ClaimManager.getInstance().canClaimSelection(faction, unwrap(claim), player, claimChunk);
    }

    @Override
    public int getClaimPrice(PlayerFaction faction, int claimSize) {
        return ClaimManager.getInstance().getClaimPrice(faction, claimSize);
    }

    @Override
    public FactionsClaim createClaim(Faction owner, World world, int x1, int x2, int z1, int z2) {
        return wrap(new Claim(owner, world, x1, x2, z1, z2));
    }

    @Override
    public FactionsClaim createClaim(Faction owner, Location posOne, Location posTwo) {
        return wrap(new Claim(owner, posOne, posTwo));
    }

    @Override
    public boolean addClaim(FactionsClaim claim) {
        return ClaimManager.getInstance().addClaim(unwrap(claim));
    }

    @Override
    public boolean removeClaim(FactionsClaim claim) {
        return ClaimManager.getInstance().removeClaim(unwrap(claim));
    }

    @Override
    public boolean removeAllClaims(Faction faction, FactionsClaimChangeReason reason) {
        return ClaimManager.getInstance().removeAllClaims(faction, ClaimChangeReason.valueOf(reason.name()));
    }

    @Override
    public void saveClaims(boolean log) {
        ClaimManager.getInstance().saveClaims(log);
    }

    @Override
    public Location getSafeLocation(Player player) {
        return ClaimManager.getInstance().getSafeLocation(player);
    }

    @Override
    public Location getSafeLocation(FactionsClaim claim) {
        return ClaimManager.getInstance().getSafeLocation(unwrap(claim));
    }

    @Override
    public void showFactionMap(Player player) {
        ClaimManager.getInstance().getFactionMap().showFactionMap(player);
    }

    private static FactionsClaim wrap(Claim claim) {
        return claim == null ? null : new LegacyClaim(claim);
    }

    private static Claim unwrap(FactionsClaim claim) {
        if(!(claim instanceof LegacyClaim)) {
            throw new IllegalArgumentException("claim is not a legacy claim");
        }
        return ((LegacyClaim) claim).claim;
    }

    private static final class LegacyClaim implements FactionsClaim {

        private final Claim claim;

        private LegacyClaim(Claim claim) {
            this.claim = claim;
        }

        @Override
        public Faction getOwner() {
            return this.claim.getOwner();
        }

        @Override
        public String getWorldName() {
            return this.claim.getWorldName();
        }

        @Override
        public int getMinX() {
            return this.claim.getMinX();
        }

        @Override
        public int getMaxX() {
            return this.claim.getMaxX();
        }

        @Override
        public int getMinZ() {
            return this.claim.getMinZ();
        }

        @Override
        public int getMaxZ() {
            return this.claim.getMaxZ();
        }

        @Override
        public boolean contains(Location location) {
            return this.claim.contains(location);
        }

        @Override
        public Location getCenter() {
            return this.claim.getCenter();
        }

        @Override
        public Location getMinimumPoint() {
            return this.claim.getMinimumPoint();
        }

        @Override
        public Location getMaximumPoint() {
            return this.claim.getMaximumPoint();
        }
    }
}
