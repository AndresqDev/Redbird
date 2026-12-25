package me.qiooip.lazarus.modules.disenchant.bukkit;

import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessage;
import me.qiooip.lazarus.modules.disenchant.support.FakeDisenchantItems;
import me.qiooip.lazarus.modules.disenchant.support.FakeDisenchantMessages;
import me.qiooip.lazarus.modules.disenchant.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.disenchant.support.TestDisenchantPlayer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DisenchantServiceTest {

    private FakeDisenchantItems items;
    private FakeDisenchantMessages messages;
    private FakeListenerRegistrar listeners;
    private DisenchantService service;
    private TestDisenchantPlayer player;
    private ItemStack enchantedBook;
    private ItemStack replacement;
    private Block table;

    @BeforeEach
    void setUp() {
        this.items = new FakeDisenchantItems();
        this.messages = new FakeDisenchantMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new DisenchantService(this.items, this.messages, this.listeners);
        this.player = new TestDisenchantPlayer("Player");
        this.enchantedBook = mock(ItemStack.class);
        this.replacement = mock(ItemStack.class);
        this.items.book = this.replacement;
        this.table = mock(Block.class);
        when(this.enchantedBook.getType()).thenReturn(Material.ENCHANTED_BOOK);
        when(this.table.getType()).thenReturn(Material.ENCHANTMENT_TABLE);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private PlayerInteractEvent interact(Action action, ItemStack item, Block clicked) {
        return new PlayerInteractEvent(this.player.asPlayer(), action, item, clicked, BlockFace.UP);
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
        DisenchantService failed = new DisenchantService(this.items, this.messages, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void enchantedBookOnEnchantmentTableIsCancelledReplacedAndMessaged() {
        this.player.itemInHand(this.enchantedBook);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.enchantedBook, this.table);

        this.service.onPlayerInteract(event);

        assertTrue(event.isCancelled());
        assertEquals(1, this.items.calls);
        assertSame(this.replacement, this.player.itemInHand());
        assertEquals(Collections.singletonList("P" + DisenchantMessage.BOOK_DISENCHANT),
            this.player.messages());
        InOrder order = inOrder(this.player.asPlayer());
        order.verify(this.player.asPlayer()).setItemInHand(this.replacement);
        order.verify(this.player.asPlayer()).sendMessage("P" + DisenchantMessage.BOOK_DISENCHANT);
    }

    @Test
    void creativePlayersAreIgnored() {
        this.player.gameMode(GameMode.CREATIVE).itemInHand(this.enchantedBook);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.enchantedBook, this.table);

        this.service.onPlayerInteract(event);

        assertFalse(event.isCancelled());
        assertEquals(0, this.items.calls);
        assertSame(this.enchantedBook, this.player.itemInHand());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void nonLeftClickOrAirActionsAreIgnored() {
        this.player.itemInHand(this.enchantedBook);
        PlayerInteractEvent rightClick = this.interact(Action.RIGHT_CLICK_BLOCK, this.enchantedBook, this.table);
        this.service.onPlayerInteract(rightClick);
        PlayerInteractEvent leftAir = this.interact(Action.LEFT_CLICK_AIR, this.enchantedBook, this.table);
        this.service.onPlayerInteract(leftAir);

        assertFalse(rightClick.isCancelled());
        assertFalse(leftAir.isCancelled());
        assertEquals(0, this.items.calls);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void missingOrNonEnchantedBookIsIgnored() {
        PlayerInteractEvent noItem = this.interact(Action.LEFT_CLICK_BLOCK, null, this.table);
        this.service.onPlayerInteract(noItem);
        ItemStack stone = mock(ItemStack.class);
        when(stone.getType()).thenReturn(Material.STONE);
        PlayerInteractEvent wrongItem = this.interact(Action.LEFT_CLICK_BLOCK, stone, this.table);
        this.service.onPlayerInteract(wrongItem);

        assertFalse(noItem.isCancelled());
        assertFalse(wrongItem.isCancelled());
        assertEquals(0, this.items.calls);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void nonEnchantmentTableBlockIsIgnored() {
        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        PlayerInteractEvent event = this.interact(Action.LEFT_CLICK_BLOCK, this.enchantedBook, stone);

        this.service.onPlayerInteract(event);

        assertFalse(event.isCancelled());
        assertEquals(0, this.items.calls);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void itemsAndMessagesAreReadLiveOnEachInteraction() {
        this.player.itemInHand(this.enchantedBook);
        this.service.onPlayerInteract(this.interact(Action.LEFT_CLICK_BLOCK, this.enchantedBook, this.table));
        ItemStack secondReplacement = mock(ItemStack.class);
        this.items.book = secondReplacement;
        this.messages.prefix = "L:";
        this.messages.put(DisenchantMessage.BOOK_DISENCHANT, "Removed");
        this.player.clearMessages();
        this.service.onPlayerInteract(this.interact(Action.LEFT_CLICK_BLOCK, this.enchantedBook, this.table));

        assertEquals(2, this.items.calls);
        assertSame(secondReplacement, this.player.itemInHand());
        assertEquals(Collections.singletonList("L:Removed"), this.player.messages());
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = DisenchantService.class.getMethod("onPlayerInteract", PlayerInteractEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(true, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
