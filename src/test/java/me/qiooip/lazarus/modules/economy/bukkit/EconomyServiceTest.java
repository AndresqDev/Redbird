package me.qiooip.lazarus.modules.economy.bukkit;

import me.qiooip.lazarus.modules.economy.api.TransactionResult;
import me.qiooip.lazarus.modules.economy.support.EconomyTestSupport;
import me.qiooip.lazarus.modules.economy.support.FakeEconomySettings;
import me.qiooip.lazarus.modules.economy.support.FakePlayer;
import me.qiooip.lazarus.modules.economy.support.FakeProfilesApi;
import me.qiooip.lazarus.modules.economy.support.TestBukkitServer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.event.UserdataValueChangeEvent;
import me.qiooip.lazarus.userdata.event.UserdataValueType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EconomyServiceTest {

    private FakeProfilesApi profiles;
    private FakeEconomySettings settings;
    private EconomyService service;
    private TestBukkitServer server;
    private FakePlayer alice;
    private FakePlayer bob;

    @BeforeEach
    void setUp() {
        this.profiles = new FakeProfilesApi();
        this.settings = new FakeEconomySettings(1000);
        this.service = new EconomyService(this.profiles, this.settings);
        this.server = TestBukkitServer.install();
        this.alice = new FakePlayer("Alice");
        this.bob = new FakePlayer("Bob");
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    @Test
    void getBalanceReadsProfileAndThrowsWhenProfileAbsent() {
        Userdata data = this.put(this.alice, 150);

        assertEquals(150, this.service.getBalance(this.alice.asPlayer()));
        assertEquals(Collections.singletonList("Alice"), this.profiles.lookups());

        assertThrows(NullPointerException.class, () -> this.service.getBalance(this.bob.asPlayer()));
        assertEquals(Arrays.asList("Alice", "Bob"), this.profiles.lookups());
        assertEquals(150, data.getBalance());
    }

    @Test
    void addRemoveAndSetDoNotClampAndSetFiresBalanceEvents() {
        Userdata data = this.put(this.alice, 990);

        this.service.addBalance(this.alice.asPlayer(), 100);
        assertEquals(1090, data.getBalance());

        this.service.removeBalance(this.alice.asPlayer(), 2000);
        assertEquals(-910, data.getBalance());

        this.service.setBalance(this.alice.asPlayer(), 42);
        assertEquals(42, data.getBalance());

        this.service.addBalance(this.alice.asPlayer(), 0);
        assertEquals(42, data.getBalance());

        assertEquals(4, this.server.events().size());
        this.assertBalanceEvent(0, data, 1090);
        this.assertBalanceEvent(1, data, -910);
        this.assertBalanceEvent(2, data, 42);
        this.assertBalanceEvent(3, data, 42);
    }

    @Test
    void intOverflowIsPreservedForAddDepositAndTransferTargetCheck() {
        Userdata data = this.put(this.alice, Integer.MAX_VALUE);

        this.service.addBalance(this.alice.asPlayer(), 1);
        assertEquals(Integer.MIN_VALUE, data.getBalance());
        this.assertBalanceEvent(0, data, Integer.MIN_VALUE);

        this.service.setBalance(this.alice.asPlayer(), Integer.MAX_VALUE);
        this.settings.maxBalance(Integer.MAX_VALUE);

        assertEquals(TransactionResult.SUCCESS, this.service.depositBalance(this.alice.asPlayer(), 1));
        assertEquals(Integer.MIN_VALUE, data.getBalance());
        this.assertBalanceEvent(2, data, Integer.MIN_VALUE);

        Userdata source = this.put(this.alice, 100);
        Userdata target = this.put(this.bob, Integer.MAX_VALUE);
        this.server.events().clear();

        assertEquals(TransactionResult.SUCCESS,
            this.service.transferBalance(this.alice.asPlayer(), this.bob.asPlayer(), 1));
        assertEquals(99, source.getBalance());
        assertEquals(Integer.MIN_VALUE, target.getBalance());
        this.assertBalanceEvent(0, source, 99);
        this.assertBalanceEvent(1, target, Integer.MIN_VALUE);
    }

    @Test
    void depositRejectsNonPositiveWithoutLookupAndAppliesMaxBoundary() {
        Userdata data = this.put(this.alice, 900);

        assertEquals(TransactionResult.INVALID_AMOUNT, this.service.depositBalance(this.alice.asPlayer(), 0));
        assertEquals(TransactionResult.INVALID_AMOUNT, this.service.depositBalance(this.alice.asPlayer(), -5));
        assertTrue(this.profiles.lookups().isEmpty());
        assertEquals(0, this.settings.reads());
        assertEquals(900, data.getBalance());
        assertTrue(this.server.events().isEmpty());

        assertEquals(TransactionResult.MAX_BALANCE, this.service.depositBalance(this.alice.asPlayer(), 101));
        assertEquals(900, data.getBalance());
        assertTrue(this.server.events().isEmpty());

        assertEquals(TransactionResult.SUCCESS, this.service.depositBalance(this.alice.asPlayer(), 100));
        assertEquals(1000, data.getBalance());
        assertEquals(1, this.server.events().size());
        this.assertBalanceEvent(0, data, 1000);
    }

    @Test
    void depositReadsLiveMaxBalance() {
        Userdata data = this.put(this.alice, 100);

        this.settings.maxBalance(150);
        assertEquals(TransactionResult.SUCCESS, this.service.depositBalance(this.alice.asPlayer(), 50));
        assertEquals(150, data.getBalance());

        this.settings.maxBalance(200);
        assertEquals(TransactionResult.MAX_BALANCE, this.service.depositBalance(this.alice.asPlayer(), 51));
        assertEquals(150, data.getBalance());

        assertEquals(TransactionResult.SUCCESS, this.service.depositBalance(this.alice.asPlayer(), 50));
        assertEquals(200, data.getBalance());
    }

    @Test
    void withdrawRejectsNonPositiveWithoutLookupAndChecksInsufficientFunds() {
        Userdata data = this.put(this.alice, 100);

        assertEquals(TransactionResult.INVALID_AMOUNT, this.service.withdrawBalance(this.alice.asPlayer(), 0));
        assertEquals(TransactionResult.INVALID_AMOUNT, this.service.withdrawBalance(this.alice.asPlayer(), -1));
        assertTrue(this.profiles.lookups().isEmpty());
        assertTrue(this.server.events().isEmpty());

        assertEquals(TransactionResult.MIN_BALANCE, this.service.withdrawBalance(this.alice.asPlayer(), 101));
        assertEquals(100, data.getBalance());
        assertTrue(this.server.events().isEmpty());

        assertEquals(TransactionResult.SUCCESS, this.service.withdrawBalance(this.alice.asPlayer(), 100));
        assertEquals(0, data.getBalance());
        assertEquals(1, this.server.events().size());
        this.assertBalanceEvent(0, data, 0);

        assertEquals(TransactionResult.MIN_BALANCE, this.service.withdrawBalance(this.alice.asPlayer(), 1));
        assertEquals(0, data.getBalance());
        assertEquals(1, this.server.events().size());
    }

    @Test
    void transferChecksAmountThenSourceThenTargetAndDoesNotMutateOnFailure() {
        Userdata source = this.put(this.alice, 100);
        Userdata target = this.put(this.bob, 950);

        assertEquals(TransactionResult.INVALID_AMOUNT,
            this.service.transferBalance(this.alice.asPlayer(), this.bob.asPlayer(), 0));
        assertTrue(this.profiles.lookups().isEmpty());
        assertTrue(this.server.events().isEmpty());

        assertEquals(TransactionResult.MIN_BALANCE,
            this.service.transferBalance(this.alice.asPlayer(), this.bob.asPlayer(), 101));
        assertEquals(Collections.singletonList("Alice"), this.profiles.lookups());
        assertEquals(100, source.getBalance());
        assertEquals(950, target.getBalance());
        assertTrue(this.server.events().isEmpty());

        this.profiles.lookups().clear();

        assertEquals(TransactionResult.MAX_BALANCE,
            this.service.transferBalance(this.alice.asPlayer(), this.bob.asPlayer(), 60));
        assertEquals(Arrays.asList("Alice", "Bob"), this.profiles.lookups());
        assertEquals(100, source.getBalance());
        assertEquals(950, target.getBalance());
        assertTrue(this.server.events().isEmpty());

        this.profiles.lookups().clear();

        assertEquals(TransactionResult.SUCCESS,
            this.service.transferBalance(this.alice.asPlayer(), this.bob.asPlayer(), 50));
        assertEquals(50, source.getBalance());
        assertEquals(1000, target.getBalance());
        assertEquals(2, this.server.events().size());
        this.assertBalanceEvent(0, source, 50);
        this.assertBalanceEvent(1, target, 1000);
    }

    @Test
    void transferDoesNotRejectSamePlayerOrSameUuidDifferentInstance() {
        Userdata data = this.put(this.alice, 100);

        assertEquals(TransactionResult.SUCCESS,
            this.service.transferBalance(this.alice.asPlayer(), this.alice.asPlayer(), 30));
        assertEquals(100, data.getBalance());
        assertEquals(2, this.server.events().size());
        this.assertBalanceEvent(0, data, 70);
        this.assertBalanceEvent(1, data, 100);

        FakePlayer copy = new FakePlayer(this.alice.getUniqueId(), this.alice.getName());
        this.server.events().clear();

        assertEquals(TransactionResult.SUCCESS,
            this.service.transferBalance(this.alice.asPlayer(), copy.asPlayer(), 25));
        assertEquals(100, data.getBalance());
        assertEquals(2, this.server.events().size());
        this.assertBalanceEvent(0, data, 75);
        this.assertBalanceEvent(1, data, 100);
    }

    private Userdata put(FakePlayer player, int balance) {
        Userdata data = EconomyTestSupport.userdata(player, balance);
        this.profiles.put(player.getUniqueId(), data);
        return data;
    }

    private void assertBalanceEvent(int index, Userdata data, int expectedBalance) {
        UserdataValueChangeEvent event = (UserdataValueChangeEvent) this.server.events().get(index);
        assertSame(data, event.getUserdata());
        assertEquals(UserdataValueType.BALANCE, event.getType());
        assertEquals(expectedBalance, event.getNewValue().intValue());
    }
}
