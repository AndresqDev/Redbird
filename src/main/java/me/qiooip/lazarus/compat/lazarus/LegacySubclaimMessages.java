package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimMessages;

import java.util.List;

public final class LegacySubclaimMessages implements SubclaimMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String successfullyCreated() {
        return Language.SUBCLAIMS_SUCCESSFULLY_CREATED;
    }

    @Override
    public String canNotDestroySign() {
        return Language.SUBCLAIMS_CAN_NOT_DESTROY_SIGN;
    }

    @Override
    public String canNotDestroySubclaim() {
        return Language.SUBCLAIMS_CAN_NOT_DESTROY_SUBCLAIM;
    }

    @Override
    public String canNotOpen() {
        return Language.SUBCLAIMS_CAN_NOT_OPEN;
    }

    @Override
    public String notInOwnClaim() {
        return Language.SUBCLAIMS_NOT_IN_OWN_CLAIM;
    }

    @Override
    public String alreadyExists() {
        return Language.SUBCLAIMS_ALREADY_EXISTS;
    }

    @Override
    public String mustBeLeader() {
        return Language.SUBCLAIMS_MUST_BE_LEADER;
    }

    @Override
    public String mustBeCoLeader() {
        return Language.SUBCLAIMS_MUST_BE_CO_LEADER;
    }

    @Override
    public String mustBeCaptain() {
        return Language.SUBCLAIMS_MUST_BE_CAPTAIN;
    }

    @Override
    public String notInFaction() {
        return Language.FACTIONS_NOT_IN_FACTION_SELF;
    }

    @Override
    public String noPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public List<String> commandMessage() {
        return Language.SUBCLAIM_MESSAGE;
    }
}
