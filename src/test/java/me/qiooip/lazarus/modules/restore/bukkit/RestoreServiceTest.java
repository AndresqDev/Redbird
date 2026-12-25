package me.qiooip.lazarus.modules.restore.bukkit;

import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreBroadcasts;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreMessages;
import me.qiooip.lazarus.modules.restore.support.FakeRestorePlayers;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreRepository;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreScheduler;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreSettings;
import me.qiooip.lazarus.modules.restore.support.TestBukkitServer;
import me.qiooip.lazarus.modules.restore.support.TestInventories;
import me.qiooip.lazarus.modules.restore.support.TestRestorePlayer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RestoreServiceTest {

    private FakeRestoreRepository repository;
    private FakeRestoreSettings settings;
    private FakeRestoreMessages messages;
    private FakeRestoreBroadcasts broadcasts;
    private FakeRestorePlayers players;
    private FakeRestoreScheduler scheduler;
    private FakeListenerRegistrar listeners;
    private RestoreService service;

    @BeforeEach
    void setUp() {
        this.repository = new FakeRestoreRepository();
        this.settings = new FakeRestoreSettings();
        this.messages = new FakeRestoreMessages();
        this.broadcasts = new FakeRestoreBroadcasts();
        this.players = new FakeRestorePlayers();
        this.scheduler = new FakeRestoreScheduler();
        this.listeners = new FakeListenerRegistrar();
        this.service = new RestoreService(this.repository, this.settings, this.messages, this.broadcasts,
            this.players, this.scheduler, this.listeners);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    @Test
    void startLoadsWithCacheHoursAndRegistersListener() {
        this.settings.fileCacheHours = 12;
        UUID id = uuid("Player");
        this.repository.loaded.put(id, new InventoryData(new ItemStack[0], new ItemStack[0]));

        this.service.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(12, this.repository.lastFileCacheHours);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
    }

    @Test
    void stopBeforeStartDoesNothingAndStopSavesClearsAndUnregistersOnce() {
        this.service.stop();

        assertEquals(0, this.repository.saved.size());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        InventoryData data = new InventoryData(new ItemStack[0], new ItemStack[0]);
        this.repository.loaded.put(uuid("Player"), data);
        this.service.start();
        this.service.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(Collections.singletonMap(uuid("Player"), data), this.repository.saved.get(0));
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        TestRestorePlayer admin = new TestRestorePlayer("Admin");
        TestRestorePlayer target = new TestRestorePlayer("Player");
        this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());
        assertEquals(Collections.singletonList("PNOTHING Player"), admin.messages());

        this.service.stop();
        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopPropagatesSaveFailureButStillClearsAndUnregisters() {
        this.repository.loaded.put(uuid("Player"), new InventoryData(new ItemStack[0], new ItemStack[0]));
        this.service.start();
        this.repository.saveFailure = new IllegalStateException("save failed");

        assertThrows(IllegalStateException.class, () -> this.service.stop());

        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        TestRestorePlayer admin = new TestRestorePlayer("Admin");
        TestRestorePlayer target = new TestRestorePlayer("Player");
        this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());
        assertEquals(Collections.singletonList("PNOTHING Player"), admin.messages());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailurePreventsListenerRegistrationAndSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void listenerFailureLeavesServiceStoppedWithoutSaveOrUnregister() {
        this.listeners.failOnRegister = true;

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void saveInventoryUponDeathRespectsSettingAndReplacesPreviousData() {
        TestRestorePlayer player = new TestRestorePlayer("Player");
        ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
        ItemStack boots = new ItemStack(Material.DIAMOND_BOOTS);
        player.contents(sword).armor(boots);
        this.service.start();

        this.settings.enabled = false;
        this.service.saveInventoryUponDeath(player.asPlayer());
        TestRestorePlayer admin = new TestRestorePlayer("Admin");
        this.service.openRestoreInventory(admin.asPlayer(), player.asPlayer());
        assertEquals(Collections.singletonList("PNOTHING Player"), admin.messages());

        this.settings.enabled = true;
        this.service.saveInventoryUponDeath(player.asPlayer());
        ItemStack replacement = new ItemStack(Material.IRON_SWORD);
        player.contents(replacement);
        this.service.saveInventoryUponDeath(player.asPlayer());
        this.service.stop();

        assertEquals(1, this.repository.saved.size());
        InventoryData saved = this.repository.saved.get(0).get(player.getUniqueId());
        assertNotNull(saved);
        assertEquals(replacement, saved.getContents()[0]);
        assertEquals(boots, saved.getArmor()[0]);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void openRestoreInventoryWithoutDataSendsMessageAndDoesNotOpen() {
        this.service.start();
        TestRestorePlayer admin = new TestRestorePlayer("Admin");
        TestRestorePlayer target = new TestRestorePlayer("Target");
        this.messages.prefix = "LIVE";

        this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());

        assertEquals(Collections.singletonList("LIVENOTHING Target"), admin.messages());
        assertTrue(admin.openedInventories().isEmpty());
    }

    @Test
    void openRestoreInventoryBuildsPreviewWithContentsArmorPlaceholdersAndButtons() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            TestRestorePlayer target = new TestRestorePlayer("Target");
            ItemStack contents = new ItemStack(Material.DIAMOND, 3);
            ItemStack armor = new ItemStack(Material.IRON_HELMET);
            ItemStack[] inventoryContents = new ItemStack[36];
            inventoryContents[0] = contents;
            inventoryContents[35] = new ItemStack(Material.GOLD_INGOT, 2);
            ItemStack[] armorContents = new ItemStack[4];
            armorContents[0] = armor;
            this.repository.loaded.put(target.getUniqueId(),
                new InventoryData(inventoryContents, armorContents));
            this.service.start();

            this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());

            assertEquals(1, admin.openedInventories().size());
            Inventory inventory = admin.openedInventories().get(0);
            assertEquals("Target's Inventory", inventory.getName());
            assertEquals(54, inventory.getSize());
            assertEquals(contents, inventory.getItem(0));
            assertEquals(2, inventory.getItem(35).getAmount());
            assertEquals(armor, inventory.getItem(45));

            for(int slot = 36; slot <= 44; slot++) {
                assertPreviewItem(inventory.getItem(slot), Material.STAINED_GLASS_PANE, 1, 7,
                    ChatColor.RED + "Inventory Preview");
            }
            for(int slot = 49; slot <= 51; slot++) {
                assertPreviewItem(inventory.getItem(slot), Material.STAINED_GLASS_PANE, 1, 7,
                    ChatColor.RED + "Inventory Preview");
            }
            assertPreviewItem(inventory.getItem(52), Material.STAINED_CLAY, 1, 14,
                ChatColor.RED + "Close Preview");
            assertPreviewItem(inventory.getItem(53), Material.STAINED_CLAY, 1, 5,
                ChatColor.GREEN + "Rollback Inventory (Target)");
        }
    }

    private static void assertPreviewItem(ItemStack item, Material material, int amount, int data, String name) {
        assertNotNull(item);
        assertEquals(material, item.getType());
        assertEquals(amount, item.getAmount());
        assertEquals((short) data, item.getDurability());
        assertNotNull(item.getItemMeta());
        assertEquals(name, item.getItemMeta().getDisplayName());
    }

    @Test
    void clickIgnoresOtherInventoriesOutsideSlotAndUnnamedItems() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.service.start();
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            Inventory other = TestInventories.create(9, "Other");
            InventoryClickEvent otherEvent = clickEvent(other, admin.asPlayer(), 0,
                InventoryType.SlotType.CONTAINER);
            this.service.onInventoryClick(otherEvent);
            assertFalse(otherEvent.isCancelled());
            assertTrue(this.scheduler.syncTasks.isEmpty());

            Inventory targetPreview = TestInventories.create(54, "Target's Inventory");
            targetPreview.setItem(0, new ItemStack(Material.DIAMOND));
            InventoryClickEvent outside = clickEvent(targetPreview, admin.asPlayer(), -999,
                InventoryType.SlotType.OUTSIDE);
            this.service.onInventoryClick(outside);
            assertFalse(outside.isCancelled());

            InventoryClickEvent empty = clickEvent(targetPreview, admin.asPlayer(), 5,
                InventoryType.SlotType.CONTAINER);
            this.service.onInventoryClick(empty);
            assertTrue(empty.isCancelled());
            assertTrue(this.scheduler.syncTasks.isEmpty());

            InventoryClickEvent unnamed = clickEvent(targetPreview, admin.asPlayer(), 0,
                InventoryType.SlotType.CONTAINER);
            this.service.onInventoryClick(unnamed);
            assertTrue(unnamed.isCancelled());
            assertTrue(this.scheduler.syncTasks.isEmpty());

            targetPreview.setItem(1, new ItemStack(Material.STONE));
            InventoryClickEvent placeholder = clickEvent(targetPreview, admin.asPlayer(), 1,
                InventoryType.SlotType.CONTAINER);
            this.service.onInventoryClick(placeholder);
            assertTrue(placeholder.isCancelled());
            assertTrue(this.scheduler.syncTasks.isEmpty());
            assertTrue(admin.messages().isEmpty());
            assertTrue(this.repository.deleted.isEmpty());
        }
    }

    @Test
    void closePreviewClickCancelsAndSchedulesCloseOnly() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            TestRestorePlayer target = new TestRestorePlayer("Target");
            this.repository.loaded.put(target.getUniqueId(), new InventoryData(new ItemStack[0], new ItemStack[4]));
            this.service.start();
            this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());
            Inventory preview = admin.openedInventories().get(0);
            InventoryClickEvent event = clickEvent(preview, admin.asPlayer(), 52,
                InventoryType.SlotType.CONTAINER);

            this.service.onInventoryClick(event);

            assertTrue(event.isCancelled());
            assertEquals(1, this.scheduler.syncTasks.size());
            assertEquals(0, admin.closeInventoryCalls());
            assertTrue(admin.messages().isEmpty());
            assertTrue(this.broadcasts.staffMessages.isEmpty());
            assertTrue(this.repository.deleted.isEmpty());

            this.scheduler.runAll();

            assertEquals(1, admin.closeInventoryCalls());
        }
    }

    @Test
    void rollbackWithOfflineTargetSendsNotOnlineAndStillSchedulesClose() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            TestRestorePlayer target = new TestRestorePlayer("Target");
            this.repository.loaded.put(target.getUniqueId(), new InventoryData(new ItemStack[0], new ItemStack[4]));
            this.service.start();
            this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());
            Inventory preview = admin.openedInventories().get(0);
            InventoryClickEvent event = clickEvent(preview, admin.asPlayer(), 53,
                InventoryType.SlotType.CONTAINER);

            this.service.onInventoryClick(event);

            assertTrue(event.isCancelled());
            assertEquals(Collections.singletonList("Target"), this.players.requested);
            assertEquals(Collections.singletonList("PNOT_ONLINE Target"), admin.messages());
            assertTrue(target.messages().isEmpty());
            assertTrue(this.broadcasts.staffMessages.isEmpty());
            assertTrue(this.repository.deleted.isEmpty());
            assertEquals(1, this.scheduler.syncTasks.size());
            this.scheduler.runAll();
            assertEquals(1, admin.closeInventoryCalls());
            assertEquals(0, target.closeInventoryCalls());
        }
    }

    @Test
    void rollbackWithOnlineTargetRestoresInventoryBroadcastsDeletesDataAndCloses() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            TestRestorePlayer target = new TestRestorePlayer("Target");
            ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
            ItemStack boots = new ItemStack(Material.DIAMOND_BOOTS);
            ItemStack[] contents = new ItemStack[36];
            contents[0] = sword;
            ItemStack[] armor = new ItemStack[4];
            armor[0] = boots;
            this.repository.loaded.put(target.getUniqueId(),
                new InventoryData(contents, armor));
            this.service.start();
            this.service.openRestoreInventory(admin.asPlayer(), target.asPlayer());
            this.players.online.put("Target", target.asPlayer());
            target.contents(new ItemStack(Material.DIRT)).armor(new ItemStack(Material.LEATHER_HELMET));
            Inventory preview = admin.openedInventories().get(0);
            InventoryClickEvent event = clickEvent(preview, admin.asPlayer(), 53,
                InventoryType.SlotType.CONTAINER);

            this.service.onInventoryClick(event);

            assertTrue(event.isCancelled());
            assertEquals(Collections.singletonList("Target"), this.players.requested);
            assertEquals(sword, target.contents()[0]);
            assertEquals(boots, target.armor()[0]);
            assertEquals(Collections.singletonList("PRESTORED Admin Target"), this.broadcasts.staffMessages);
            assertEquals(Collections.singletonList("PRESTORED_PLAYER Admin"), target.messages());
            assertEquals(Collections.singletonList(target.getUniqueId()), this.repository.deleted);
            assertEquals(1, this.scheduler.syncTasks.size());
            this.scheduler.runAll();
            assertEquals(1, admin.closeInventoryCalls());
            assertEquals(0, target.closeInventoryCalls());

            TestRestorePlayer anotherAdmin = new TestRestorePlayer("AnotherAdmin");
            this.service.openRestoreInventory(anotherAdmin.asPlayer(), target.asPlayer());
            assertEquals(Collections.singletonList("PNOTHING Target"), anotherAdmin.messages());
        }
    }

    @Test
    void rollbackWithMissingDataThrowsLegacyNullPointerException() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.service.start();
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            TestRestorePlayer target = new TestRestorePlayer("Target");
            this.players.online.put("Target", target.asPlayer());
            Inventory preview = TestInventories.create(54, "Target's Inventory");
            ItemStack rollback = new ItemStack(Material.STAINED_CLAY, 1, (short) 5);
            ItemMeta meta = rollback.getItemMeta();
            meta.setDisplayName(ChatColor.GREEN + "Rollback Inventory (Target)");
            rollback.setItemMeta(meta);
            preview.setItem(53, rollback);
            InventoryClickEvent event = clickEvent(preview, admin.asPlayer(), 53,
                InventoryType.SlotType.CONTAINER);

            assertThrows(NullPointerException.class, () -> this.service.onInventoryClick(event));
            assertTrue(event.isCancelled());
            assertTrue(this.scheduler.syncTasks.isEmpty());
        }
    }

    private static InventoryView view(Inventory inventory, Player player) {
        InventoryView view = mock(InventoryView.class);
        Inventory bottom = TestInventories.create(36, "Player");
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(bottom);
        when(view.getPlayer()).thenReturn(player);
        when(view.getItem(anyInt())).thenAnswer(invocation -> inventory.getItem(invocation.getArgument(0)));
        return view;
    }

    private static InventoryClickEvent clickEvent(Inventory inventory, Player player, int slot,
                                                  InventoryType.SlotType slotType) {
        return new InventoryClickEvent(view(inventory, player), slotType, slot, false, false);
    }

    private static UUID uuid(String name) {
        return UUID.nameUUIDFromBytes(("restore-player:" + name).getBytes());
    }
}
