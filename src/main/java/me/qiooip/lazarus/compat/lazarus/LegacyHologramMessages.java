package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;

import java.util.Collections;
import java.util.List;

public final class LegacyHologramMessages implements HologramMessages {

    @Override
    public String prefix() {
        return Language.HOLOGRAMS_PREFIX;
    }

    @Override
    public List<String> adminUsage() {
        return Language.HOLOGRAMS_COMMAND_USAGE;
    }

    @Override
    public List<String> playerUsage() {
        return Collections.singletonList(Language.COMMANDS_NO_PERMISSION);
    }

    @Override
    public String message(HologramMessage message) {
        switch(message) {
            case COMMAND_HEADER: return Language.HOLOGRAMS_COMMAND_HEADER;
            case COMMAND_FOOTER: return Language.HOLOGRAMS_COMMAND_FOOTER;
            case EXCEPTIONS_DOESNT_EXIST: return Language.HOLOGRAMS_EXCEPTIONS_DOESNT_EXIST;
            case EXCEPTIONS_TYPE_NOT_FOUND: return Language.HOLOGRAMS_EXCEPTIONS_TYPE_NOT_FOUND;
            case EXCEPTIONS_TYPE_MUST_BE_NORMAL: return Language.HOLOGRAMS_EXCEPTIONS_TYPE_MUST_BE_NORMAL;
            case EXCEPTIONS_LINE_DOESNT_EXIST: return Language.HOLOGRAMS_EXCEPTIONS_LINE_DOESNT_EXIST;
            case EXCEPTIONS_CANT_INSERT_LINE: return Language.HOLOGRAMS_EXCEPTIONS_CANT_INSERT_LINE;
            case ADD_LINE_USAGE: return Language.HOLOGRAMS_ADD_LINE_USAGE;
            case ADD_LINE_LINE_ADDED: return Language.HOLOGRAMS_ADD_LINE_LINE_ADDED;
            case CREATE_USAGE: return Language.HOLOGRAMS_CREATE_USAGE;
            case CREATE_CREATED: return Language.HOLOGRAMS_CREATE_CREATED;
            case DELETE_USAGE: return Language.HOLOGRAMS_DELETE_USAGE;
            case DELETE_DELETED: return Language.HOLOGRAMS_DELETE_DELETED;
            case INSERT_LINE_USAGE: return Language.HOLOGRAMS_INSERT_LINE_USAGE;
            case INSERT_LINE_INSERTED: return Language.HOLOGRAMS_INSERT_LINE_INSERTED;
            case LIST_NO_HOLOGRAMS: return Language.HOLOGRAMS_LIST_NO_HOLOGRAMS;
            case LIST_TITLE: return Language.HOLOGRAMS_LIST_TITLE;
            case LIST_FORMAT: return Language.HOLOGRAMS_LIST_FORMAT;
            case REMOVE_LINE_USAGE: return Language.HOLOGRAMS_REMOVE_LINE_USAGE;
            case REMOVE_LINE_REMOVED: return Language.HOLOGRAMS_REMOVE_LINE_REMOVED;
            case TELEPORT_USAGE: return Language.HOLOGRAMS_TELEPORT_USAGE;
            case TELEPORT_TELEPORTED: return Language.HOLOGRAMS_TELEPORT_TELEPORTED;
            case TELEPORT_HERE_USAGE: return Language.HOLOGRAMS_TELEPORT_HERE_USAGE;
            case TELEPORT_HERE_TELEPORTED: return Language.HOLOGRAMS_TELEPORT_HERE_TELEPORTED;
            case UPDATE_LINE_USAGE: return Language.HOLOGRAMS_UPDATE_LINE_USAGE;
            case UPDATE_LINE_UPDATED: return Language.HOLOGRAMS_UPDATE_LINE_UPDATED;
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            default: throw new IllegalArgumentException("Unknown hologram message: " + message);
        }
    }
}
