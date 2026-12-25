package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessage;
import me.qiooip.lazarus.modules.messaging.api.MessagingMessages;

public final class LegacyMessagingMessages implements MessagingMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(MessagingMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case MESSAGE_USAGE: return Language.MESSAGE_USAGE;
            case MESSAGE_SEND_FORMAT: return Language.MESSAGE_SEND_FORMAT;
            case MESSAGE_RECEIVE_FORMAT: return Language.MESSAGE_RECEIVE_FORMAT;
            case MESSAGE_MESSAGES_DISABLED: return Language.MESSAGE_MESSAGES_DISABLED;
            case REPLY_USAGE: return Language.REPLY_USAGE;
            case REPLY_NOBODY_TO_REPLY: return Language.REPLY_NOBODY_TO_REPLY;
            case SOCIAL_SPY_ENABLED: return Language.SOCIAL_SPY_ENABLED;
            case SOCIAL_SPY_DISABLED: return Language.SOCIAL_SPY_DISABLED;
            case SOCIAL_SPY_MESSAGE_FORMAT: return Language.SOCIAL_SPY_MESSAGE_FORMAT;
            case TOGGLE_MESSAGES_TOGGLED_ON: return Language.TOGGLE_MESSAGES_TOGGLED_ON;
            case TOGGLE_MESSAGES_TOGGLED_OFF: return Language.TOGGLE_MESSAGES_TOGGLED_OFF;
            case TOGGLE_SOUNDS_TOGGLED_ON: return Language.TOGGLE_SOUNDS_TOGGLED_ON;
            case TOGGLE_SOUNDS_TOGGLED_OFF: return Language.TOGGLE_SOUNDS_TOGGLED_OFF;
            default: throw new IllegalArgumentException("Unknown messaging message: " + message);
        }
    }
}
