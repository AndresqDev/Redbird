package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.dragon.api.DragonMessage;
import me.qiooip.lazarus.modules.dragon.api.DragonMessages;

import java.util.List;

public final class LegacyDragonMessages implements DragonMessages {

    @Override
    public String prefix() {
        return Language.ENDER_DRAGON_PREFIX;
    }

    @Override
    public String message(DragonMessage message) {
        switch(message) {
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case ENDER_DRAGON_EXCEPTION_NOT_RUNNING: return Language.ENDER_DRAGON_EXCEPTION_NOT_RUNNING;
            case ENDER_DRAGON_EXCEPTION_SPAWN_NOT_SET: return Language.ENDER_DRAGON_EXCEPTION_SPAWN_NOT_SET;
            case ENDER_DRAGON_SPAWN_NOT_SET: return Language.ENDER_DRAGON_SPAWN_NOT_SET;
            case ENDER_DRAGON_START_ALREADY_RUNNING: return Language.ENDER_DRAGON_START_ALREADY_RUNNING;
            case ENDER_DRAGON_STOP_STOPPED: return Language.ENDER_DRAGON_STOP_STOPPED;
            case ENDER_DRAGON_SET_HEALTH_USAGE: return Language.ENDER_DRAGON_SET_HEALTH_USAGE;
            case ENDER_DRAGON_SET_HEALTH_CHANGED: return Language.ENDER_DRAGON_SET_HEALTH_CHANGED;
            case ENDER_DRAGON_SET_SPAWN_NOT_IN_END: return Language.ENDER_DRAGON_SET_SPAWN_NOT_IN_END;
            case ENDER_DRAGON_SET_SPAWN_SET: return Language.ENDER_DRAGON_SET_SPAWN_SET;
            case ENDER_DRAGON_DAMAGER_FORMAT: return Language.ENDER_DRAGON_DAMAGER_FORMAT;
            default: throw new IllegalArgumentException("Unknown dragon message: " + message);
        }
    }

    @Override
    public List<String> infoLines() {
        return Language.ENDER_DRAGON_INFO_MESSAGE;
    }

    @Override
    public List<String> startedLines() {
        return Language.ENDER_DRAGON_START_STARTED;
    }

    @Override
    public List<String> endedLines() {
        return Language.ENDER_DRAGON_ENDED;
    }

    @Override
    public List<String> adminUsage() {
        return Language.ENDER_DRAGON_COMMAND_USAGE_ADMIN;
    }

    @Override
    public List<String> playerUsage() {
        return Language.ENDER_DRAGON_COMMAND_USAGE_PLAYER;
    }
}
