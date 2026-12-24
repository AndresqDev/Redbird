package me.qiooip.lazarus.modules.economy;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import me.qiooip.lazarus.modules.economy.bukkit.command.BalanceCommand;
import me.qiooip.lazarus.modules.economy.bukkit.command.EconomyCommand;
import me.qiooip.lazarus.modules.economy.bukkit.command.PayCommand;
import me.qiooip.lazarus.modules.economy.support.EconomyTestSupport;
import me.qiooip.lazarus.modules.economy.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.economy.support.FakeEconomyMessages;
import me.qiooip.lazarus.modules.economy.support.FakeEconomySettings;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.FakeProfilesApi;
import me.qiooip.lazarus.modules.economy.support.TestBukkitServer;
import me.qiooip.lazarus.modules.economy.support.TestConsoleSender;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import me.qiooip.lazarus.userdata.Userdata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EconomyModuleTest {

    private FakeProfilesApi profiles;
    private FakeEconomyMessages messages;
    private FakeEconomySettings settings;
    private FakeCommandRegistrar registrar;
    private List<Runnable> async;

    @BeforeEach
    void setUp() {
        this.profiles = new FakeProfilesApi();
        this.messages = new FakeEconomyMessages();
        this.messages.prefix("P");
        this.messages.put(EconomyMessage.COMMANDS_FOR_PLAYERS_ONLY, "players-only");
        this.messages.put(EconomyMessage.COMMANDS_NO_PERMISSION, "no-permission");
        this.messages.put(EconomyMessage.BALANCE_SELF, "self <amount>");
        this.settings = new FakeEconomySettings(1000);
        this.registrar = new FakeCommandRegistrar();
        this.async = new ArrayList<>();
    }

    @Test
    void startRegistersBalancePayAndEconomyCommandsWithExactNamesAliasesAndHandlers() {
        EconomyModule module = this.newModule();
        assertEquals("economy", module.name());
        assertTrue(this.registrar.registrations().isEmpty());

        module.start();

        assertEquals(3, this.registrar.registrations().size());

        FakeCommandRegistrar.Registration balance = this.registrar.registrations().get(0);
        assertEquals("balance", balance.name());
        assertEquals(Arrays.asList("bal", "money"), balance.aliases());
        assertTrue(balance.handler() instanceof BalanceCommand);

        FakeCommandRegistrar.Registration pay = this.registrar.registrations().get(1);
        assertEquals("pay", pay.name());
        assertEquals(Collections.emptyList(), pay.aliases());
        assertTrue(pay.handler() instanceof PayCommand);

        FakeCommandRegistrar.Registration economy = this.registrar.registrations().get(2);
        assertEquals("economy", economy.name());
        assertEquals(Arrays.asList("eco", "econ"), economy.aliases());
        assertTrue(economy.handler() instanceof EconomyCommand);
    }

    @Test
    void stopIsNoOpBeforeAndAfterStart() {
        EconomyModule module = this.newModule();
        module.stop();

        module.start();
        module.stop();
        module.stop();

        assertEquals(3, this.registrar.registrations().size());
    }

    @Test
    void registeredHandlersUseModuleServiceMessagesAndAsyncRunner() {
        FakePlayer bob = new FakePlayer("Bob");
        this.profiles.put(bob.getUniqueId(), EconomyTestSupport.userdata(bob, 321));
        EconomyModule module = this.newModule();
        module.start();

        CommandHandler balance = this.registrar.registrations().get(0).handler();
        assertTrue(balance.execute(bob.asPlayer(), "balance", new String[0]));
        assertEquals(1, this.async.size());
        assertTrue(bob.messages().isEmpty());
        this.async.remove(0).run();
        assertEquals(Collections.singletonList("Pself 321"), bob.messages());

        CommandHandler pay = this.registrar.registrations().get(1).handler();
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(pay.execute(console, "pay", new String[] {"Alice", "10"}));
        assertEquals(Collections.singletonList("Pplayers-only"), console.getMessages());
        assertTrue(this.async.isEmpty());

        CommandHandler economy = this.registrar.registrations().get(2).handler();
        TestConsoleSender noPermission = new TestConsoleSender();
        assertTrue(economy.execute(noPermission, "economy", new String[] {"give", "Alice", "10"}));
        assertEquals(Collections.singletonList("Pno-permission"), noPermission.getMessages());
        assertTrue(this.async.isEmpty());
    }

    @Test
    void commandRegistrationFailurePropagatesThroughCore() {
        this.registrar.failOnName("economy");
        EconomyModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(3, this.registrar.registrations().size());
        assertEquals("balance", this.registrar.registrations().get(0).name());
        assertEquals("pay", this.registrar.registrations().get(1).name());
        assertEquals("economy", this.registrar.registrations().get(2).name());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void moduleDelegatesEconomyApiToProfilesAndSettings() {
        try (TestBukkitServer server = TestBukkitServer.install()) {
            FakePlayer alice = new FakePlayer("Alice");
            FakePlayer bob = new FakePlayer("Bob");
            Userdata aliceData = EconomyTestSupport.userdata(alice, 100);
            this.profiles.put(alice.getUniqueId(), aliceData);
            EconomyModule module = this.newModule();
            this.settings.maxBalance(200);

            module.setBalance(alice.asPlayer(), 150);
            assertEquals(150, module.getBalance(alice.asPlayer()));

            assertEquals(TransactionResult.SUCCESS, module.depositBalance(alice.asPlayer(), 50));
            assertEquals(200, aliceData.getBalance());
            assertEquals(TransactionResult.MAX_BALANCE, module.depositBalance(alice.asPlayer(), 1));

            module.addBalance(alice.asPlayer(), 10);
            assertEquals(210, aliceData.getBalance());
            module.removeBalance(alice.asPlayer(), 20);
            assertEquals(190, aliceData.getBalance());

            assertEquals(TransactionResult.MIN_BALANCE, module.withdrawBalance(alice.asPlayer(), 191));
            assertEquals(TransactionResult.SUCCESS, module.withdrawBalance(alice.asPlayer(), 190));
            assertEquals(0, aliceData.getBalance());

            module.setBalance(alice.asPlayer(), 100);
            Userdata bobData = EconomyTestSupport.userdata(bob, 50);
            this.profiles.put(bob.getUniqueId(), bobData);

            assertEquals(TransactionResult.SUCCESS,
                module.transferBalance(alice.asPlayer(), bob.asPlayer(), 25));
            assertEquals(75, aliceData.getBalance());
            assertEquals(75, bobData.getBalance());
            assertEquals(TransactionResult.INVALID_AMOUNT,
                module.transferBalance(alice.asPlayer(), bob.asPlayer(), 0));
            assertTrue(server.events().size() > 0);
        }
    }

    private EconomyModule newModule() {
        return new EconomyModule(this.profiles, this.messages, this.settings, this.registrar, this.async::add);
    }
}
