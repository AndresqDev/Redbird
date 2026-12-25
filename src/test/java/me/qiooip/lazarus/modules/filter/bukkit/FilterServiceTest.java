package me.qiooip.lazarus.modules.filter.bukkit;

import me.qiooip.lazarus.modules.filter.support.FakeFilterFormatter;
import me.qiooip.lazarus.modules.filter.support.FakeFilterMessages;
import me.qiooip.lazarus.modules.filter.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.filter.support.TestFilterPlayer;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FilterServiceTest {

    private FakeFilterMessages messages;
    private FakeFilterFormatter formatter;
    private FakeListenerRegistrar listeners;
    private FilterService service;
    private TestFilterPlayer player;

    @BeforeEach
    void setUp() {
        this.messages = new FakeFilterMessages();
        this.formatter = new FakeFilterFormatter();
        this.listeners = new FakeListenerRegistrar();
        this.service = new FilterService(this.messages, this.formatter, this.listeners);
        this.player = new TestFilterPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private PlayerPickupItemEvent pickup(TestFilterPlayer target, Material material) {
        Item item = mock(Item.class);
        when(item.getItemStack()).thenReturn(new ItemStack(material));
        return new PlayerPickupItemEvent(target.asPlayer(), item, 0);
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnceAndClearsState() {
        this.service.start();
        this.formatter.parseResult = Material.IRON_ORE;
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");
        this.service.toggleFilter(this.player.asPlayer());
        this.player.clearMessages();

        this.service.stop();

        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        PlayerPickupItemEvent pickup = this.pickup(this.player, Material.IRON_ORE);
        this.service.onPlayerPickupItem(pickup);
        assertFalse(pickup.isCancelled());
        this.service.toggleFilter(this.player.asPlayer());
        assertEquals(Collections.singletonList("POFF"), this.player.messages());
        this.player.clearMessages();
        this.service.listFilter(this.player.asPlayer());
        assertEquals(Collections.singletonList("PEMPTY"), this.player.messages());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        FilterService failed = new FilterService(this.messages, this.formatter, this.listeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void addInvalidItemReportsInvalidName() {
        this.formatter.parseResult = null;

        this.service.addItem(this.player.asPlayer(), "bogus");

        assertEquals(Collections.singletonList("bogus"), this.formatter.parsed);
        assertEquals(Collections.singletonList("PINVALID"), this.player.messages());
        this.player.clearMessages();
        this.service.listFilter(this.player.asPlayer());
        assertEquals(Collections.singletonList("PEMPTY"), this.player.messages());
    }

    @Test
    void addDuplicateAndListPreserveInsertionOrderAndMessageQuirks() {
        this.formatter.parseResult = Material.IRON_ORE;
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");
        assertEquals("PADDED iron_ore", this.player.messages().get(0));

        this.player.clearMessages();
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");
        assertEquals(Collections.singletonList("PALREADY"), this.player.messages());

        this.formatter.parseResult = Material.DIAMOND_PICKAXE;
        this.player.clearMessages();
        this.service.addItem(this.player.asPlayer(), "DIAMOND_PICKAXE");
        assertEquals("PADDED diamond_pickaxe", this.player.messages().get(0));

        this.player.clearMessages();
        this.service.listFilter(this.player.asPlayer());
        assertEquals(Collections.singletonList("COUNT=2 ITEMS=Iron ore, Diamond pickaxe"),
            this.player.messages());
        assertEquals(Collections.singletonList("Iron ore, Diamond pickaxe"), this.formatter.joins);
    }

    @Test
    void removeValidatesInvalidAndNotFilteredAndRemovesEmptyMapEntry() {
        this.formatter.parseResult = null;
        this.service.removeItem(this.player.asPlayer(), "bogus");
        assertEquals(Collections.singletonList("PINVALID"), this.player.messages());

        this.player.clearMessages();
        this.formatter.parseResult = Material.IRON_ORE;
        this.service.removeItem(this.player.asPlayer(), "IRON_ORE");
        assertEquals(Collections.singletonList("PNOT_FILTERED"), this.player.messages());

        this.player.clearMessages();
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");
        this.player.clearMessages();
        this.service.removeItem(this.player.asPlayer(), "IRON_ORE");
        assertEquals("PREMOVED iron_ore", this.player.messages().get(0));
        this.player.clearMessages();
        this.service.listFilter(this.player.asPlayer());
        assertEquals(Collections.singletonList("PEMPTY"), this.player.messages());
    }

    @Test
    void toggleMessagesAreInvertedAndControlPickupCancellation() {
        this.formatter.parseResult = Material.IRON_ORE;
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");
        this.player.clearMessages();

        PlayerPickupItemEvent active = this.pickup(this.player, Material.IRON_ORE);
        this.service.onPlayerPickupItem(active);
        assertTrue(active.isCancelled());

        this.service.toggleFilter(this.player.asPlayer());
        assertEquals("POFF", this.player.messages().get(0));
        this.player.clearMessages();
        PlayerPickupItemEvent bypassed = this.pickup(this.player, Material.IRON_ORE);
        this.service.onPlayerPickupItem(bypassed);
        assertFalse(bypassed.isCancelled());

        this.service.toggleFilter(this.player.asPlayer());
        assertEquals("PON", this.player.messages().get(0));
        this.player.clearMessages();
        PlayerPickupItemEvent filteredAgain = this.pickup(this.player, Material.IRON_ORE);
        this.service.onPlayerPickupItem(filteredAgain);
        assertTrue(filteredAgain.isCancelled());

        TestFilterPlayer other = new TestFilterPlayer("Other");
        PlayerPickupItemEvent otherEvent = this.pickup(other, Material.IRON_ORE);
        this.service.onPlayerPickupItem(otherEvent);
        assertFalse(otherEvent.isCancelled());
    }

    @Test
    void pickupIgnoresOtherMaterialsAndPlayersWithoutFilters() {
        this.formatter.parseResult = Material.IRON_ORE;
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");

        PlayerPickupItemEvent otherMaterial = this.pickup(this.player, Material.DIAMOND);
        this.service.onPlayerPickupItem(otherMaterial);
        assertFalse(otherMaterial.isCancelled());

        TestFilterPlayer other = new TestFilterPlayer("Other");
        PlayerPickupItemEvent otherPlayer = this.pickup(other, Material.IRON_ORE);
        this.service.onPlayerPickupItem(otherPlayer);
        assertFalse(otherPlayer.isCancelled());
    }

    @Test
    void clearFilterRemovesAllItemsAndReadsLiveMessages() {
        this.formatter.parseResult = Material.IRON_ORE;
        this.service.addItem(this.player.asPlayer(), "IRON_ORE");
        this.player.clearMessages();
        this.messages.prefix = "LIVE";
        this.messages.put(me.qiooip.lazarus.modules.filter.api.FilterMessage.FILTER_CLEARED, "CLR");

        this.service.clearFilter(this.player.asPlayer());

        assertEquals(Collections.singletonList("LIVECLR"), this.player.messages());
        this.player.clearMessages();
        this.service.listFilter(this.player.asPlayer());
        assertEquals(Collections.singletonList("LIVEEMPTY"), this.player.messages());
    }
}
