package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessages;

import java.util.List;

public final class LegacyChatControlMessages implements ChatControlMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(ChatControlMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_DURATION: return Language.COMMANDS_INVALID_DURATION;
            case CHAT_MUTED: return Language.CHAT_MUTED;
            case CHAT_UNMUTED: return Language.CHAT_UNMUTED;
            case CHAT_DELAY_BROADCAST: return Language.CHAT_DELAY_BROADCAST;
            case CHAT_CLEAR_BROADCAST: return Language.CHAT_CLEAR_BROADCAST;
            case CHAT_EVENT_MUTED_MESSAGE: return Language.CHAT_EVENT_MUTED_MESSAGE;
            case CHAT_COOLDOWN_MESSAGE: return Language.CHAT_COOLDOWN_MESSAGE;
            case CHAT_FOUNDORE_ENABLED: return Language.CHAT_FOUNDORE_ENABLED;
            case CHAT_FOUNDORE_DISABLED: return Language.CHAT_FOUNDORE_DISABLED;
            default: throw new IllegalArgumentException("Unknown chat control message: " + message);
        }
    }

    @Override
    public List<String> usageLines() {
        return Language.CHAT_USAGE;
    }
}
