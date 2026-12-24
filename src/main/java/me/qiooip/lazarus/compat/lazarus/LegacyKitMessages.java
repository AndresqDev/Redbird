package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;

import java.util.List;

public final class LegacyKitMessages implements KitMessages {

    @Override
    public String kitPrefix() {
        return Language.KIT_PREFIX;
    }

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public List<String> playerUsage() {
        return Language.KITS_COMMAND_USAGE_PLAYER;
    }

    @Override
    public List<String> adminUsage() {
        return Language.KITS_COMMAND_USAGE_ADMIN;
    }

    @Override
    public String message(KitMessage message) {
        switch (message) {
            case STAFF_MODE_INTERACT_DENY: return Language.STAFF_MODE_INTERACT_DENY;
            case APPLIED_OTHERS: return Language.KITS_APPLIED_OTHERS;
            case EQUIPPED: return Language.KITS_EQUIPPED;
            case ONE_TIME_ONLY: return Language.KITS_EXCEPTION_ONE_TIME_ONLY;
            case COOLDOWN: return Language.KITS_EXCEPTION_COOLDOWN;
            case NO_PERMISSION: return Language.KITS_EXCEPTION_NO_PERMISSION;
            case ALREADY_EXISTS: return Language.KITS_EXCEPTION_ALREADY_EXISTS;
            case DOESNT_EXISTS: return Language.KITS_EXCEPTION_DOESNT_EXISTS;
            case FULL_INVENTORY: return Language.KITS_EXCEPTION_FULL_INVENTORY;
            case KITMAP_ONLY_IN_SAFEZONE: return Language.KITS_EXCEPTION_KITMAP_ONLY_IN_SAFEZONE;
            case CREATE_USAGE: return Language.KITS_CREATE_USAGE;
            case CREATE_CREATED: return Language.KITS_CREATE_CREATED;
            case CREATE_INVALID_KIT_TYPE: return Language.KITS_CREATE_INVALID_KIT_TYPE;
            case EDIT_USAGE: return Language.KITS_EDIT_USAGE;
            case EDIT_EDITED: return Language.KITS_EDIT_EDITED;
            case GIVE_USAGE: return Language.KITS_GIVE_USAGE;
            case LIST_NO_KITS: return Language.KITS_LIST_NO_KITS;
            case LIST_FORMAT: return Language.KITS_LIST_FORMAT;
            case REMOVE_USAGE: return Language.KITS_REMOVE_USAGE;
            case REMOVE_REMOVED: return Language.KITS_REMOVE_REMOVED;
            case REMOVE_CANNOT_REMOVE_SPECIAL_EVENT_KIT: return Language.KITS_REMOVE_CANNOT_REMOVE_SPECIAL_EVENT_KIT;
            case SET_DELAY_USAGE: return Language.KITS_SET_DELAY_USAGE;
            case SET_DELAY_CHANGED: return Language.KITS_SET_DELAY_CHANGED;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_DURATION: return Language.COMMANDS_INVALID_DURATION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            default: throw new IllegalArgumentException("Unknown kit message: " + message);
        }
    }
}
