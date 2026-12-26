package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtMessages;

import java.util.List;

public final class LegacyPvpProtMessages implements PvpProtMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String pvpDenyVictim() {
        return Language.PVP_PROT_PVP_DENY_VICTIM;
    }

    @Override
    public String pvpDenyAttacker() {
        return Language.PVP_PROT_PVP_DENY_ATTACKER;
    }

    @Override
    public String itemDenyMessage() {
        return Language.PVP_PROT_ITEM_DENY_MESSAGE;
    }

    @Override
    public String endPortalTeleportDeny() {
        return Language.PVP_PROT_END_PORTAL_TELEPORT_DENY;
    }

    @Override
    public String denyTeleport() {
        return Language.PVP_PROT_DENY_TELEPORT;
    }

    @Override
    public String teleportDueToClaim() {
        return Language.PVP_PROT_TELEPORT_DUE_TO_CLAIM;
    }

    @Override
    public String eotwPvpTimerDisabled() {
        return Language.EOTW_PVP_TIMER_DISABLED;
    }

    @Override
    public String noPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String forPlayersOnly() {
        return Language.COMMANDS_FOR_PLAYERS_ONLY;
    }

    @Override
    public String commandProtectionDisabled() {
        return Language.PVP_COMMAND_PROTECTION_DISABLED;
    }

    @Override
    public String commandNotActive() {
        return Language.PVP_COMMAND_NOT_ACTIVE;
    }

    @Override
    public String commandTimeStatus() {
        return Language.PVP_COMMAND_TIME_STATUS;
    }

    @Override
    public List<String> commandUsage() {
        return Language.PVP_COMMAND_USAGE;
    }
}
