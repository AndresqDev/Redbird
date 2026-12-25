package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.api.KingMessages;

import java.util.List;

public final class LegacyKingMessages implements KingMessages {

    @Override
    public String prefix() {
        return Language.KING_PREFIX;
    }

    @Override
    public List<String> adminUsage() {
        return Language.KING_COMMAND_USAGE_ADMIN;
    }

    @Override
    public List<String> kingSlain() {
        return Language.KING_KING_SLAIN;
    }

    @Override
    public String message(KingMessage message) {
        switch(message) {
            case KING_KINGS_LOCATION: return Language.KING_KINGS_LOCATION;
            case EXCEPTION_ALREADY_RUNNING: return Language.KING_EXCEPTION_ALREADY_RUNNING;
            case EXCEPTION_NOT_RUNNING: return Language.KING_EXCEPTION_NOT_RUNNING;
            case EXCEPTION_ITEM_DROP_DENY: return Language.KING_EXCEPTION_ITEM_DROP_DENY;
            case START_USAGE: return Language.KING_START_USAGE;
            case START_STARTED: return Language.KING_START_STARTED;
            case STOP_STOPPED: return Language.KING_STOP_STOPPED;
            case COMMANDS_COMMAND_NOT_FOUND: return Language.COMMANDS_COMMAND_NOT_FOUND;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            default: throw new IllegalArgumentException("Unknown king message: " + message);
        }
    }
}
