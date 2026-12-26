package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;

import java.util.List;

public final class LegacyTopCommandsMessages implements TopCommandsMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String factionPrefix() {
        return Language.FACTION_PREFIX;
    }

    @Override
    public String commandsForPlayersOnly() {
        return Language.COMMANDS_FOR_PLAYERS_ONLY;
    }

    @Override
    public String commandsNoPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String commandsPlayerNotOnline() {
        return Language.COMMANDS_PLAYER_NOT_ONLINE;
    }

    @Override
    public String commandsInvalidNumber() {
        return Language.COMMANDS_INVALID_NUMBER;
    }

    @Override
    public List<String> coordsMessage() {
        return Language.COORDS_MESSAGE;
    }

    @Override
    public List<String> helpMessage() {
        return Language.HELP_MESSAGE;
    }

    @Override
    public String pluginReloadMessage() {
        return Language.PLUGIN_RELOAD_MESSAGE;
    }

    @Override
    public String focusUsage() {
        return Language.FOCUS_USAGE;
    }

    @Override
    public String focusAlreadyFocusing() {
        return Language.FOCUS_ALREADY_FOCUSING;
    }

    @Override
    public String focusCannotFocus() {
        return Language.FOCUS_CANNOT_FOCUS;
    }

    @Override
    public List<String> focusFocused() {
        return Language.FOCUS_FOCUSED;
    }

    @Override
    public String factionsNotInFactionSelf() {
        return Language.FACTIONS_NOT_IN_FACTION_SELF;
    }

    @Override
    public String factionsNotInFactionOthers() {
        return Language.FACTIONS_NOT_IN_FACTION_OTHERS;
    }

    @Override
    public String factionsNoPermission() {
        return Language.FACTIONS_NO_PERMISSION;
    }

    @Override
    public String unfocusNotFocusing() {
        return Language.UNFOCUS_NOT_FOCUSING;
    }

    @Override
    public String unfocusUnfocused() {
        return Language.UNFOCUS_UNFOCUSED;
    }

    @Override
    public List<String> listCommand() {
        return Language.LIST_COMMAND;
    }

    @Override
    public String tellLocationMessage() {
        return Language.TELL_LOCATION_MESSAGE;
    }

    @Override
    public String reportUsage() {
        return Language.REPORT_USAGE;
    }

    @Override
    public String reportReported() {
        return Language.REPORT_REPORTED;
    }

    @Override
    public String reportCooldown() {
        return Language.REPORT_COOLDOWN;
    }

    @Override
    public String reportCooldownExpired() {
        return Language.REPORT_COOLDOWN_EXPIRED;
    }

    @Override
    public List<String> reportFormat() {
        return Language.REPORT_FORMAT;
    }

    @Override
    public String requestUsage() {
        return Language.REQUEST_USAGE;
    }

    @Override
    public String requestRequested() {
        return Language.REQUEST_REQUESTED;
    }

    @Override
    public String requestCooldown() {
        return Language.REQUEST_COOLDOWN;
    }

    @Override
    public String requestCooldownExpired() {
        return Language.REQUEST_COOLDOWN_EXPIRED;
    }

    @Override
    public List<String> requestFormat() {
        return Language.REQUEST_FORMAT;
    }

    @Override
    public List<String> spawnCreditsPlayerUsage() {
        return Language.SPAWN_CREDITS_PLAYER_USAGE;
    }

    @Override
    public List<String> spawnCreditsAdminUsage() {
        return Language.SPAWN_CREDITS_ADMIN_USAGE;
    }

    @Override
    public String spawnCreditsAmountChanged() {
        return Language.SPAWN_CREDITS_AMOUNT_CHANGED;
    }

    @Override
    public String spawnCreditsAmountChangedStaff() {
        return Language.SPAWN_CREDITS_AMOUNT_CHANGED_STAFF;
    }

    @Override
    public String spawnCreditsAmountCheckSelf() {
        return Language.SPAWN_CREDITS_AMOUNT_CHECK_SELF;
    }

    @Override
    public String spawnCreditsAmountCheckOthers() {
        return Language.SPAWN_CREDITS_AMOUNT_CHECK_OTHERS;
    }
}
