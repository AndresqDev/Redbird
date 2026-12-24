package me.qiooip.lazarus.modules.economy.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyEconomyMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEconomySettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyEconomyAdaptersTest {

    @Test
    void economyMessagesReadLiveLanguageFieldsAndMapEveryKey() {
        String oldPrefix = Language.PREFIX;
        String oldForPlayers = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldNotFound = Language.COMMANDS_PLAYER_NOT_FOUND;
        String oldInvalidNumber = Language.COMMANDS_INVALID_NUMBER;
        String oldNoPermission = Language.COMMANDS_NO_PERMISSION;
        String oldBalanceSelf = Language.ECONOMY_BALANCE_SELF;
        String oldBalanceOthers = Language.ECONOMY_BALANCE_OTHERS;
        String oldPayUsage = Language.ECONOMY_PAY_USAGE;
        String oldBalanceChanged = Language.ECONOMY_BALANCE_CHANGED;
        String oldBalanceChangedStaff = Language.ECONOMY_BALANCE_CHANGED_STAFF;
        String oldCannotSend = Language.ECONOMY_CANNOT_SEND_TO_YOURSELF;
        String oldInvalidAmount = Language.TRANSACTION_INVALID_AMOUNT;
        String oldMaxAmount = Language.TRANSACTION_MAX_AMOUNT;
        String oldMinAmount = Language.TRANSACTION_MIN_AMOUNT;
        String oldSuccessSelf = Language.TRANSACTION_SUCCESS_SELF;
        String oldSuccessOthers = Language.TRANSACTION_SUCCESS_OTHERS;
        List<String> oldAdminUsage = Language.ECONOMY_ADMIN_COMMAND_USAGE;

        try {
            Language.PREFIX = "&aP";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "&cForPlayers";
            Language.COMMANDS_PLAYER_NOT_FOUND = "&cNotFound";
            Language.COMMANDS_INVALID_NUMBER = "&cInvalidNumber";
            Language.COMMANDS_NO_PERMISSION = "&cNoPermission";
            Language.ECONOMY_BALANCE_SELF = "&dBalanceSelf";
            Language.ECONOMY_BALANCE_OTHERS = "&dBalanceOthers";
            Language.ECONOMY_PAY_USAGE = "&dPayUsage";
            Language.ECONOMY_BALANCE_CHANGED = "&dBalanceChanged";
            Language.ECONOMY_BALANCE_CHANGED_STAFF = "&dBalanceChangedStaff";
            Language.ECONOMY_CANNOT_SEND_TO_YOURSELF = "&dCannotSend";
            Language.TRANSACTION_INVALID_AMOUNT = "&cInvalidAmount";
            Language.TRANSACTION_MAX_AMOUNT = "&cMaxAmount";
            Language.TRANSACTION_MIN_AMOUNT = "&cMinAmount";
            Language.TRANSACTION_SUCCESS_SELF = "&aSuccessSelf";
            Language.TRANSACTION_SUCCESS_OTHERS = "&aSuccessOthers";
            Language.ECONOMY_ADMIN_COMMAND_USAGE = Arrays.asList("u1", "u2");

            LegacyEconomyMessages messages = new LegacyEconomyMessages();
            assertEquals("&aP", messages.prefix());
            assertEquals(Arrays.asList("u1", "u2"), messages.adminUsage());
            assertEquals("&cForPlayers", messages.message(EconomyMessage.COMMANDS_FOR_PLAYERS_ONLY));
            assertEquals("&cNotFound", messages.message(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND));
            assertEquals("&cInvalidNumber", messages.message(EconomyMessage.COMMANDS_INVALID_NUMBER));
            assertEquals("&cNoPermission", messages.message(EconomyMessage.COMMANDS_NO_PERMISSION));
            assertEquals("&dBalanceSelf", messages.message(EconomyMessage.BALANCE_SELF));
            assertEquals("&dBalanceOthers", messages.message(EconomyMessage.BALANCE_OTHERS));
            assertEquals("&dPayUsage", messages.message(EconomyMessage.PAY_USAGE));
            assertEquals("&dBalanceChanged", messages.message(EconomyMessage.BALANCE_CHANGED));
            assertEquals("&dBalanceChangedStaff", messages.message(EconomyMessage.BALANCE_CHANGED_STAFF));
            assertEquals("&dCannotSend", messages.message(EconomyMessage.CANNOT_SEND_TO_YOURSELF));
            assertEquals("&cInvalidAmount", messages.message(EconomyMessage.TRANSACTION_INVALID_AMOUNT));
            assertEquals("&cMaxAmount", messages.message(EconomyMessage.TRANSACTION_MAX_AMOUNT));
            assertEquals("&cMinAmount", messages.message(EconomyMessage.TRANSACTION_MIN_AMOUNT));
            assertEquals("&aSuccessSelf", messages.message(EconomyMessage.TRANSACTION_SUCCESS_SELF));
            assertEquals("&aSuccessOthers", messages.message(EconomyMessage.TRANSACTION_SUCCESS_OTHERS));

            for (EconomyMessage message : EconomyMessage.values()) {
                assertTrue(messages.message(message) != null);
            }

            Language.PREFIX = "&bChanged";
            Language.ECONOMY_BALANCE_SELF = "&6ChangedSelf";
            Language.ECONOMY_ADMIN_COMMAND_USAGE = Collections.singletonList("changed");
            assertEquals("&bChanged", messages.prefix());
            assertEquals("&6ChangedSelf", messages.message(EconomyMessage.BALANCE_SELF));
            assertEquals(Collections.singletonList("changed"), messages.adminUsage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldForPlayers;
            Language.COMMANDS_PLAYER_NOT_FOUND = oldNotFound;
            Language.COMMANDS_INVALID_NUMBER = oldInvalidNumber;
            Language.COMMANDS_NO_PERMISSION = oldNoPermission;
            Language.ECONOMY_BALANCE_SELF = oldBalanceSelf;
            Language.ECONOMY_BALANCE_OTHERS = oldBalanceOthers;
            Language.ECONOMY_PAY_USAGE = oldPayUsage;
            Language.ECONOMY_BALANCE_CHANGED = oldBalanceChanged;
            Language.ECONOMY_BALANCE_CHANGED_STAFF = oldBalanceChangedStaff;
            Language.ECONOMY_CANNOT_SEND_TO_YOURSELF = oldCannotSend;
            Language.TRANSACTION_INVALID_AMOUNT = oldInvalidAmount;
            Language.TRANSACTION_MAX_AMOUNT = oldMaxAmount;
            Language.TRANSACTION_MIN_AMOUNT = oldMinAmount;
            Language.TRANSACTION_SUCCESS_SELF = oldSuccessSelf;
            Language.TRANSACTION_SUCCESS_OTHERS = oldSuccessOthers;
            Language.ECONOMY_ADMIN_COMMAND_USAGE = oldAdminUsage;
        }
    }

    @Test
    void economySettingsReadsLiveConfigMaxBalance() {
        int oldMaxBalance = Config.MAX_BALANCE;

        try {
            Config.MAX_BALANCE = 123;
            LegacyEconomySettings settings = new LegacyEconomySettings();
            assertEquals(123, settings.maxBalance());

            Config.MAX_BALANCE = 456;
            assertEquals(456, settings.maxBalance());
        } finally {
            Config.MAX_BALANCE = oldMaxBalance;
        }
    }
}
