package me.qiooip.lazarus.modules.inventory.bukkit;

import me.qiooip.lazarus.modules.inventory.support.FakeInventoryItems;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryMessages;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryStatistics;
import me.qiooip.lazarus.modules.inventory.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.inventory.support.TestBukkitServer;
import me.qiooip.lazarus.modules.inventory.support.TestInventoryPlayer;
import me.qiooip.lazarus.modules.inventory.support.TestInventoryProfile;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InventoryServiceTest {

    private ProfilesApi profiles;
    private FakeInventoryMessages messages;
    private FakeInventoryItems items;
    private FakeInventoryStatistics statistics;
    private FakeListenerRegistrar listeners;
    private InventoryService service;
    private Map<UUID, Userdata> userdata;
    private TestInventoryPlayer viewer;
    private TestInventoryPlayer target;
    private TestInventoryProfile viewerProfile;
    private TestInventoryProfile targetProfile;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = new HashMap<>();
        when(this.profiles.getUserdata(any(Player.class))).thenAnswer(invocation ->
            this.userdata.get(((Player) invocation.getArgument(0)).getUniqueId()));
        this.messages = new FakeInventoryMessages();
        this.items = new FakeInventoryItems();
        this.statistics = new FakeInventoryStatistics();
        this.listeners = new FakeListenerRegistrar();
        this.service = new InventoryService(this.profiles, this.messages, this.items, this.statistics,
            this.listeners);
        this.viewer = new TestInventoryPlayer("Viewer");
        this.viewerProfile = this.register(this.viewer);
        this.target = new TestInventoryPlayer("Target");
        this.targetProfile = this.register(this.target);
    }

    private TestInventoryProfile register(TestInventoryPlayer player) {
        TestInventoryProfile profile = new TestInventoryProfile();
        this.userdata.put(player.getUniqueId(), profile.asUserdata());
        return profile;
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private InventoryClickEvent clickEvent(HumanEntity who) {
        InventoryView view = mock(InventoryView.class);
        Inventory inventory = mock(Inventory.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(mock(Inventory.class));
        when(view.getPlayer()).thenReturn(who);
        when(view.getItem(anyInt())).thenReturn(null);
        return new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER, 0, false, false);
    }

    private PlayerPickupItemEvent pickupItem(TestInventoryPlayer player, Material material) {
        Item item = mock(Item.class);
        ItemStack stack = mock(ItemStack.class);
        when(stack.getType()).thenReturn(material);
        when(item.getItemStack()).thenReturn(stack);
        return new PlayerPickupItemEvent(player.asPlayer(), item, 0);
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
        InventoryService failed = new InventoryService(this.profiles, this.messages, this.items,
            this.statistics, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void openInvseeInventoryAddsViewerAndClickHonorsEditPermissionUntilClose() {
        Inventory targetInventory = this.target.getPlayerInventory();
        this.service.openInvseeInventory(this.viewer.asPlayer(), this.target.asPlayer());

        assertEquals(Collections.singletonList(targetInventory), this.viewer.opened());
        InventoryClickEvent deniedClick = this.clickEvent(this.viewer.asPlayer());
        this.service.onInventoryClick(deniedClick);
        assertTrue(deniedClick.isCancelled());

        this.viewer.permission("lazarus.invsee.edit");
        InventoryClickEvent allowedClick = this.clickEvent(this.viewer.asPlayer());
        this.service.onInventoryClick(allowedClick);
        assertFalse(allowedClick.isCancelled());

        InventoryClickEvent otherClick = this.clickEvent(this.target.asPlayer());
        this.service.onInventoryClick(otherClick);
        assertFalse(otherClick.isCancelled());

        this.service.onInventoryClose(new InventoryCloseEvent(this.clickEvent(this.viewer.asPlayer()).getView()));
        InventoryClickEvent afterClose = this.clickEvent(this.viewer.asPlayer());
        this.service.onInventoryClick(afterClose);
        assertFalse(afterClose.isCancelled());

        this.service.openInvseeInventory(this.viewer.asPlayer(), this.target.asPlayer());
        this.service.onPlayerQuit(new PlayerQuitEvent(this.viewer.asPlayer(), "quit"));
        InventoryClickEvent afterQuit = this.clickEvent(this.viewer.asPlayer());
        this.service.onInventoryClick(afterQuit);
        assertFalse(afterQuit.isCancelled());
    }

    @Test
    void blockBreakCobbleSettingCreativeAndStatistics() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Block stone = mock(Block.class);
            when(stone.getType()).thenReturn(Material.STONE);
            Block cobble = mock(Block.class);
            when(cobble.getType()).thenReturn(Material.COBBLESTONE);
            Block dirt = mock(Block.class);
            when(dirt.getType()).thenReturn(Material.DIRT);

            this.viewerProfile.settings.setCobble(true);
            this.service.onBlockBreak(new BlockBreakEvent(stone, this.viewer.asPlayer()));
            assertTrue(this.statistics.calls.isEmpty());
            verify(stone, never()).setType(Material.AIR);

            this.viewerProfile.settings.setCobble(false);
            this.viewer.gameMode(GameMode.CREATIVE);
            this.service.onBlockBreak(new BlockBreakEvent(stone, this.viewer.asPlayer()));
            assertTrue(this.statistics.calls.isEmpty());

            this.viewer.gameMode(GameMode.SURVIVAL);
            this.service.onBlockBreak(new BlockBreakEvent(dirt, this.viewer.asPlayer()));
            assertTrue(this.statistics.calls.isEmpty());

            BlockBreakEvent stoneEvent = new BlockBreakEvent(stone, this.viewer.asPlayer());
            this.service.onBlockBreak(stoneEvent);
            assertTrue(stoneEvent.isCancelled());
            verify(stone).setType(Material.AIR);
            assertEquals(1, this.statistics.calls.size());
            assertSame(this.viewer.asPlayer(), this.statistics.calls.get(0).player);
            assertEquals(Material.STONE, this.statistics.calls.get(0).material);

            BlockBreakEvent cobbleEvent = new BlockBreakEvent(cobble, this.viewer.asPlayer());
            this.service.onBlockBreak(cobbleEvent);
            assertTrue(cobbleEvent.isCancelled());
            verify(cobble).setType(Material.AIR);
            assertEquals(2, this.statistics.calls.size());
            assertEquals(Material.COBBLESTONE, this.statistics.calls.get(1).material);
        }
    }

    @Test
    void pickupCancelsCobblestoneOnlyWhenCobbleSettingDisabled() {
        this.viewerProfile.settings.setCobble(false);
        PlayerPickupItemEvent cobble = this.pickupItem(this.viewer, Material.COBBLESTONE);
        this.service.onPlayerPickupItem(cobble);
        assertTrue(cobble.isCancelled());

        PlayerPickupItemEvent stone = this.pickupItem(this.viewer, Material.STONE);
        this.service.onPlayerPickupItem(stone);
        assertFalse(stone.isCancelled());

        this.viewerProfile.settings.setCobble(true);
        PlayerPickupItemEvent enabled = this.pickupItem(this.viewer, Material.COBBLESTONE);
        this.service.onPlayerPickupItem(enabled);
        assertFalse(enabled.isCancelled());
    }

    @Test
    void fillWaterBottlesValidatesHandTargetAndFullChest() {
        this.service.fillWaterBottles(this.viewer.asPlayer());
        assertEquals(Collections.singletonList("PFILL_BOTTLE_NO_GLASS_BOTTLE"), this.viewer.messages());
        this.viewer.clearMessages();

        ItemStack stone = mock(ItemStack.class);
        when(stone.getType()).thenReturn(Material.STONE);
        this.viewer.itemInHand(stone);
        this.service.fillWaterBottles(this.viewer.asPlayer());
        assertEquals(Collections.singletonList("PFILL_BOTTLE_NO_GLASS_BOTTLE"), this.viewer.messages());
        this.viewer.clearMessages();

        ItemStack glass = mock(ItemStack.class);
        when(glass.getType()).thenReturn(Material.GLASS_BOTTLE);
        when(glass.getAmount()).thenReturn(2);
        this.viewer.itemInHand(glass);
        this.service.fillWaterBottles(this.viewer.asPlayer());
        assertEquals(Collections.singletonList("PFILL_BOTTLE_CHEST_NOT_FOUND"), this.viewer.messages());
        this.viewer.clearMessages();

        Block notChest = mock(Block.class);
        when(notChest.getType()).thenReturn(Material.STONE);
        this.viewer.targetBlock(notChest);
        this.service.fillWaterBottles(this.viewer.asPlayer());
        assertEquals(Collections.singletonList("PFILL_BOTTLE_CHEST_NOT_FOUND"), this.viewer.messages());
        this.viewer.clearMessages();

        Block chestBlock = mock(Block.class);
        when(chestBlock.getType()).thenReturn(Material.CHEST);
        Chest chest = mock(Chest.class);
        Inventory chestInventory = mock(Inventory.class);
        when(chestBlock.getState()).thenReturn(chest);
        when(chest.getInventory()).thenReturn(chestInventory);
        when(chestInventory.firstEmpty()).thenReturn(-1);
        this.viewer.targetBlock(chestBlock);
        this.service.fillWaterBottles(this.viewer.asPlayer());
        assertEquals(Collections.singletonList("PFILL_BOTTLE_ALREADY_FULL"), this.viewer.messages());
        assertTrue(this.items.bottles.isEmpty());
    }

    @Test
    void fillWaterBottlesFillsAndClearsHandWhenAllConsumed() {
        ItemStack glass = mock(ItemStack.class);
        when(glass.getType()).thenReturn(Material.GLASS_BOTTLE);
        when(glass.getAmount()).thenReturn(2);
        this.viewer.itemInHand(glass);
        Block chestBlock = mock(Block.class);
        when(chestBlock.getType()).thenReturn(Material.TRAPPED_CHEST);
        Chest chest = mock(Chest.class);
        Inventory chestInventory = mock(Inventory.class);
        when(chestBlock.getState()).thenReturn(chest);
        when(chest.getInventory()).thenReturn(chestInventory);
        when(chestInventory.firstEmpty()).thenReturn(0, 1);
        this.viewer.targetBlock(chestBlock);

        this.service.fillWaterBottles(this.viewer.asPlayer());

        assertEquals(Collections.singletonList("PFILLED 2"), this.viewer.messages());
        assertEquals(2, this.items.bottles.size());
        verify(chestInventory).addItem(this.items.bottles.get(0));
        verify(chestInventory).addItem(this.items.bottles.get(1));
        assertEquals(Material.AIR, this.viewer.itemInHand().getType());
        verify(glass, never()).setAmount(anyInt());
    }

    @Test
    void fillWaterBottlesStopsWhenChestFillsAndKeepsRemainingAmount() {
        ItemStack glass = mock(ItemStack.class);
        when(glass.getType()).thenReturn(Material.GLASS_BOTTLE);
        when(glass.getAmount()).thenReturn(5);
        this.viewer.itemInHand(glass);
        Block chestBlock = mock(Block.class);
        when(chestBlock.getType()).thenReturn(Material.CHEST);
        Chest chest = mock(Chest.class);
        Inventory chestInventory = mock(Inventory.class);
        when(chestBlock.getState()).thenReturn(chest);
        when(chest.getInventory()).thenReturn(chestInventory);
        when(chestInventory.firstEmpty()).thenReturn(0, 0, -1);
        this.viewer.targetBlock(chestBlock);

        this.service.fillWaterBottles(this.viewer.asPlayer());

        assertEquals(Collections.singletonList("PFILLED 1"), this.viewer.messages());
        assertEquals(1, this.items.bottles.size());
        verify(glass).setAmount(4);
        assertSame(glass, this.viewer.itemInHand());
    }
}
