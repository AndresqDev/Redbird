package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import me.qiooip.lazarus.modules.settings.api.SettingsMessages;

public final class LegacySettingsMessages implements SettingsMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(SettingsMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case TOGGLE_PUBLIC_CHAT_TOGGLED_ON: return Language.TOGGLE_PUBLIC_CHAT_TOGGLED_ON;
            case TOGGLE_PUBLIC_CHAT_TOGGLED_OFF: return Language.TOGGLE_PUBLIC_CHAT_TOGGLED_OFF;
            case TOGGLE_COBBLE_TOGGLED_ON: return Language.TOGGLE_COBBLE_TOGGLED_ON;
            case TOGGLE_COBBLE_TOGGLED_OFF: return Language.TOGGLE_COBBLE_TOGGLED_OFF;
            case TOGGLE_DEATHMESSAGES_TOGGLED_ON: return Language.TOGGLE_DEATHMESSAGES_TOGGLED_ON;
            case TOGGLE_DEATHMESSAGES_TOGGLED_OFF: return Language.TOGGLE_DEATHMESSAGES_TOGGLED_OFF;
            case TOGGLE_FOUND_ORE_TOGGLED_ON: return Language.TOGGLE_FOUND_ORE_TOGGLED_ON;
            case TOGGLE_FOUND_ORE_TOGGLED_OFF: return Language.TOGGLE_FOUND_ORE_TOGGLED_OFF;
            case TOGGLE_LIGHTNING_TOGGLED_ON: return Language.TOGGLE_LIGHTNING_TOGGLED_ON;
            case TOGGLE_LIGHTNING_TOGGLED_OFF: return Language.TOGGLE_LIGHTNING_TOGGLED_OFF;
            case TOGGLE_SCOREBOARD_TOGGLED_ON: return Language.TOGGLE_SCOREBOARD_TOGGLED_ON;
            case TOGGLE_SCOREBOARD_TOGGLED_OFF: return Language.TOGGLE_SCOREBOARD_TOGGLED_OFF;
            default: throw new IllegalArgumentException("Unknown settings message: " + message);
        }
    }
}
