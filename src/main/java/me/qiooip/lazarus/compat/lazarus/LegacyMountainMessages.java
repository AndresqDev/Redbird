package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.mountain.api.MountainMessage;
import me.qiooip.lazarus.modules.mountain.api.MountainMessages;

import java.util.List;

public final class LegacyMountainMessages implements MountainMessages {

    @Override
    public String prefix() {
        return Language.MOUNTAIN_PREFIX;
    }

    @Override
    public List<String> adminUsage() {
        return Language.MOUNTAIN_COMMAND_USAGE_ADMIN;
    }

    @Override
    public String commandHeader() {
        return Language.MOUNTAIN_COMMAND_HEADER;
    }

    @Override
    public String commandFooter() {
        return Language.MOUNTAIN_COMMAND_FOOTER;
    }

    @Override
    public String listTitle() {
        return Language.MOUNTAIN_LIST_TITLE;
    }

    @Override
    public String listAdminFormat() {
        return Language.MOUNTAIN_LIST_ADMIN_FORMAT;
    }

    @Override
    public String listPlayerFormat() {
        return Language.MOUNTAIN_LIST_PLAYER_FORMAT;
    }

    @Override
    public List<String> respawned() {
        return Language.MOUNTAIN_RESPAWNED;
    }

    @Override
    public String message(MountainMessage message) {
        switch(message) {
            case NEXT_RESPAWN: return Language.MOUNTAIN_NEXT_RESPAWN;
            case EXCEPTION_DOESNT_EXISTS: return Language.MOUNTAIN_EXCEPTION_DOESNT_EXISTS;
            case EXCEPTION_INCORRECT_TYPE: return Language.MOUNTAIN_EXCEPTION_INCORRECT_TYPE;
            case CREATE_USAGE: return Language.MOUNTAIN_CREATE_USAGE;
            case CREATE_MAKE_A_SELECTION: return Language.MOUNTAIN_CREATE_MAKE_A_SELECTION;
            case CREATE_SET_BOTH_POSITIONS: return Language.MOUNTAIN_CREATE_SET_BOTH_POSITIONS;
            case CREATE_CLAIM_OVERLAPPING: return Language.MOUNTAIN_CREATE_CLAIM_OVERLAPPING;
            case CREATE_CREATED: return Language.MOUNTAIN_CREATE_CREATED;
            case LIST_NO_MOUNTAINS: return Language.MOUNTAIN_LIST_NO_MOUNTAINS;
            case REMOVE_USAGE: return Language.MOUNTAIN_REMOVE_USAGE;
            case REMOVE_REMOVED: return Language.MOUNTAIN_REMOVE_REMOVED;
            case RESPAWN_USAGE: return Language.MOUNTAIN_RESPAWN_USAGE;
            case RESPAWN_RESPAWNED: return Language.MOUNTAIN_RESPAWN_RESPAWNED;
            case TELEPORT_USAGE: return Language.MOUNTAIN_TELEPORT_USAGE;
            case UPDATE_USAGE: return Language.MOUNTAIN_UPDATE_USAGE;
            case UPDATE_UPDATED: return Language.MOUNTAIN_UPDATE_UPDATED;
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            default: throw new IllegalArgumentException("Unknown mountain message: " + message);
        }
    }
}
