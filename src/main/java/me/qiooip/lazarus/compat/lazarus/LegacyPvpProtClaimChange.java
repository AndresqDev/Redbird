package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChangeReason;

import java.util.AbstractList;
import java.util.List;

public final class LegacyPvpProtClaimChange implements PvpProtClaimChange {

    private final FactionClaimChangeEvent event;
    private final List<PvpProtClaim> liveClaims;

    public LegacyPvpProtClaimChange(FactionClaimChangeEvent event) {
        this.event = event;
        this.liveClaims = new AbstractList<PvpProtClaim>() {
            @Override
            public PvpProtClaim get(int index) {
                return new LegacyPvpProtClaim(LegacyPvpProtClaimChange.this.event.getClaims().get(index));
            }

            @Override
            public int size() {
                return LegacyPvpProtClaimChange.this.event.getClaims().size();
            }
        };
    }

    @Override
    public PvpProtClaimChangeReason reason() {
        ClaimChangeReason reason = this.event.getClaimChangeReason();

        switch(reason) {
            case CLAIM:
                return PvpProtClaimChangeReason.CLAIM;
            case UNCLAIM:
                return PvpProtClaimChangeReason.UNCLAIM;
            case UNCLAIM_ALL:
                return PvpProtClaimChangeReason.UNCLAIM_ALL;
            default:
                return PvpProtClaimChangeReason.DISBAND;
        }
    }

    @Override
    public boolean factionSafezone() {
        return this.event.getFaction().isSafezone();
    }

    @Override
    public List<PvpProtClaim> claims() {
        return this.liveClaims;
    }
}
