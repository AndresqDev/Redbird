package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.dtc.api.DtcMessage;
import me.qiooip.lazarus.modules.dtc.api.DtcMessages;

import java.util.List;

public final class LegacyDtcMessages implements DtcMessages {

    @Override
    public String prefix() {
        return Language.DTC_PREFIX;
    }

    @Override
    public List<String> playerUsage() {
        return Language.DTC_COMMAND_USAGE_PLAYER;
    }

    @Override
    public List<String> adminUsage() {
        return Language.DTC_COMMAND_USAGE_ADMIN;
    }

    @Override
    public List<String> infoMessage() {
        return Language.DTC_INFO_MESSAGE;
    }

    @Override
    public List<String> startStarted() {
        return Language.DTC_START_STARTED;
    }

    @Override
    public String message(DtcMessage message) {
        switch(message) {
            case DESTROYED: return Language.DTC_DESTROYED;
            case HEALTH_MESSAGE: return Language.DTC_HEALTH_MESSAGE;
            case EXCEPTION_ALREADY_RUNNING: return Language.DTC_EXCEPTION_ALREADY_RUNNING;
            case EXCEPTION_NOT_RUNNING: return Language.DTC_EXCEPTION_NOT_RUNNING;
            case AREA_MAKE_A_SELECTION: return Language.DTC_AREA_MAKE_A_SELECTION;
            case AREA_SET_BOTH_POSITIONS: return Language.DTC_AREA_SET_BOTH_POSITIONS;
            case AREA_CLAIM_OVERLAPPING: return Language.DTC_AREA_CLAIM_OVERLAPPING;
            case AREA_CREATED: return Language.DTC_AREA_CREATED;
            case INFO_NOT_SETUP: return Language.DTC_INFO_NOT_SETUP;
            case SET_MUST_BE_OBSIDIAN: return Language.DTC_SET_MUST_BE_OBSIDIAN;
            case SET_CORE_SET: return Language.DTC_SET_CORE_SET;
            case SET_HEALTH_USAGE: return Language.DTC_SET_HEALTH_USAGE;
            case SET_HEALTH_CHANGED: return Language.DTC_SET_HEALTH_CHANGED;
            case START_NOT_SETUP: return Language.DTC_START_NOT_SETUP;
            case STOP_STOPPED: return Language.DTC_STOP_STOPPED;
            case TELEPORT_CORE_NOT_SET: return Language.DTC_TELEPORT_CORE_NOT_SET;
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            default: throw new IllegalArgumentException("Unknown dtc message: " + message);
        }
    }
}
