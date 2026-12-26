package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeTopCommandsMessages implements TopCommandsMessages {

    public String prefix = "P";
    public String factionPrefix = "F";
    public String commandsForPlayersOnly = "FOR_PLAYERS";
    public String commandsNoPermission = "NO_PERM";
    public String commandsPlayerNotOnline = "NOT_ONLINE:<player>";
    public String commandsInvalidNumber = "BAD_NUMBER";
    public List<String> coordsMessage = new ArrayList<>(Arrays.asList("C1", "C2"));
    public List<String> helpMessage = new ArrayList<>(Arrays.asList("H1", "H2"));
    public String pluginReloadMessage = "RELOADED:<time>";
    public String focusUsage = "FOCUS_USAGE";
    public String focusAlreadyFocusing = "FOCUS_ALREADY:<player>";
    public String focusCannotFocus = "FOCUS_CANNOT";
    public List<String> focusFocused = new ArrayList<>(Arrays.asList("FOCUSED:<target>"));
    public String factionsNotInFactionSelf = "NO_FACTION";
    public String factionsNotInFactionOthers = "NOT_IN_OTHERS:<player>";
    public String factionsNoPermission = "ROLE:<role>";
    public String unfocusNotFocusing = "NOT_FOCUSING";
    public String unfocusUnfocused = "UNFOCUSED:<player>";
    public List<String> listCommand = new ArrayList<>(Arrays.asList(
        "MAX=<max> ONLINE=<online> STAFF=<staffonline>"));
    public String tellLocationMessage = "TL:<player>:<world>:<location>";
    public String reportUsage = "REPORT_USAGE";
    public String reportReported = "REPORTED:<player>";
    public String reportCooldown = "REPORT_CD:<seconds>";
    public String reportCooldownExpired = "REPORT_EXPIRED";
    public List<String> reportFormat = new ArrayList<>(Arrays.asList(
        "REP:<reporter>:<suspect>:<reason>"));
    public String requestUsage = "REQUEST_USAGE";
    public String requestRequested = "REQUESTED";
    public String requestCooldown = "REQUEST_CD:<seconds>";
    public String requestCooldownExpired = "REQUEST_EXPIRED";
    public List<String> requestFormat = new ArrayList<>(Arrays.asList(
        "REQ:<player>:<message>"));
    public List<String> spawnCreditsPlayerUsage = new ArrayList<>(Arrays.asList("SP_PLAYER"));
    public List<String> spawnCreditsAdminUsage = new ArrayList<>(Arrays.asList("SP_ADMIN1", "SP_ADMIN2"));
    public String spawnCreditsAmountChanged = "SP_AMOUNT:<sender>:<amount>";
    public String spawnCreditsAmountChangedStaff = "SP_STAFF:<player>:<sender>:<amount>";
    public String spawnCreditsAmountCheckSelf = "SP_SELF:<amount>";
    public String spawnCreditsAmountCheckOthers = "SP_OTHERS:<player>:<amount>";

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String factionPrefix() {
        return this.factionPrefix;
    }

    @Override
    public String commandsForPlayersOnly() {
        return this.commandsForPlayersOnly;
    }

    @Override
    public String commandsNoPermission() {
        return this.commandsNoPermission;
    }

    @Override
    public String commandsPlayerNotOnline() {
        return this.commandsPlayerNotOnline;
    }

    @Override
    public String commandsInvalidNumber() {
        return this.commandsInvalidNumber;
    }

    @Override
    public List<String> coordsMessage() {
        return this.coordsMessage;
    }

    @Override
    public List<String> helpMessage() {
        return this.helpMessage;
    }

    @Override
    public String pluginReloadMessage() {
        return this.pluginReloadMessage;
    }

    @Override
    public String focusUsage() {
        return this.focusUsage;
    }

    @Override
    public String focusAlreadyFocusing() {
        return this.focusAlreadyFocusing;
    }

    @Override
    public String focusCannotFocus() {
        return this.focusCannotFocus;
    }

    @Override
    public List<String> focusFocused() {
        return this.focusFocused;
    }

    @Override
    public String factionsNotInFactionSelf() {
        return this.factionsNotInFactionSelf;
    }

    @Override
    public String factionsNotInFactionOthers() {
        return this.factionsNotInFactionOthers;
    }

    @Override
    public String factionsNoPermission() {
        return this.factionsNoPermission;
    }

    @Override
    public String unfocusNotFocusing() {
        return this.unfocusNotFocusing;
    }

    @Override
    public String unfocusUnfocused() {
        return this.unfocusUnfocused;
    }

    @Override
    public List<String> listCommand() {
        return this.listCommand;
    }

    @Override
    public String tellLocationMessage() {
        return this.tellLocationMessage;
    }

    @Override
    public String reportUsage() {
        return this.reportUsage;
    }

    @Override
    public String reportReported() {
        return this.reportReported;
    }

    @Override
    public String reportCooldown() {
        return this.reportCooldown;
    }

    @Override
    public String reportCooldownExpired() {
        return this.reportCooldownExpired;
    }

    @Override
    public List<String> reportFormat() {
        return this.reportFormat;
    }

    @Override
    public String requestUsage() {
        return this.requestUsage;
    }

    @Override
    public String requestRequested() {
        return this.requestRequested;
    }

    @Override
    public String requestCooldown() {
        return this.requestCooldown;
    }

    @Override
    public String requestCooldownExpired() {
        return this.requestCooldownExpired;
    }

    @Override
    public List<String> requestFormat() {
        return this.requestFormat;
    }

    @Override
    public List<String> spawnCreditsPlayerUsage() {
        return this.spawnCreditsPlayerUsage;
    }

    @Override
    public List<String> spawnCreditsAdminUsage() {
        return this.spawnCreditsAdminUsage;
    }

    @Override
    public String spawnCreditsAmountChanged() {
        return this.spawnCreditsAmountChanged;
    }

    @Override
    public String spawnCreditsAmountChangedStaff() {
        return this.spawnCreditsAmountChangedStaff;
    }

    @Override
    public String spawnCreditsAmountCheckSelf() {
        return this.spawnCreditsAmountCheckSelf;
    }

    @Override
    public String spawnCreditsAmountCheckOthers() {
        return this.spawnCreditsAmountCheckOthers;
    }
}
