package me.qiooip.lazarus.modules.economy.bukkit.command;

import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyApi;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyMessages;
import me.qiooip.lazarus.modules.economy.support.FakeEconomySettings;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.TestConsoleSender;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EconomyCommandTest {

    private FakeEconomyApi economy;
    private FakeEconomyMessages messages;
    private FakeEconomySettings settings;
    private List<Runnable> async;
    private Map<String, OfflinePlayer> targets;
    private EconomyCommand command;

    @BeforeEach
    void setUp() {
        this.economy = new FakeEconomyApi();
        this.messages = new FakeEconomyMessages();
        this.messages.prefix("P");
        this.messages.put(EconomyMessage.COMMANDS_NO_PERMISSION, "no-permission");
        this.messages.put(EconomyMessage.COMMANDS_PLAYER_NOT_FOUND, "missing <player>");
        this.messages.put(EconomyMessage.COMMANDS_INVALID_NUMBER, "invalid-number");
        this.messages.put(EconomyMessage.BALANCE_CHANGED_STAFF, "staff <player> <sender> <amount>");
        this.messages.put(EconomyMessage.BALANCE_CHANGED, "changed <sender> <amount>");
        this.messages.adminUsage(new ArrayList<>(Arrays.asList("usage1", "usage2")));
        this.settings = new FakeEconomySettings(1000);
        this.async = new ArrayList<>();
        this.targets = new HashMap<>();
        this.command = new EconomyCommand(this.economy, this.messages, this.settings, this.async::add,
            name -> this.targets.get(name));
    }

    @Test
    void missingPermissionIsRejectedSynchronouslyWithoutTaskOrLookup() {
        TestConsoleSender sender = new TestConsoleSender();

        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Alice", "10"}));
        assertEquals(Collections.singletonList("Pno-permission"), sender.getMessages());
        assertTrue(this.async.isEmpty());
        assertTrue(this.economy.calls().isEmpty());
        assertEquals(0, this.settings.reads());
    }

    @Test
    void fewerThanThreeArgumentsShowLiveAdminUsageWithoutPrefix() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");

        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Alice"}));
        assertTrue(sender.getMessages().isEmpty());
        assertEquals(1, this.async.size());

        this.messages.adminUsage(Arrays.asList("new1", "new2", "new3"));
        this.async.remove(0).run();

        assertEquals(Arrays.asList("new1", "new2", "new3"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());

        sender.clearMessages();
        this.messages.adminUsage(Collections.singletonList("only"));
        assertTrue(this.command.execute(sender, "economy", new String[0]));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("only"), sender.getMessages());
    }

    @Test
    void offlineTargetAndInvalidNumberAreRejectedBeforeMutation() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer missing = new FakePlayer("Missing").online(false).playedBefore(false);
        this.targets.put("Missing", missing.asPlayer());

        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Missing", "abc"}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("Pmissing Missing"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());

        sender.clearMessages();
        FakePlayer alice = new FakePlayer("Alice");
        this.targets.put("Alice", alice.asPlayer());

        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Alice", "abc"}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("Pinvalid-number"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());

        sender.clearMessages();
        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Alice", "99999999999"}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("Pinvalid-number"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());
        assertEquals(0, this.settings.reads());
    }

    @Test
    void giveAndAddClampToMaxBalanceAndNotifyStaffAndOnlineTarget() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer alice = new FakePlayer("Alice");
        this.targets.put("Alice", alice.asPlayer());
        this.economy.putBalance(alice.asPlayer(), 950);

        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Alice", "100"}));
        this.async.remove(0).run();

        assertEquals(Collections.singletonList(1000), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 1000"), sender.getMessages());
        assertEquals(Collections.singletonList("Pchanged Console 1000"), alice.messages());

        sender.clearMessages();
        alice.clearMessages();
        this.economy.setAmounts().clear();
        this.economy.putBalance(alice.asPlayer(), 990);

        assertTrue(this.command.execute(sender, "economy", new String[] {"ADD", "Alice", "20"}));
        this.async.remove(0).run();

        assertEquals(Collections.singletonList(1000), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 1000"), sender.getMessages());
        assertEquals(Collections.singletonList("Pchanged Console 1000"), alice.messages());
    }

    @Test
    void removeUsesAbsoluteAmountAndClampsToZero() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer alice = new FakePlayer("Alice");
        this.targets.put("Alice", alice.asPlayer());
        this.economy.putBalance(alice.asPlayer(), 30);

        assertTrue(this.command.execute(sender, "economy", new String[] {"remove", "Alice", "-50"}));
        this.async.remove(0).run();

        assertEquals(Collections.singletonList(0), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 0"), sender.getMessages());
        assertEquals(Collections.singletonList("Pchanged Console 0"), alice.messages());

        sender.clearMessages();
        alice.clearMessages();
        this.economy.setAmounts().clear();
        this.economy.putBalance(alice.asPlayer(), 100);

        assertTrue(this.command.execute(sender, "economy", new String[] {"remove", "Alice", "40"}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList(60), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 60"), sender.getMessages());
    }

    @Test
    void setUsesAbsoluteValueClampsToMaxAndPreservesMinValueQuirk() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer alice = new FakePlayer("Alice");
        this.targets.put("Alice", alice.asPlayer());

        this.runSet(sender, alice, "1500");
        assertEquals(Collections.singletonList(1000), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 1000"), sender.getMessages());

        sender.clearMessages();
        this.economy.setAmounts().clear();
        this.runSet(sender, alice, "-20");
        assertEquals(Collections.singletonList(20), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 20"), sender.getMessages());

        sender.clearMessages();
        this.economy.setAmounts().clear();
        this.runSet(sender, alice, "0");
        assertEquals(Collections.singletonList(0), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console 0"), sender.getMessages());

        sender.clearMessages();
        this.economy.setAmounts().clear();
        String minValue = String.valueOf(Integer.MIN_VALUE);
        this.runSet(sender, alice, minValue);
        assertEquals(Collections.singletonList(Integer.MIN_VALUE), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console " + minValue), sender.getMessages());
    }

    @Test
    void addPreservesIntOverflowAndMinValueQuirk() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer alice = new FakePlayer("Alice").online(false);
        this.targets.put("Alice", alice.asPlayer());
        this.economy.putBalance(alice.asPlayer(), Integer.MAX_VALUE);

        assertTrue(this.command.execute(sender, "economy", new String[] {"add", "Alice", "1"}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList(Integer.MIN_VALUE), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console " + Integer.MIN_VALUE), sender.getMessages());
        assertTrue(alice.messages().isEmpty());

        sender.clearMessages();
        this.economy.setAmounts().clear();
        this.economy.putBalance(alice.asPlayer(), 0);
        String minValue = String.valueOf(Integer.MIN_VALUE);

        assertTrue(this.command.execute(sender, "economy", new String[] {"add", "Alice", minValue}));
        this.async.remove(0).run();
        assertEquals(Collections.singletonList(Integer.MIN_VALUE), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Pstaff Alice Console " + minValue), sender.getMessages());
    }

    @Test
    void unknownActionShowsAdminUsageAfterValidationWithoutMutation() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer alice = new FakePlayer("Alice");
        this.targets.put("Alice", alice.asPlayer());
        this.economy.putBalance(alice.asPlayer(), 100);

        assertTrue(this.command.execute(sender, "economy", new String[] {"bogus", "Alice", "10"}));
        this.async.remove(0).run();

        assertEquals(Arrays.asList("usage1", "usage2"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());
        assertTrue(this.economy.setAmounts().isEmpty());
        assertEquals(100, this.economy.balanceOf(alice.asPlayer()));
    }

    @Test
    void readsLiveSettingsAndMessagesWhenAsyncTaskRuns() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer alice = new FakePlayer("Alice").online(false);
        this.targets.put("Alice", alice.asPlayer());
        this.economy.putBalance(alice.asPlayer(), 950);

        this.messages.prefix("Old");
        this.messages.put(EconomyMessage.BALANCE_CHANGED_STAFF, "old-staff <player> <sender> <amount>");
        assertTrue(this.command.execute(sender, "economy", new String[] {"give", "Alice", "100"}));

        this.settings.maxBalance(1200);
        this.messages.prefix("New");
        this.messages.put(EconomyMessage.BALANCE_CHANGED_STAFF, "new-staff <player> <sender> <amount>");
        this.async.remove(0).run();

        assertEquals(Collections.singletonList(1050), this.economy.setAmounts());
        assertEquals(Collections.singletonList("Newnew-staff Alice Console 1050"), sender.getMessages());
    }

    @Test
    void unknownActionWithInvalidTargetStillReportsMissingPlayer() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.economy");
        FakePlayer missing = new FakePlayer("Missing").online(false).playedBefore(false);
        this.targets.put("Missing", missing.asPlayer());

        assertTrue(this.command.execute(sender, "economy", new String[] {"bogus", "Missing", "10"}));
        this.async.remove(0).run();

        assertEquals(Collections.singletonList("Pmissing Missing"), sender.getMessages());
        assertTrue(this.economy.calls().isEmpty());
    }

    private void runSet(TestConsoleSender sender, FakePlayer target, String amount) {
        assertTrue(this.command.execute(sender, "economy", new String[] {"set", target.getName(), amount}));
        this.async.remove(0).run();
    }
}
