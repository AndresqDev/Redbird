package me.qiooip.lazarus.modules.economy.bukkit.command;

import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import me.qiooip.lazarus.modules.economy.support.EconomyTestSupport;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyApi;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyMessages;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.TestConsoleSender;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayCommandTest {

    private FakeEconomyApi economy;
    private FakeEconomyMessages messages;
    private List<Runnable> async;
    private Map<String, OfflinePlayer> targets;
    private PayCommand command;

    @BeforeEach
    void setUp() {
        this.economy = new FakeEconomyApi();
        this.messages = new FakeEconomyMessages();
        this.messages.prefix("P");
        this.messages.put(EconomyMessage.COMMANDS_FOR_PLAYERS_ONLY, "players-only");
        this.messages.put(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND, "missing <player>");
        this.messages.put(EconomyMessage.COMMANDS_INVALID_NUMBER, "invalid-number");
        this.messages.put(EconomyMessage.PAY_USAGE, "usage");
        this.messages.put(EconomyMessage.CANNOT_SEND_TO_YOURSELF, "self-send");
        this.messages.put(EconomyMessage.TRANSACTION_INVALID_AMOUNT, "transaction-invalid");
        this.messages.put(EconomyMessage.TRANSACTION_MAX_AMOUNT, "transaction-max <player>");
        this.messages.put(EconomyMessage.TRANSACTION_MIN_AMOUNT, "transaction-min");
        this.messages.put(EconomyMessage.TRANSACTION_SUCCESS_SELF, "success-self <player> <amount>");
        this.messages.put(EconomyMessage.TRANSACTION_SUCCESS_OTHERS, "success-others <player> <amount>");
        this.async = new ArrayList<>();
        this.targets = new HashMap<>();
        this.command = new PayCommand(this.economy, this.messages, this.async::add,
            name -> this.targets.get(name));
    }

    @Test
    void consoleSenderIsRejectedSynchronouslyWithoutTaskOrLookup() {
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(this.command.execute(sender, "pay", new String[] {"Alice", "10"}));
        assertEquals(Collections.singletonList("Pplayers-only"), sender.getMessages());
        assertTrue(this.async.isEmpty());
        assertTrue(this.economy.calls().isEmpty());
    }

    @Test
    void missingArgumentsShowUsageInsideAsyncTask() {
        FakePlayer bob = new FakePlayer("Bob");

        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[0]));
        assertEquals(1, this.async.size());
        assertTrue(bob.messages().isEmpty());
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("Pusage"), bob.messages());

        bob.clearMessages();
        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Alice"}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("Pusage"), bob.messages());
    }

    @Test
    void offlineTargetCheckHappensBeforeNumberValidation() {
        FakePlayer bob = new FakePlayer("Bob");
        FakePlayer missing = new FakePlayer("Missing").online(false).playedBefore(false);
        this.targets.put("Missing", missing.asPlayer());

        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Missing", "abc"}));
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pmissing Missing"), bob.messages());
        assertEquals(0, this.economy.transferCalls());
        assertTrue(this.economy.calls().isEmpty());
    }

    @Test
    void selfPaymentUsesIdentityCheckBeforeNumberValidation() {
        FakePlayer bob = new FakePlayer("Bob");
        this.targets.put("Bob", bob.asPlayer());

        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Bob", "abc"}));
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pself-send"), bob.messages());
        assertEquals(0, this.economy.transferCalls());

        FakePlayer bobCopy = new FakePlayer(bob.getUniqueId(), bob.getName());
        this.targets.put("Bob", bobCopy.asPlayer());
        bob.clearMessages();

        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Bob", "10"}));
        this.async.remove(0).run();

        assertEquals(1, this.economy.transferCalls());
        assertSame(bob.asPlayer(), this.economy.lastTransferPlayer());
        assertSame(bobCopy.asPlayer(), this.economy.lastTransferTarget());
        assertEquals(10, this.economy.lastTransferAmount());
        assertEquals(Collections.singletonList("Psuccess-self Bob 10"), bob.messages());
        assertEquals(Collections.singletonList("Psuccess-others Bob 10"), bobCopy.messages());
    }

    @Test
    void invalidNumbersAreRejectedAndIntegerOrAllAreParsed() {
        FakePlayer bob = new FakePlayer("Bob");
        FakePlayer alice = new FakePlayer("Alice").online(false).playedBefore(true);
        this.targets.put("Alice", alice.asPlayer());

        String[] invalid = new String[] {"abc", "1.5", "99999999999", " 5"};
        for (String amount : invalid) {
            bob.clearMessages();
            assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Alice", amount}));
            this.async.remove(0).run();
            assertEquals(Collections.singletonList("Pinvalid-number"), bob.messages());
        }
        assertEquals(0, this.economy.transferCalls());

        bob.clearMessages();
        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Alice", "+5"}));
        this.async.remove(0).run();
        assertEquals(1, this.economy.transferCalls());
        assertEquals(5, this.economy.lastTransferAmount());
        assertEquals(Collections.singletonList("Psuccess-self Alice 5"), bob.messages());

        bob.clearMessages();
        this.economy.putBalance(bob.asPlayer(), 77);
        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[] {"Alice", "ALL"}));
        this.async.remove(0).run();
        assertEquals(2, this.economy.transferCalls());
        assertEquals(77, this.economy.lastTransferAmount());
        assertEquals(Collections.singletonList("Psuccess-self Alice 77"), bob.messages());
    }

    @Test
    void transactionResultsProduceExactMessagesAndNotifyOnlineTargetOnSuccess() {
        FakePlayer bob = new FakePlayer("Bob");
        FakePlayer alice = new FakePlayer("Alice").online(false).playedBefore(true);
        this.targets.put("Alice", alice.asPlayer());

        this.economy.transferResult(TransactionResult.INVALID_AMOUNT);
        this.runPay(bob, "Alice", "25");
        assertEquals(Collections.singletonList("Ptransaction-invalid"), bob.messages());

        bob.clearMessages();
        this.economy.transferResult(TransactionResult.MIN_BALANCE);
        this.runPay(bob, "Alice", "25");
        assertEquals(Collections.singletonList("Ptransaction-min"), bob.messages());

        bob.clearMessages();
        this.economy.transferResult(TransactionResult.MAX_BALANCE);
        this.runPay(bob, "Alice", "25");
        assertEquals(Collections.singletonList("Ptransaction-max Alice"), bob.messages());

        bob.clearMessages();
        this.economy.transferResult(TransactionResult.SUCCESS);
        this.runPay(bob, "Alice", "25");
        assertEquals(Collections.singletonList("Psuccess-self Alice 25"), bob.messages());
        assertTrue(alice.messages().isEmpty());

        alice.online(true);
        bob.clearMessages();
        this.runPay(bob, "Alice", "25");
        assertEquals(Collections.singletonList("Psuccess-self Alice 25"), bob.messages());
        assertEquals(Collections.singletonList("Psuccess-others Bob 25"), alice.messages());
    }

    @Test
    void liveMessagesAreReadWhenAsyncTaskRuns() {
        FakePlayer bob = new FakePlayer("Bob");

        this.messages.prefix("Old");
        this.messages.put(EconomyMessage.PAY_USAGE, "old-usage");
        assertTrue(this.command.execute(bob.asPlayer(), "pay", new String[0]));

        this.messages.prefix("New");
        this.messages.put(EconomyMessage.PAY_USAGE, "new-usage");
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Newnew-usage"), bob.messages());
    }

    @Test
    void nonConsoleNonPlayerSenderFailsWithCastInsideAsyncTask() {
        CommandSender sender = EconomyTestSupport.sender("Rcon");

        assertTrue(this.command.execute(sender, "pay", new String[] {"Alice", "10"}));
        assertEquals(1, this.async.size());
        assertThrows(ClassCastException.class, () -> this.async.remove(0).run());
        assertTrue(this.economy.calls().isEmpty());
    }

    private void runPay(FakePlayer sender, String target, String amount) {
        assertTrue(this.command.execute(sender.asPlayer(), "pay", new String[] {target, amount}));
        this.async.remove(0).run();
    }
}
