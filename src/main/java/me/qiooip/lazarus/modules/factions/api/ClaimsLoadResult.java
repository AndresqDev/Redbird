package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.claim.Claim;

import java.util.List;
import java.util.Objects;

public final class ClaimsLoadResult {

    private final List<Claim> claims;
    private final boolean announceLoaded;
    private final boolean retainsUnresolved;

    public ClaimsLoadResult(List<Claim> claims, boolean announceLoaded, boolean retainsUnresolved) {
        this.claims = Objects.requireNonNull(claims, "claims");
        this.announceLoaded = announceLoaded;
        this.retainsUnresolved = retainsUnresolved;
    }

    public List<Claim> getClaims() {
        return this.claims;
    }

    public boolean isAnnounceLoaded() {
        return this.announceLoaded;
    }

    public boolean retainsUnresolved() {
        return this.retainsUnresolved;
    }
}
