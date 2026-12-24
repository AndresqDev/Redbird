package me.qiooip.lazarus.modules.economy.bukkit.command;

import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyApi;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyMessages;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.TestConsoleSender;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BalanceCommandTest {

    private FakeEconomyApi economy;
    private FakeEconomyMessages messages;
    private List<Runnable> async;
    private Map<String, OfflinePlayer> targets;
    private BalanceCommand command;

    @BeforeEach
    void setUp() {
        this.economy = new FakeEconomyApi();
        this.messages = new FakeEconomyMessages();
        this.messages.prefix("P");
        this.messages.put(EconomyMessage.COMMANDS_FOR_PLAYERS_ONLY, "players-only");
        this.messages.put(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND, "missing <player>");
        this.messages.put(EconomyMessage.BALANCE_SELF, "self <amount>");
        this.messages.put(EconomyMessage.BALANCE_OTHERS, "other <player> <amount>");
        this.async = new ArrayList<>();
        this.targets = new HashMap<>();
        this.command = new BalanceCommand(this.economy, this.messages, this.async::add,
            name -> this.targets.get(name));
    }

    @Test
    void consoleWithoutArgumentsIsRejectedOnlyWhenAsyncTaskRuns() {
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(this.command.execute(sender, "balance", new String[0]));
        assertTrue(sender.getMessages().isEmpty());
        assertEquals(1, this.async.size());
        assertTrue(this.economy.calls().isEmpty());

        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pplayers-only"), sender.getMessages());
    }

    @Test
    void playerWithoutArgumentsShowsOwnBalance() {
        FakePlayer bob = new FakePlayer("Bob");
        this.economy.putBalance(bob.asPlayer(), 500);

        assertTrue(this.command.execute(bob.asPlayer(), "balance", new String[0]));
        assertEquals(1, this.async.size());
        assertTrue(bob.messages().isEmpty());

        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pself 500"), bob.messages());
    }

    @Test
    void consoleWithTargetChecksOfflineRuleAndShowsTargetBalance() {
        TestConsoleSender sender = new TestConsoleSender();
        FakePlayer missing = new FakePlayer("Unknown").online(false).playedBefore(false);
        this.targets.put("Unknown", missing.asPlayer());

        assertTrue(this.command.execute(sender, "balance", new String[] {"Unknown"}));
        assertEquals(1, this.async.size());
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pmissing Unknown"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());

        sender.clearMessages();
        FakePlayer onlineNew = new FakePlayer("New").online(true).playedBefore(false);
        this.economy.putBalance(onlineNew.asPlayer(), 7);
        this.targets.put("New", onlineNew.asPlayer());

        assertTrue(this.command.execute(sender, "balance", new String[] {"New"}));
        assertEquals(1, this.async.size());
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pother New 7"), sender.getMessages());
    }

    @Test
    void playerCanQueryOfflineTargetAndReadsLiveMessagesWhenTaskRuns() {
        FakePlayer bob = new FakePlayer("Bob");
        FakePlayer alice = new FakePlayer("Alice").online(false).playedBefore(true);
        this.economy.putBalance(alice.asPlayer(), 42);
        this.targets.put("Alice", alice.asPlayer());

        this.messages.prefix("Old");
        this.messages.put(EconomyMessage.BALANCE_OTHERS, "old <player> <amount>");
        assertTrue(this.command.execute(bob.asPlayer(), "balance", new String[] {"Alice"}));

        this.messages.prefix("New");
        this.messages.put(EconomyMessage.BALANCE_OTHERS, "new <player> <amount>");
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Newnew Alice 42"), bob.messages());
        assertFalse(bob.messages().isEmpty());
    }
}
