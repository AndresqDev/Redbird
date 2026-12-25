package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessage;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessages;

public final class LegacyMapkitMessages implements MapkitMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(MapkitMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case MAPKIT_EDIT_MESSAGE: return Language.MAPKIT_EDIT_MESSAGE;
            default: throw new IllegalArgumentException("Unknown mapkit message: " + message);
        }
    }
}
