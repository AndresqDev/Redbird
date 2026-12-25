package me.qiooip.lazarus.modules.bottle.bukkit;

import me.qiooip.lazarus.modules.bottle.support.FakeBottleItems;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleMessages;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleSettings;
import me.qiooip.lazarus.modules.bottle.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.bottle.support.TestBottlePlayer;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BottleServiceTest {

    private FakeBottleSettings settings;
    private FakeBottleMessages messages;
    private FakeBottleItems items;
    private FakeListenerRegistrar listeners;
    private BottleService service;
    private TestBottlePlayer player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeBottleSettings();
        this.messages = new FakeBottleMessages();
        this.items = new FakeBottleItems();
        this.listeners = new FakeListenerRegistrar();
        this.service = new BottleService(this.settings, this.messages, this.items, this.listeners);
        this.player = new TestBottlePlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private ItemStack bottleItem(String name, String... lore) {
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.getType()).thenReturn(Material.EXP_BOTTLE);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn(name);
        when(meta.getLore()).thenReturn(Arrays.asList(lore));
        return item;
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        BottleService failed = new BottleService(this.settings, this.messages, this.items, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void getBottleValidatesLevelAndReplacesLorePlaceholders() {
        assertNull(this.service.getBottle(this.player.asPlayer(), 1));
        assertTrue(this.items.created.isEmpty());

        this.player.level(5);
        assertNull(this.service.getBottle(this.player.asPlayer(), 6));
        assertTrue(this.items.created.isEmpty());

        ItemStack expected = mock(ItemStack.class);
        this.items.nextBottle = expected;
        this.settings.name = "Live Bottle";
        this.settings.lore = Arrays.asList("a <exp> b", "only <exp>");
        ItemStack bottle = this.service.getBottle(this.player.asPlayer(), 3);

        assertSame(expected, bottle);
        assertEquals(1, this.items.created.size());
        assertEquals("Live Bottle", this.items.created.get(0).name);
        assertEquals(Arrays.asList("a 3 b", "only 3"), this.items.created.get(0).lore);
        assertEquals(5, this.player.level());
    }

    @Test
    void deathDropsBottleAndResetsLevelHonoringSettings() {
        this.player.level(7);

        this.service.onPlayerDeath(new PlayerDeathEvent(this.player.asPlayer(), new ArrayList<ItemStack>(), 0,
            "death"));

        assertEquals(1, this.player.droppedItems().size());
        assertEquals(2, this.items.created.size());
        assertEquals(Collections.singletonList("Contains: 7 levels"), this.items.created.get(0).lore.subList(0, 1));
        assertEquals(0, this.player.level());

        this.settings.dropOnDeath = false;
        this.items.created.clear();
        TestBottlePlayer other = new TestBottlePlayer("Other").level(4);
        this.service.onPlayerDeath(new PlayerDeathEvent(other.asPlayer(), new ArrayList<ItemStack>(), 0, "death"));
        assertTrue(other.droppedItems().isEmpty());
        assertTrue(this.items.created.isEmpty());
        assertEquals(4, other.level());

        this.settings.dropOnDeath = true;
        TestBottlePlayer zero = new TestBottlePlayer("Zero");
        this.service.onPlayerDeath(new PlayerDeathEvent(zero.asPlayer(), new ArrayList<ItemStack>(), 0, "death"));
        assertTrue(zero.droppedItems().isEmpty());
        assertTrue(this.items.created.isEmpty());
    }

    @Test
    void interactConsumesBottleGivesLastLoreNumberAndCancels() {
        ItemStack bottle = this.bottleItem("Bottle", "Contains: 5 exp levels.", "extra 12");
        this.player.itemInHand(bottle);
        PlayerInteractEvent event = new PlayerInteractEvent(this.player.asPlayer(), Action.RIGHT_CLICK_AIR,
            bottle, null, BlockFace.SELF);

        this.service.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.items.removed);
        assertEquals(12, this.player.givenLevels());
    }

    @Test
    void interactIgnoresDeniedActionsWrongItemsAndWrongNames() {
        Block block = mock(Block.class);
        ItemStack bottle = this.bottleItem("Bottle", "Contains: 5");
        this.player.itemInHand(bottle);
        PlayerInteractEvent denied = new PlayerInteractEvent(this.player.asPlayer(), Action.RIGHT_CLICK_AIR,
            bottle, block, BlockFace.SELF);
        denied.setCancelled(true);
        this.service.onPlayerInteract(denied);
        assertTrue(this.items.removed.isEmpty());
        assertEquals(0, this.player.givenLevels());

        PlayerInteractEvent leftClick = new PlayerInteractEvent(this.player.asPlayer(), Action.LEFT_CLICK_AIR,
            bottle, block, BlockFace.SELF);
        this.service.onPlayerInteract(leftClick);
        assertFalse(leftClick.isCancelled());
        assertTrue(this.items.removed.isEmpty());

        ItemStack wrongName = this.bottleItem("Other", "Contains: 5");
        this.player.itemInHand(wrongName);
        PlayerInteractEvent wrongNameEvent = new PlayerInteractEvent(this.player.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, wrongName, block, BlockFace.SELF);
        this.service.onPlayerInteract(wrongNameEvent);
        assertFalse(wrongNameEvent.isCancelled());
        assertTrue(this.items.removed.isEmpty());

        ItemStack wrongType = mock(ItemStack.class);
        when(wrongType.getType()).thenReturn(Material.STONE);
        this.player.itemInHand(wrongType);
        PlayerInteractEvent wrongTypeEvent = new PlayerInteractEvent(this.player.asPlayer(),
            Action.RIGHT_CLICK_AIR, wrongType, block, BlockFace.SELF);
        this.service.onPlayerInteract(wrongTypeEvent);
        assertFalse(wrongTypeEvent.isCancelled());

        this.player.itemInHand(null);
        PlayerInteractEvent nullItem = new PlayerInteractEvent(this.player.asPlayer(), Action.RIGHT_CLICK_AIR,
            null, block, BlockFace.SELF);
        this.service.onPlayerInteract(nullItem);
        assertFalse(nullItem.isCancelled());
        assertTrue(this.items.removed.isEmpty());
    }

    @Test
    void interactRequiresDisplayNameAndHandlesNullLoreAsLegacyNpe() {
        Block block = mock(Block.class);
        ItemStack noName = this.bottleItem("Bottle", "Contains: 5");
        ItemMeta noNameMeta = noName.getItemMeta();
        when(noNameMeta.hasDisplayName()).thenReturn(false);
        PlayerInteractEvent noNameEvent = new PlayerInteractEvent(this.player.asPlayer(), Action.RIGHT_CLICK_AIR,
            noName, block, BlockFace.SELF);
        this.service.onPlayerInteract(noNameEvent);
        assertFalse(noNameEvent.isCancelled());
        assertTrue(this.items.removed.isEmpty());

        ItemStack nullLore = this.bottleItem("Bottle");
        ItemMeta nullLoreMeta = nullLore.getItemMeta();
        when(nullLoreMeta.getLore()).thenReturn(null);
        this.player.itemInHand(nullLore);
        PlayerInteractEvent nullLoreEvent = new PlayerInteractEvent(this.player.asPlayer(), Action.RIGHT_CLICK_AIR,
            nullLore, block, BlockFace.SELF);
        assertThrows(NullPointerException.class, () -> this.service.onPlayerInteract(nullLoreEvent));
        assertTrue(this.items.removed.isEmpty());
        assertEquals(0, this.player.givenLevels());
    }
}
