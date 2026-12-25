package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.filter.api.FilterMessage;
import me.qiooip.lazarus.modules.filter.api.FilterMessages;

import java.util.List;

public final class LegacyFilterMessages implements FilterMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(FilterMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case ITEMS_INVALID_NAME: return Language.ITEMS_INVALID_NAME;
            case FILTER_ADDED: return Language.FILTER_ADDED;
            case FILTER_REMOVED: return Language.FILTER_REMOVED;
            case FILTER_CLEARED: return Language.FILTER_CLEARED;
            case FILTER_EMPTY: return Language.FILTER_EMPTY;
            case FILTER_TOGGLED_ON: return Language.FILTER_TOGGLED_ON;
            case FILTER_TOGGLED_OFF: return Language.FILTER_TOGGLED_OFF;
            case FILTER_ALREADY_FILTERED: return Language.FILTER_ALREADY_FILTERED;
            case FILTER_NOT_FILTERED: return Language.FILTER_NOT_FILTERED;
            default: throw new IllegalArgumentException("Unknown filter message: " + message);
        }
    }

    @Override
    public List<String> listLines() {
        return Language.FILTER_LIST_MESSAGE;
    }

    @Override
    public List<String> usageLines() {
        return Language.FILTER_USAGE;
    }
}
