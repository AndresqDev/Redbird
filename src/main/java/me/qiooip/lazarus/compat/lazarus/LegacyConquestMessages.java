package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessages;

import java.util.List;

public final class LegacyConquestMessages implements ConquestMessages {

    @Override
    public String prefix() {
        return Language.CONQUEST_PREFIX;
    }

    @Override
    public String message(ConquestMessage message) {
        switch(message) {
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case CONQUEST_EXCEPTION_NOT_RUNNING: return Language.CONQUEST_EXCEPTION_NOT_RUNNING;
            case CONQUEST_EXCEPTION_INVALID_ZONE: return Language.CONQUEST_EXCEPTION_INVALID_ZONE;
            case CONQUEST_AREA_MAKE_A_SELECTION: return Language.CONQUEST_AREA_MAKE_A_SELECTION;
            case CONQUEST_AREA_SET_BOTH_POSITIONS: return Language.CONQUEST_AREA_SET_BOTH_POSITIONS;
            case CONQUEST_AREA_CLAIM_OVERLAPPING: return Language.CONQUEST_AREA_CLAIM_OVERLAPPING;
            case CONQUEST_AREA_CREATED: return Language.CONQUEST_AREA_CREATED;
            case CONQUEST_INFO_NOT_SETUP: return Language.CONQUEST_INFO_NOT_SETUP;
            case CONQUEST_SET_CAPZONE_USAGE: return Language.CONQUEST_SET_CAPZONE_USAGE;
            case CONQUEST_SET_CAPZONE_MAKE_A_SELECTION: return Language.CONQUEST_SET_CAPZONE_MAKE_A_SELECTION;
            case CONQUEST_SET_CAPZONE_SET_BOTH_POSITIONS: return Language.CONQUEST_SET_CAPZONE_SET_BOTH_POSITIONS;
            case CONQUEST_SET_CAPZONE_CREATED: return Language.CONQUEST_SET_CAPZONE_CREATED;
            case CONQUEST_SET_POINTS_USAGE: return Language.CONQUEST_SET_POINTS_USAGE;
            case CONQUEST_SET_POINTS_INVALID_FACTION: return Language.CONQUEST_SET_POINTS_INVALID_FACTION;
            case CONQUEST_SET_POINTS_CHANGED: return Language.CONQUEST_SET_POINTS_CHANGED;
            case CONQUEST_START_ALREADY_RUNNING: return Language.CONQUEST_START_ALREADY_RUNNING;
            case CONQUEST_START_NOT_SETUP: return Language.CONQUEST_START_NOT_SETUP;
            case CONQUEST_STOP_STOPPED: return Language.CONQUEST_STOP_STOPPED;
            case CONQUEST_TELEPORT_USAGE: return Language.CONQUEST_TELEPORT_USAGE;
            case CONQUEST_TELEPORT_ZONE_NOT_SET: return Language.CONQUEST_TELEPORT_ZONE_NOT_SET;
            default: throw new IllegalArgumentException("Unknown conquest message: " + message);
        }
    }

    @Override
    public List<String> startedLines() {
        return Language.CONQUEST_START_STARTED;
    }

    @Override
    public List<String> infoLines() {
        return Language.CONQUEST_INFO_MESSAGE;
    }

    @Override
    public List<String> adminUsage() {
        return Language.CONQUEST_COMMAND_USAGE_ADMIN;
    }

    @Override
    public List<String> playerUsage() {
        return Language.CONQUEST_COMMAND_USAGE_PLAYER;
    }
}
