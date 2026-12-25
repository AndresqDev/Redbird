package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessages;

public final class LegacyGoldenAppleMessages implements GoldenAppleMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(GoldenAppleMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case GOLDEN_APPLE_NO_COOLDOWNS: return Language.GOLDEN_APPLE_NO_COOLDOWNS;
            case NORMAL_APPLE_COOLDOWN_STARTED: return Language.NORMAL_APPLE_COOLDOWN_STARTED;
            case NORMAL_APPLE_COOLDOWN_DENY: return Language.NORMAL_APPLE_COOLDOWN_DENY;
            case NORMAL_APPLE_COMMAND_MESSAGE: return Language.NORMAL_APPLE_COMMAND_MESSAGE;
            case ENCHANTED_APPLE_COOLDOWN_STARTED: return Language.ENCHANTED_APPLE_COOLDOWN_STARTED;
            case ENCHANTED_APPLE_COOLDOWN_DENY: return Language.ENCHANTED_APPLE_COOLDOWN_DENY;
            case ENCHANTED_APPLE_COMMAND_MESSAGE: return Language.ENCHANTED_APPLE_COMMAND_MESSAGE;
            default: throw new IllegalArgumentException("Unknown golden apple message: " + message);
        }
    }
}
