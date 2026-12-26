package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.factions.api.ClaimsMessages;

public final class LegacyClaimsMessages implements ClaimsMessages {

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String claimCannotClaimWarzone() {
        return Language.FACTIONS_CLAIM_CANNOT_CLAIM_WARZONE;
    }

    @Override
    public String claimOverlapping() {
        return Language.FACTIONS_CLAIM_CLAIM_OVERLAPPING;
    }

    @Override
    public String claimBuffer() {
        return Language.FACTIONS_CLAIM_CLAIM_BUFFER;
    }

    @Override
    public String claimMinSize() {
        return Language.FACTIONS_CLAIM_CLAIM_MIN_SIZE;
    }

    @Override
    public String claimMaxSize() {
        return Language.FACTIONS_CLAIM_CLAIM_MAX_SIZE;
    }

    @Override
    public String claimPositionOneSet() {
        return Language.FACTIONS_CLAIM_POSITION_ONE_SET;
    }

    @Override
    public String claimPositionTwoSet() {
        return Language.FACTIONS_CLAIM_POSITION_TWO_SET;
    }

    @Override
    public String claimPriceMessage() {
        return Language.FACTIONS_CLAIM_PRICE_MESSAGE;
    }

    @Override
    public String claimSelectionNotSet() {
        return Language.FACTIONS_CLAIM_SELECTION_NOT_SET;
    }

    @Override
    public String claimNotConnected() {
        return Language.FACTIONS_CLAIM_CLAIM_NOT_CONNECTED;
    }

    @Override
    public String claimNotEnoughMoney() {
        return Language.FACTIONS_CLAIM_NOT_ENOUGH_MONEY;
    }

    @Override
    public String claimClaimed() {
        return Language.FACTIONS_CLAIM_CLAIM_CLAIMED;
    }

    @Override
    public String claimSelectionCleared() {
        return Language.FACTIONS_CLAIM_SELECTION_CLEARED;
    }

    @Override
    public String claimOnlyInOverworld() {
        return Language.FACTIONS_CLAIM_CAN_CLAIM_ONLY_IN_OVERWORLD;
    }

    @Override
    public String claimLocationAlreadyClaimed() {
        return Language.FACTIONS_CLAIM_LOCATION_ALREADY_CLAIMED;
    }

    @Override
    public String disbandClaimMoneyRefunded() {
        return Language.FACTIONS_DISBAND_CLAIM_MONEY_REFUNDED;
    }

    @Override
    public String unclaimClaimMoneyRefunded() {
        return Language.FACTIONS_UNCLAIM_CLAIM_MONEY_REFUNDED;
    }

    @Override
    public String mapDisabled() {
        return Language.FACTIONS_MAP_DISABLED;
    }

    @Override
    public String mapNoNearbyClaims() {
        return Language.FACTIONS_MAP_NO_NEARBY_CLAIMS;
    }

    @Override
    public String mapOwnerMessage() {
        return Language.FACTIONS_MAP_OWNER_MESSAGE;
    }
}
