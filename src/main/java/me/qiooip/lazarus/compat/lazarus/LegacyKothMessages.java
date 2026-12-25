package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothMessages;

import java.util.List;

public final class LegacyKothMessages implements KothMessages {

    @Override
    public String kothPrefix() {
        return Language.KOTH_PREFIX;
    }

    @Override
    public String kitPrefix() {
        return Language.KIT_PREFIX;
    }

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(KothMessage message) {
        switch(message) {
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case COMMANDS_INVALID_DURATION: return Language.COMMANDS_INVALID_DURATION;
            case KOTH_COMMAND_HEADER: return Language.KOTH_COMMAND_HEADER;
            case KOTH_COMMAND_FOOTER: return Language.KOTH_COMMAND_FOOTER;
            case KOTH_EXCEPTION_DOESNT_EXIST: return Language.KOTH_EXCEPTION_DOESNT_EXIST;
            case KOTH_EXCEPTION_NOT_RUNNING: return Language.KOTH_EXCEPTION_NOT_RUNNING;
            case KOTH_EXCEPTION_MAX_RUNNING_KOTHS_AMOUNT_REACHED: return Language.KOTH_EXCEPTION_MAX_RUNNING_KOTHS_AMOUNT_REACHED;
            case KOTH_AREA_USAGE: return Language.KOTH_AREA_USAGE;
            case KOTH_AREA_MAKE_A_SELECTION: return Language.KOTH_AREA_MAKE_A_SELECTION;
            case KOTH_AREA_SET_BOTH_POSITIONS: return Language.KOTH_AREA_SET_BOTH_POSITIONS;
            case KOTH_AREA_CLAIM_OVERLAPPING: return Language.KOTH_AREA_CLAIM_OVERLAPPING;
            case KOTH_AREA_CREATED: return Language.KOTH_AREA_CREATED;
            case KOTH_CREATE_USAGE: return Language.KOTH_CREATE_USAGE;
            case KOTH_CREATE_ALREADY_EXISTS: return Language.KOTH_CREATE_ALREADY_EXISTS;
            case KOTH_CREATE_MAKE_A_SELECTION: return Language.KOTH_CREATE_MAKE_A_SELECTION;
            case KOTH_CREATE_SET_BOTH_POSITIONS: return Language.KOTH_CREATE_SET_BOTH_POSITIONS;
            case KOTH_CREATE_CREATED: return Language.KOTH_CREATE_CREATED;
            case KOTH_LIST_COMMAND_TITLE: return Language.KOTH_LIST_COMMAND_TITLE;
            case KOTH_LIST_COMMAND_FORMAT: return Language.KOTH_LIST_COMMAND_FORMAT;
            case KOTH_LIST_NO_KOTHS: return Language.KOTH_LIST_NO_KOTHS;
            case KOTH_LOOT_USAGE: return Language.KOTH_LOOT_USAGE;
            case KOTH_REMOVE_USAGE: return Language.KOTH_REMOVE_USAGE;
            case KOTH_REMOVE_REMOVED: return Language.KOTH_REMOVE_REMOVED;
            case KOTH_START_USAGE: return Language.KOTH_START_USAGE;
            case KOTH_START_ALREADY_RUNNING: return Language.KOTH_START_ALREADY_RUNNING;
            case KOTH_STOP_USAGE: return Language.KOTH_STOP_USAGE;
            case KOTH_STOP_STOPPED: return Language.KOTH_STOP_STOPPED;
            case KOTH_STOP_ALL_STOPPED_ALL: return Language.KOTH_STOP_ALL_STOPPED_ALL;
            case KOTH_STOP_ALL_NO_RUNNING_KOTHS: return Language.KOTH_STOP_ALL_NO_RUNNING_KOTHS;
            case KOTH_SET_TIME_USAGE: return Language.KOTH_SET_TIME_USAGE;
            case KOTH_SET_TIME_CHANGED: return Language.KOTH_SET_TIME_CHANGED;
            case KOTH_STARTING_TIME_USAGE: return Language.KOTH_STARTING_TIME_USAGE;
            case KOTH_STARTING_TIME_CHANGED: return Language.KOTH_STARTING_TIME_CHANGED;
            case KOTH_END_USAGE: return Language.KOTH_END_USAGE;
            case KOTH_END_ENDED: return Language.KOTH_END_ENDED;
            case KOTH_FACTION_POINTS_USAGE: return Language.KOTH_FACTION_POINTS_USAGE;
            case KOTH_FACTION_POINTS_CHANGED: return Language.KOTH_FACTION_POINTS_CHANGED;
            case KOTH_TELEPORT_USAGE: return Language.KOTH_TELEPORT_USAGE;
            default: throw new IllegalArgumentException("Unknown koth message: " + message);
        }
    }

    @Override
    public List<String> startedLines() {
        return Language.KOTH_START_STARTED;
    }

    @Override
    public List<String> adminUsage() {
        return Language.KOTH_COMMAND_USAGE_ADMIN;
    }

    @Override
    public List<String> playerUsage() {
        return Language.KOTH_COMMAND_USAGE_PLAYER;
    }
}
