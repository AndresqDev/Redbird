package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.EconomyMessages;

import java.util.List;

public final class LegacyEconomyMessages implements EconomyMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(EconomyMessage message) {
        switch (message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_PLAYER_NOT_FOUND: return Language.COMMANDS_PLAYER_NOT_FOUND;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case BALANCE_SELF: return Language.ECONOMY_BALANCE_SELF;
            case BALANCE_OTHERS: return Language.ECONOMY_BALANCE_OTHERS;
            case PAY_USAGE: return Language.ECONOMY_PAY_USAGE;
            case BALANCE_CHANGED: return Language.ECONOMY_BALANCE_CHANGED;
            case BALANCE_CHANGED_STAFF: return Language.ECONOMY_BALANCE_CHANGED_STAFF;
            case CANNOT_SEND_TO_YOURSELF: return Language.ECONOMY_CANNOT_SEND_TO_YOURSELF;
            case TRANSACTION_INVALID_AMOUNT: return Language.TRANSACTION_INVALID_AMOUNT;
            case TRANSACTION_MAX_AMOUNT: return Language.TRANSACTION_MAX_AMOUNT;
            case TRANSACTION_MIN_AMOUNT: return Language.TRANSACTION_MIN_AMOUNT;
            case TRANSACTION_SUCCESS_SELF: return Language.TRANSACTION_SUCCESS_SELF;
            case TRANSACTION_SUCCESS_OTHERS: return Language.TRANSACTION_SUCCESS_OTHERS;
            default: throw new IllegalArgumentException("Unknown economy message: " + message);
        }
    }

    @Override
    public List<String> adminUsage() {
        return Language.ECONOMY_ADMIN_COMMAND_USAGE;
    }
}
