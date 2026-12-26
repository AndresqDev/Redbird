package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.api.ChatMessages;

import java.util.List;

public final class LegacyChatMessages implements ChatMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(ChatMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case LFF_COMMAND_ALREADY_IN_FACTION: return Language.LFF_COMMAND_ALREADY_IN_FACTION;
            case LFF_COMMAND_COOLDOWN: return Language.LFF_COMMAND_COOLDOWN;
            case LFF_COMMAND_COOLDOWN_EXPIRED: return Language.LFF_COMMAND_COOLDOWN_EXPIRED;
            default: throw new IllegalArgumentException("Unknown chat message: " + message);
        }
    }

    @Override
    public List<String> lffCommandMessage() {
        return Language.LFF_COMMAND_MESSAGE;
    }
}
