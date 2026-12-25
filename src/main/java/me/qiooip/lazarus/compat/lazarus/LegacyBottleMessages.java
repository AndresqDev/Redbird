package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.bottle.api.BottleMessage;
import me.qiooip.lazarus.modules.bottle.api.BottleMessages;

public final class LegacyBottleMessages implements BottleMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(BottleMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case BOTTLE_USAGE: return Language.BOTTLE_USAGE;
            case BOTTLE_NOT_ENOUGH_LEVELS: return Language.BOTTLE_NOT_ENOUGH_LEVELS;
            case FILL_BOTTLE_NO_GLASS_BOTTLE: return Language.FILL_BOTTLE_NO_GLASS_BOTTLE;
            case FILL_BOTTLE_CHEST_NOT_FOUND: return Language.FILL_BOTTLE_CHEST_NOT_FOUND;
            case FILL_BOTTLE_ALREADY_FULL: return Language.FILL_BOTTLE_ALREADY_FULL;
            case FILL_BOTTLE_FILLED: return Language.FILL_BOTTLE_FILLED;
            default: throw new IllegalArgumentException("Unknown bottle message: " + message);
        }
    }
}
