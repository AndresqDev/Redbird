package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessages;

import java.util.List;

public final class LegacyDeathbanMessages implements DeathbanMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(DeathbanMessage message) {
        switch(message) {
            case DEATHBAN_BAN_MESSAGE: return Language.DEATHBAN_BAN_MESSAGE;
            case DEATHBAN_JOIN_AGAIN_FOR_REVIVE: return Language.DEATHBAN_JOIN_AGAIN_FOR_REVIVE;
            case DEATHBAN_PLAYER_NOT_DEATHBANNED: return Language.DEATHBAN_PLAYER_NOT_DEATHBANNED;
            case DEATHBAN_REVIVED_PLAYER: return Language.DEATHBAN_REVIVED_PLAYER;
            case DEATHBAN_EOTW_MESSAGE: return Language.DEATHBAN_EOTW_MESSAGE;
            case LIVES_CHECK_SELF: return Language.LIVES_CHECK_SELF;
            case LIVES_CHECK_OTHERS: return Language.LIVES_CHECK_OTHERS;
            case LIVES_PLAYER_NOT_DEATHBANNED: return Language.LIVES_PLAYER_NOT_DEATHBANNED;
            case LIVES_SUCCESSFULLY_REVIVED_PLAYER: return Language.LIVES_SUCCESSFULLY_REVIVED_PLAYER;
            case LIVES_SUCCESSFULLY_SENT_LIVES: return Language.LIVES_SUCCESSFULLY_SENT_LIVES;
            case LIVES_SUCCESSFULLY_RECEIVED_LIVES: return Language.LIVES_SUCCESSFULLY_RECEIVED_LIVES;
            case LIVES_CAN_NOT_SEND_LIVES_TO_YOURSELF: return Language.LIVES_CAN_NOT_SEND_LIVES_TO_YOURSELF;
            case LIVES_ADD_USAGE: return Language.LIVES_ADD_USAGE;
            case LIVES_ADDED: return Language.LIVES_ADDED;
            case LIVES_ADD_RECEIVED: return Language.LIVES_ADD_RECEIVED;
            case LIVES_SET_USAGE: return Language.LIVES_SET_USAGE;
            case LIVES_SET: return Language.LIVES_SET;
            case LIVES_SET_RECEIVED: return Language.LIVES_SET_RECEIVED;
            case LIVES_ZERO_LIVES: return Language.LIVES_ZERO_LIVES;
            case LIVES_NOT_ENOUGH_LIVES: return Language.LIVES_NOT_ENOUGH_LIVES;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_FOUND: return Language.COMMANDS_PLAYER_NOT_FOUND;
            default: throw new IllegalArgumentException("Unknown deathban message: " + message);
        }
    }

    @Override
    public List<String> deathbanCommandUsage() {
        return Language.DEATHBAN_COMMAND_USAGE;
    }

    @Override
    public List<String> deathbanCommandCheck() {
        return Language.DEATHBAN_COMMAND_CHECK;
    }

    @Override
    public List<String> livesUsage() {
        return Language.LIVES_USAGE;
    }
}
