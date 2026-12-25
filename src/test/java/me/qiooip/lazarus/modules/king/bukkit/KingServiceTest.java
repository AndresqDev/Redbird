package me.qiooip.lazarus.modules.king.bukkit;

import me.qiooip.lazarus.modules.king.api.KingMessage;
import me.qiooip.lazarus.modules.king.support.FakeKingBroadcasts;
import me.qiooip.lazarus.modules.king.support.FakeKingEvents;
import me.qiooip.lazarus.modules.king.support.FakeKingFormatter;
import me.qiooip.lazarus.modules.king.support.FakeKingMessages;
import me.qiooip.lazarus.modules.king.support.FakeKingRewards;
import me.qiooip.lazarus.modules.king.support.FakeKingSettings;
import me.qiooip.lazarus.modules.king.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.king.support.MutableClock;
import me.qiooip.lazarus.modules.king.support.TestKingLocation;
import me.qiooip.lazarus.modules.king.support.TestKingPlayer;
import me.qiooip.lazarus.modules.kits.api.KitsApi;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KingServiceTest {

    private KitsApi kits;
    private FakeKingSettings settings;
    private FakeKingMessages messages;
    private FakeKingBroadcasts broadcasts;
    private FakeKingFormatter formatter;
    private FakeKingRewards rewards;
    private FakeKingEvents events;
    private FakeListenerRegistrar listeners;
    private MutableClock clock;
    private TestKingPlayer king;
    private TestKingPlayer killer;
    private TestKingPlayer other;
    private Location kingLocation;
    private KingService service;

    @BeforeEach
    void setUp() {
        this.kits = mock(KitsApi.class);
        this.settings = new FakeKingSettings();
        this.messages = new FakeKingMessages();
        this.broadcasts = new FakeKingBroadcasts();
        this.formatter = new FakeKingFormatter();
        this.rewards = new FakeKingRewards();
        this.events = new FakeKingEvents();
        this.listeners = new FakeListenerRegistrar();
        this.clock = MutableClock.fixed(5_000L);
        this.service = new KingService(this.kits, this.settings, this.messages, this.broadcasts,
            this.formatter, this.rewards, this.events, this.listeners, this.clock);
        this.king = new TestKingPlayer("King");
        this.killer = new TestKingPlayer("Killer");
        this.other = new TestKingPlayer("Other");
        this.kingLocation = TestKingLocation.create(10, 70, 20);
        this.king.setLocation(this.kingLocation);
        this.other.setLocation(TestKingLocation.create(1, 2, 3));
    }

    @Test
    void startRegistersListenerAndBindsDestroyedCallbackAndStopUnbinds() {
        this.service.start();

        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.killedListener != null);
        assertFalse(this.service.isActive());

        this.service.stop();

        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.events.killedListener);
        assertFalse(this.service.isActive());

        this.service.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void stopBeforeStartDoesNothing() {
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
    }

    @Test
    void startKillTheKingAppliesKitFixesTimeAndBroadcastsLocation() {
        this.service.start();
        this.clock.setMillis(6_500L);

        this.service.startKillTheKing(this.king.asPlayer());

        assertTrue(this.service.isActive());
        verify(this.kits).applyKit(this.king.asPlayer(), "King");
        assertEquals(Collections.singletonList("PSTARTED world:10,70,20"), this.broadcasts.messages);
        assertEquals("King", this.service.getKingName());
        assertEquals("world", this.service.getKingWorld());
        assertEquals("10,20", this.service.getKingLocation());
        assertEquals("PKING_LOCATION world:10,70,20", this.service.getKingLocationString());
        assertEquals("D0", this.service.getTimeLasted());

        this.clock.advance(1_234L);

        assertEquals("D1234", this.service.getTimeLasted());
    }

    @Test
    void inactiveKingLocationStringReturnsNotRunningAndFormattingIsLive() {
        this.messages.prefix = "X";
        this.messages.put(KingMessage.EXCEPTION_NOT_RUNNING, "NOT_RUNNING");

        assertEquals("XNOT_RUNNING", this.service.getKingLocationString());

        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());
        this.messages.prefix = "Y";

        assertEquals("YKING_LOCATION world:10,70,20", this.service.getKingLocationString());
    }

    @Test
    void stopKillTheKingWithoutDeathClearsInventoryAndArmor() {
        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());

        this.service.stopKillTheKing(false);

        assertFalse(this.service.isActive());
        assertEquals(Arrays.asList("clear", "armor:null"), this.king.inventoryEvents());
        assertThrows(NullPointerException.class, () -> this.service.getKingName());
        assertTrue(this.rewards.killers.isEmpty());
        assertTrue(this.events.killedEvents.isEmpty());
    }

    @Test
    void stopKillTheKingAfterDeathKeepsInventoryAndClearsState() {
        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());

        this.service.stopKillTheKing(true);

        assertFalse(this.service.isActive());
        assertTrue(this.king.inventoryEvents().isEmpty());
        assertThrows(NullPointerException.class, () -> this.service.getKingLocation());
    }

    @Test
    void dropHandlerOnlyCancelsActiveKingWhenConfigured() {
        Item item = mock(Item.class);
        PlayerDropItemEvent inactive = new PlayerDropItemEvent(this.king.asPlayer(), item);
        this.service.onPlayerDropItem(inactive);
        assertFalse(inactive.isCancelled());

        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());
        PlayerDropItemEvent otherDrop = new PlayerDropItemEvent(this.other.asPlayer(), item);
        this.service.onPlayerDropItem(otherDrop);
        assertFalse(otherDrop.isCancelled());

        this.settings.denyItemDrop = false;
        PlayerDropItemEvent allowed = new PlayerDropItemEvent(this.king.asPlayer(), item);
        this.service.onPlayerDropItem(allowed);
        assertFalse(allowed.isCancelled());
        assertTrue(this.king.messages().isEmpty());

        this.settings.denyItemDrop = true;
        PlayerDropItemEvent denied = new PlayerDropItemEvent(this.king.asPlayer(), item);
        this.service.onPlayerDropItem(denied);
        assertTrue(denied.isCancelled());
        verify(this.king.asPlayer()).updateInventory();
        assertEquals(Collections.singletonList("PEXCEPTION_ITEM_DROP_DENY"), this.king.messages());
    }

    @Test
    void foodHandlerCancelsOnlyActiveKingRegardlessOfDropSetting() {
        FoodLevelChangeEvent inactive = new FoodLevelChangeEvent(this.king.asPlayer(), 5);
        this.service.onFoodLevelChange(inactive);
        assertFalse(inactive.isCancelled());

        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());
        this.settings.denyItemDrop = false;
        FoodLevelChangeEvent otherFood = new FoodLevelChangeEvent(this.other.asPlayer(), 5);
        this.service.onFoodLevelChange(otherFood);
        assertFalse(otherFood.isCancelled());

        FoodLevelChangeEvent kingFood = new FoodLevelChangeEvent(this.king.asPlayer(), 5);
        this.service.onFoodLevelChange(kingFood);
        assertTrue(kingFood.isCancelled());
    }

    @Test
    void kingDeathWithKillerClearsDropsStopsRewardsAndBroadcastsSlain() {
        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());
        this.king.setKiller(this.killer.asPlayer());
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(org.bukkit.Material.DIAMOND));
        PlayerDeathEvent event = new PlayerDeathEvent(this.king.asPlayer(), drops, 0, "death");

        this.service.onPlayerDeath(event);

        assertTrue(event.getDrops().isEmpty());
        assertFalse(this.service.isActive());
        assertTrue(this.king.inventoryEvents().isEmpty());
        assertEquals(1, this.events.killedEvents.size());
        assertSame(this.king.asPlayer(), this.events.killedEvents.get(0).king);
        assertSame(this.killer.asPlayer(), this.events.killedEvents.get(0).killer);
        assertEquals(Collections.singletonList(this.killer.asPlayer()), this.rewards.killers);
        assertEquals(Arrays.asList("SLAIN King Killer", "SLAIN2"), this.broadcasts.messages.subList(1, 3));
        assertEquals("PEXCEPTION_NOT_RUNNING", this.service.getKingLocationString());
    }

    @Test
    void kingDeathWithoutKillerClearsDropsStopsWithoutEventRewardOrBroadcast() {
        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(org.bukkit.Material.DIAMOND));
        PlayerDeathEvent event = new PlayerDeathEvent(this.king.asPlayer(), drops, 0, "death");

        this.service.onPlayerDeath(event);

        assertTrue(event.getDrops().isEmpty());
        assertFalse(this.service.isActive());
        assertTrue(this.king.inventoryEvents().isEmpty());
        assertTrue(this.events.killedEvents.isEmpty());
        assertTrue(this.rewards.killers.isEmpty());
        assertEquals(1, this.broadcasts.messages.size());
    }

    @Test
    void playerDeathIgnoresInactiveStateAndOtherPlayers() {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(org.bukkit.Material.DIAMOND));
        PlayerDeathEvent inactive = new PlayerDeathEvent(this.king.asPlayer(), drops, 0, "death");
        this.service.onPlayerDeath(inactive);
        assertEquals(1, inactive.getDrops().size());
        assertFalse(this.service.isActive());

        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());
        PlayerDeathEvent otherDeath = new PlayerDeathEvent(this.other.asPlayer(), new ArrayList<>(), 0, "death");
        this.service.onPlayerDeath(otherDeath);
        assertTrue(this.service.isActive());
        assertTrue(this.events.killedEvents.isEmpty());
        assertTrue(this.rewards.killers.isEmpty());
        verify(this.kits, never()).applyKit(this.other.asPlayer(), "King");
    }

    @Test
    void stopActiveClearsStateAndListenersWithoutClearingInventory() {
        this.service.start();
        this.service.startKillTheKing(this.king.asPlayer());

        this.service.stop();

        assertFalse(this.service.isActive());
        assertTrue(this.king.inventoryEvents().isEmpty());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertTrue(this.service.getKingLocationString().startsWith("P"));
    }
}
