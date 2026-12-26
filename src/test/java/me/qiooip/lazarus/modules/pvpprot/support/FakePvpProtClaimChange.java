package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChangeReason;

import java.util.ArrayList;
import java.util.List;

public final class FakePvpProtClaimChange implements PvpProtClaimChange {

    public PvpProtClaimChangeReason reason = PvpProtClaimChangeReason.CLAIM;
    public boolean factionSafezone;
    public final List<PvpProtClaim> claims = new ArrayList<>();
    public int reasonCalls;
    public int factionSafezoneCalls;
    public int claimsCalls;

    @Override
    public PvpProtClaimChangeReason reason() {
        this.reasonCalls++;
        return this.reason;
    }

    @Override
    public boolean factionSafezone() {
        this.factionSafezoneCalls++;
        return this.factionSafezone;
    }

    @Override
    public List<PvpProtClaim> claims() {
        this.claimsCalls++;
        return this.claims;
    }
}
