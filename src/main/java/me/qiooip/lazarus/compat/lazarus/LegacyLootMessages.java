package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;

import java.util.List;

public final class LegacyLootMessages implements LootMessages {

    @Override
    public String prefix() {
        return Language.LOOT_PREFIX;
    }

    @Override
    public List<String> playerUsage() {
        return Language.LOOT_COMMAND_USAGE_PLAYER;
    }

    @Override
    public List<String> adminUsage() {
        return Language.LOOT_COMMAND_USAGE_ADMIN;
    }

    @Override
    public String message(LootMessage message) {
        switch(message) {
            case COMMAND_HEADER: return Language.LOOT_COMMAND_HEADER;
            case COMMAND_FOOTER: return Language.LOOT_COMMAND_FOOTER;
            case LIST_TITLE: return Language.LOOT_LIST_TITLE;
            case LIST_FORMAT: return Language.LOOT_LIST_FORMAT;
            case DOESNT_EXIST: return Language.LOOT_EXCEPTION_DOESNT_EXIST;
            case CLEAR_USAGE: return Language.LOOT_CLEAR_USAGE;
            case CLEAR_CLEARED: return Language.LOOT_CLEAR_CLEARED;
            case EDIT_USAGE: return Language.LOOT_EDIT_USAGE;
            case EDIT_EDITED: return Language.LOOT_EDIT_EDITED;
            case SET_AMOUNT_USAGE: return Language.LOOT_SET_AMOUNT_USAGE;
            case SET_AMOUNT_CHANGED: return Language.LOOT_SET_AMOUNT_CHANGED;
            case VIEW_USAGE: return Language.LOOT_VIEW_USAGE;
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            default: throw new IllegalArgumentException("Unknown loot message: " + message);
        }
    }
}
