package me.qiooip.lazarus.modules.pvpprot.api;

import java.util.List;

public interface PvpProtClaimChange {

    PvpProtClaimChangeReason reason();

    boolean factionSafezone();

    List<PvpProtClaim> claims();
}
