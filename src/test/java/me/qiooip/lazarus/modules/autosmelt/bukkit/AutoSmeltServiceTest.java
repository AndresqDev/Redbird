package me.qiooip.lazarus.modules.autosmelt.bukkit;

import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltDrops;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltExperience;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltItems;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltRandom;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltSotw;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltStatistics;
import me.qiooip.lazarus.modules.autosmelt.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.autosmelt.support.TestAutoSmeltPlayer;
import me.qiooip.lazarus.modules.autosmelt.support.TestBukkitServer;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AutoSmeltServiceTest {

    private FakeAutoSmeltRandom random;
    private FakeAutoSmeltItems items;
    private FakeAutoSmeltDrops drops;
    private FakeAutoSmeltStatistics statistics;
    private FakeAutoSmeltExperience experience;
    private FakeAutoSmeltSotw sotw;
    private FakeListenerRegistrar listeners;
    private AutoSmeltService service;
    private TestAutoSmeltPlayer player;
    private ItemStack normalTool;
    private ItemStack ironItem;
    private ItemStack goldItem;
    private TestBukkitServer bukkit;

    @BeforeEach
    void setUp() {
        this.random = new FakeAutoSmeltRandom();
        this.items = new FakeAutoSmeltItems();
        this.drops = new FakeAutoSmeltDrops();
        this.statistics = new FakeAutoSmeltStatistics();
        this.experience = new FakeAutoSmeltExperience();
        this.sotw = new FakeAutoSmeltSotw();
        this.listeners = new FakeListenerRegistrar();
        this.service = new AutoSmeltService(this.random, this.items, this.drops,
            this.statistics, this.experience, this.sotw, this.listeners);
        this.player = new TestAutoSmeltPlayer("Player").permission("lazarus.autosmelt");
        this.normalTool = mock(ItemStack.class);
        this.ironItem = mock(ItemStack.class);
        this.goldItem = mock(ItemStack.class);
        this.items.items.put(Material.IRON_INGOT, this.ironItem);
        this.items.items.put(Material.GOLD_INGOT, this.goldItem);
        this.bukkit = TestBukkitServer.install();
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
        this.bukkit.close();
    }

    private Block block(Material material) {
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(material);
        return block;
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
        AutoSmeltService failed = new AutoSmeltService(this.random, this.items, this.drops,
            this.statistics, this.experience, this.sotw, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void creativePlayersBypassAllBehavior() {
        this.player.gameMode(GameMode.CREATIVE).itemInHand(this.normalTool);
        Block block = this.block(Material.IRON_ORE);
        BlockBreakEvent event = new BlockBreakEvent(block, this.player.asPlayer());

        this.service.onBlockBreak(event);

        assertFalse(event.isCancelled());
        verify(block, never()).setType(Material.AIR);
        assertEquals(0, this.random.calls);
        assertTrue(this.items.requested.isEmpty());
        assertTrue(this.drops.naturalItems.isEmpty());
        assertTrue(this.experience.amounts.isEmpty());
    }

    @Test
    void missingPermissionReturnsFalseAndDoesNotCancel() {
        TestAutoSmeltPlayer denied = new TestAutoSmeltPlayer("Denied").itemInHand(this.normalTool);
        Block block = this.block(Material.IRON_ORE);
        BlockBreakEvent event = new BlockBreakEvent(block, denied.asPlayer());

        assertFalse(this.service.handleAutoSmelt(denied.asPlayer(), block, event));

        assertFalse(event.isCancelled());
        verify(block, never()).setType(Material.AIR);
        assertEquals(0, this.random.calls);
        assertTrue(this.items.requested.isEmpty());
    }

    @Test
    void nullToolOrSilkTouchReturnsFalse() {
        Block block = this.block(Material.IRON_ORE);
        BlockBreakEvent event = new BlockBreakEvent(block, this.player.asPlayer());
        this.player.itemInHand(null);

        assertFalse(this.service.handleAutoSmelt(this.player.asPlayer(), block, event));

        ItemStack silk = mock(ItemStack.class);
        when(silk.containsEnchantment(Enchantment.SILK_TOUCH)).thenReturn(true);
        this.player.itemInHand(silk);
        assertFalse(this.service.handleAutoSmelt(this.player.asPlayer(), block, event));
        assertEquals(0, this.random.calls);
        assertFalse(event.isCancelled());
        verify(block, never()).setType(Material.AIR);
    }

    @Test
    void ironOreSmeltsDropsExperienceStatisticAndCancelsEvent() {
        this.player.itemInHand(this.normalTool);
        this.sotw.active = false;
        this.random.value = 5;
        Block block = this.block(Material.IRON_ORE);
        BlockBreakEvent event = new BlockBreakEvent(block, this.player.asPlayer());

        this.service.onBlockBreak(event);

        assertTrue(event.isCancelled());
        verify(block).setType(Material.AIR);
        assertEquals(Collections.singletonList(Material.IRON_INGOT), this.items.requested);
        assertEquals(Collections.singletonList(block), this.drops.naturalBlocks);
        assertEquals(Collections.singletonList(this.ironItem), this.drops.naturalItems);
        assertTrue(this.drops.inventoryItems.isEmpty());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.experience.players);
        assertEquals(Collections.singletonList(5), this.experience.amounts);
        assertEquals(Collections.singletonList(Material.IRON_ORE), this.statistics.materials);
        assertEquals(1, this.random.calls);
        assertEquals(3, this.random.least);
        assertEquals(6, this.random.bound);
        assertEquals(1, this.sotw.calls);
    }

    @Test
    void goldOreDuringSotwAddsToInventoryDropsAndCancels() {
        this.player.itemInHand(this.normalTool);
        this.sotw.active = true;
        this.random.value = 3;
        Block block = this.block(Material.GOLD_ORE);
        BlockBreakEvent event = new BlockBreakEvent(block, this.player.asPlayer());

        boolean handled = this.service.handleAutoSmelt(this.player.asPlayer(), block, event);

        assertTrue(handled);
        assertTrue(event.isCancelled());
        verify(block).setType(Material.AIR);
        assertEquals(Collections.singletonList(Material.GOLD_INGOT), this.items.requested);
        assertTrue(this.drops.naturalItems.isEmpty());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.drops.inventoryPlayers);
        assertEquals(Collections.singletonList(this.goldItem), this.drops.inventoryItems);
        assertEquals(Collections.singletonList(3), this.experience.amounts);
        assertEquals(Collections.singletonList(Material.GOLD_ORE), this.statistics.materials);
    }

    @Test
    void nonOreStillConsumesRandomAndReturnsFalse() {
        this.player.itemInHand(this.normalTool);
        Block block = this.block(Material.STONE);
        BlockBreakEvent event = new BlockBreakEvent(block, this.player.asPlayer());

        boolean handled = this.service.handleAutoSmelt(this.player.asPlayer(), block, event);

        assertFalse(handled);
        assertFalse(event.isCancelled());
        assertEquals(1, this.random.calls);
        verify(block, never()).setType(Material.AIR);
        assertTrue(this.items.requested.isEmpty());
        assertTrue(this.drops.naturalItems.isEmpty());
        assertTrue(this.experience.amounts.isEmpty());
        assertTrue(this.statistics.materials.isEmpty());
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = AutoSmeltService.class.getMethod("onBlockBreak", BlockBreakEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(true, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }
}
