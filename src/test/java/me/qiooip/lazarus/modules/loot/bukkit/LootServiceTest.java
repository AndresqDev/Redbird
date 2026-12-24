package me.qiooip.lazarus.modules.loot.bukkit;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.support.FakeLootMessages;
import me.qiooip.lazarus.modules.loot.support.FakeLootRepository;
import me.qiooip.lazarus.modules.loot.support.FakeLootSettings;
import me.qiooip.lazarus.modules.loot.support.LootTestSupport;
import me.qiooip.lazarus.modules.loot.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.loot.support.TestBukkitServer;
import me.qiooip.lazarus.modules.loot.support.TestConsoleSender;
import me.qiooip.lazarus.modules.loot.support.TestInventories;
import me.qiooip.lazarus.modules.loot.support.TestPlayer;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class LootServiceTest {

    private TestBukkitServer server;
    private FakeLootRepository repository;
    private FakeLootSettings settings;
    private FakeLootMessages messages;
    private RecordingListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.repository = new FakeLootRepository();
        this.settings = new FakeLootSettings();
        this.messages = LootTestSupport.messages();
        this.listeners = new RecordingListenerRegistrar();
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private LootService newService() {
        return new LootService(this.repository, this.settings, this.messages, this.listeners);
    }

    @Test
    void defaultsAreCreatedInMemoryAndSavedOnlyOnStop() {
        LootService service = this.newService();

        service.start();

        assertEquals(1, this.repository.loadCalls);
        assertTrue(this.repository.saved.isEmpty());
        assertEquals(1, this.listeners.registered.size());
        assertSame(service, this.listeners.registered.get(0));

        assertDefaultLoot(service, "Conquest");
        assertDefaultLoot(service, "EnderDragon");
        assertDefaultLoot(service, "DTC");
        assertSame(service.getLootByName("Conquest"), service.getLootByName("conquest"));

        service.stop();

        assertEquals(1, this.repository.saved.size());
        List<LootData> saved = this.repository.saved.get(0);
        assertEquals(3, saved.size());
        assertEquals("Conquest", saved.get(0).getName());
        assertEquals("EnderDragon", saved.get(1).getName());
        assertEquals("DTC", saved.get(2).getName());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(service, this.listeners.unregistered.get(0));
        assertNull(service.getLootByName("Conquest"));
    }

    private void assertDefaultLoot(LootService service, String name) {
        LootData loot = service.getLootByName(name);
        assertNotNull(loot);
        assertEquals(name, loot.getName());
        assertEquals(-1, loot.getAmount());
        assertEquals(1, loot.getItems().length);
        assertEquals(Material.COOKIE, loot.getItems()[0].getType());
        assertEquals(this.settings.inventorySize, loot.getInventory().getSize());
        assertEquals(this.settings.inventoryName.replace("<event>", name), loot.getInventory().getName());

        ItemStack cookie = loot.getInventory().getItem(this.settings.inventorySize / 2);
        assertNotNull(cookie);
        assertEquals(Material.COOKIE, cookie.getType());
        assertEquals(1, cookie.getAmount());
        assertEquals("\u00a7cDefault loot (Please change)", cookie.getItemMeta().getDisplayName());
    }

    @Test
    void existingNamesIgnoringCasePreventDefaultCreation() {
        this.repository.loaded.add(LootTestSupport.loot("conquest", 3,
            TestInventories.create(9, "inv-conquest"), new ItemStack(Material.DIAMOND)));
        this.repository.loaded.add(LootTestSupport.loot("ENDERDRAGON", 4,
            TestInventories.create(9, "inv-enderdragon"), new ItemStack(Material.GOLD_INGOT)));
        this.repository.loaded.add(LootTestSupport.loot("dtc", 5,
            TestInventories.create(9, "inv-dtc"), new ItemStack(Material.IRON_INGOT)));
        LootService service = this.newService();

        service.start();
        service.stop();

        assertEquals(1, this.repository.saved.size());
        List<LootData> saved = this.repository.saved.get(0);
        assertEquals(3, saved.size());
        assertEquals("conquest", saved.get(0).getName());
        assertEquals("ENDERDRAGON", saved.get(1).getName());
        assertEquals("dtc", saved.get(2).getName());
    }

    @Test
    void settingsAreReadLiveWhenCreatingLoot() {
        this.settings.inventorySize = 9;
        this.settings.inventoryName = "A<event>";
        LootService service = this.newService();
        service.start();

        assertEquals("AConquest", service.getLootByName("Conquest").getInventory().getName());
        assertEquals(9, service.getLootByName("Conquest").getInventory().getSize());

        this.settings.inventorySize = 27;
        this.settings.inventoryName = "B<event>";
        LootData loot = service.createLoot("Other");

        assertEquals(27, loot.getInventory().getSize());
        assertEquals("BOther", loot.getInventory().getName());
        assertNotNull(loot.getInventory().getItem(13));
        assertEquals(Material.COOKIE, loot.getInventory().getItem(13).getType());
        assertEquals(-1, loot.getAmount());
        assertEquals(1, loot.getItems().length);
        assertSame(loot, service.getLootByName("other"));
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void loadFailureAndNullLoadBehaviorMatchLegacyBoundaries() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        LootService failing = this.newService();

        assertThrows(IllegalStateException.class, failing::start);
        assertTrue(this.listeners.registered.isEmpty());
        failing.clearState();

        this.repository.loadFailure = null;
        this.repository.returnNull = true;
        LootService nullLoading = this.newService();

        assertThrows(NullPointerException.class, nullLoading::start);
        assertTrue(this.listeners.registered.isEmpty());
        nullLoading.clearState();
    }

    @Test
    void createLootAddsDuplicatesWithoutSaving() {
        LootService service = this.newService();
        service.start();

        LootData first = service.createLoot("Dup");
        LootData second = service.createLoot("dup");

        assertNotNull(first);
        assertNotNull(second);
        assertTrue(first != second);
        assertSame(first, service.getLootByName("DUP"));
        assertSame(first, service.getLootByName("dup"));
        assertTrue(this.repository.saved.isEmpty());

        service.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(5, this.repository.saved.get(0).size());
        assertEquals("Dup", this.repository.saved.get(0).get(3).getName());
        assertEquals("dup", this.repository.saved.get(0).get(4).getName());
    }

    @Test
    void removeLootSavesImmediatelyAndMissingNameAlsoSaves() {
        LootService service = this.newService();
        service.start();

        service.removeLoot("enderdragon");

        assertEquals(1, this.repository.saved.size());
        assertEquals(2, this.repository.saved.get(0).size());
        assertEquals("Conquest", this.repository.saved.get(0).get(0).getName());
        assertEquals("DTC", this.repository.saved.get(0).get(1).getName());
        assertNull(service.getLootByName("EnderDragon"));

        service.removeLoot("Missing");

        assertEquals(2, this.repository.saved.size());
        assertEquals(2, this.repository.saved.get(1).size());
        assertEquals("Conquest", this.repository.saved.get(1).get(0).getName());
        assertEquals("DTC", this.repository.saved.get(1).get(1).getName());
    }

    @Test
    void listLootsUsesSortedNamesExactFormatAndLiveValues() {
        this.repository.loaded.add(LootTestSupport.loot("Conquest", -1,
            TestInventories.create(9, "inv-conquest"), new ItemStack[2]));
        this.repository.loaded.add(LootTestSupport.loot("EnderDragon", 7,
            TestInventories.create(9, "inv-enderdragon"), new ItemStack[1]));
        this.repository.loaded.add(LootTestSupport.loot("DTC", 0,
            TestInventories.create(9, "inv-dtc"), new ItemStack[0]));
        this.repository.loaded.add(LootTestSupport.loot("Zeta", -1,
            TestInventories.create(9, "inv-zeta"), new ItemStack[1]));
        this.repository.loaded.add(LootTestSupport.loot("alpha", -2,
            TestInventories.create(9, "inv-alpha"), new ItemStack[2]));
        this.repository.loaded.add(LootTestSupport.loot("Beta", 5,
            TestInventories.create(9, "inv-beta"), new ItemStack[3]));
        this.settings.defaultRewardAmount = 9;
        LootService service = this.newService();
        service.start();
        TestConsoleSender sender = new TestConsoleSender();

        service.listLoots(sender);

        assertEquals(Arrays.asList(
            "HEADER",
            "TITLE",
            "Beta|3|5",
            "Conquest|2|9",
            "DTC|0|0",
            "EnderDragon|1|7",
            "Zeta|1|9",
            "alpha|2|-2",
            "FOOTER"
        ), sender.getMessages());

        this.settings.defaultRewardAmount = 4;
        this.messages.put(LootMessage.COMMAND_HEADER, "H2");
        this.messages.put(LootMessage.LIST_TITLE, "T2");
        this.messages.put(LootMessage.COMMAND_FOOTER, "F2");
        this.messages.put(LootMessage.LIST_FORMAT, "<amount>:<loot>:<itemcount>");
        TestConsoleSender secondSender = new TestConsoleSender();

        service.listLoots(secondSender);

        assertEquals(Arrays.asList(
            "H2",
            "T2",
            "5:Beta:3",
            "4:Conquest:2",
            "0:DTC:0",
            "7:EnderDragon:1",
            "4:Zeta:1",
            "-2:alpha:2",
            "F2"
        ), secondSender.getMessages());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void editLootTracksDuplicateUuidsAndAllowsEditingClicksUntilEveryEntryCloses() {
        LootService service = this.newService();
        service.start();
        LootData conquest = service.getLootByName("Conquest");
        TestPlayer editor = new TestPlayer("Editor");

        service.editLoot(editor.asPlayer(), conquest);
        service.editLoot(editor.asPlayer(), conquest);

        assertEquals(Arrays.asList(conquest.getInventory(), conquest.getInventory()),
            editor.openedInventories());
        assertTrue(this.repository.saved.isEmpty());

        InventoryClickEvent firstClick = LootTestSupport.clickEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer()));
        service.onInventoryClick(firstClick);
        assertFalse(firstClick.isCancelled());

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer())));
        assertEquals(Collections.singletonList("PEDITED Conquest"), editor.messages());

        InventoryClickEvent secondClick = LootTestSupport.clickEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer()));
        service.onInventoryClick(secondClick);
        assertFalse(secondClick.isCancelled());

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer())));
        assertEquals(Arrays.asList("PEDITED Conquest", "PEDITED Conquest"), editor.messages());

        InventoryClickEvent thirdClick = LootTestSupport.clickEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer()));
        service.onInventoryClick(thirdClick);
        assertTrue(thirdClick.isCancelled());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void inventoryClickCancelsOnlyNonEditingPlayersOnExactLootInventoryName() {
        LootService service = this.newService();
        service.start();
        LootData conquest = service.getLootByName("Conquest");
        Inventory inventory = conquest.getInventory();
        TestPlayer viewer = new TestPlayer("Viewer");

        InventoryClickEvent matching = LootTestSupport.clickEvent(
            LootTestSupport.view(inventory, viewer.asPlayer()));
        assertFalse(matching.isCancelled());
        service.onInventoryClick(matching);
        assertTrue(matching.isCancelled());

        HumanEntity humanEntity = mock(HumanEntity.class);
        InventoryClickEvent nonPlayer = LootTestSupport.clickEvent(
            LootTestSupport.view(inventory, humanEntity));
        service.onInventoryClick(nonPlayer);
        assertFalse(nonPlayer.isCancelled());

        Inventory differentCase = TestInventories.create(9, inventory.getName().toUpperCase());
        InventoryClickEvent wrongName = LootTestSupport.clickEvent(
            LootTestSupport.view(differentCase, viewer.asPlayer()));
        service.onInventoryClick(wrongName);
        assertFalse(wrongName.isCancelled());

        Inventory unknown = TestInventories.create(9, "unknown");
        InventoryClickEvent unknownEvent = LootTestSupport.clickEvent(
            LootTestSupport.view(unknown, viewer.asPlayer()));
        service.onInventoryClick(unknownEvent);
        assertFalse(unknownEvent.isCancelled());

        TestPlayer editor = new TestPlayer("Editor");
        service.editLoot(editor.asPlayer(), conquest);
        InventoryClickEvent editingClick = LootTestSupport.clickEvent(
            LootTestSupport.view(inventory, editor.asPlayer()));
        service.onInventoryClick(editingClick);
        assertFalse(editingClick.isCancelled());
    }

    @Test
    void inventoryCloseUpdatesFilteredItemsAndSendsLiveMessage() {
        LootService service = this.newService();
        service.start();
        LootData enderDragon = service.getLootByName("EnderDragon");
        Inventory inventory = enderDragon.getInventory();
        TestPlayer editor = new TestPlayer("Editor");
        service.editLoot(editor.asPlayer(), enderDragon);

        inventory.clear();
        ItemStack diamond = new ItemStack(Material.DIAMOND);
        ItemStack gold = new ItemStack(Material.GOLD_INGOT);
        inventory.setItem(0, diamond);
        inventory.setItem(1, new ItemStack(Material.AIR));
        inventory.setItem(2, gold);
        inventory.setItem(3, null);

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(inventory, editor.asPlayer())));

        assertEquals(2, enderDragon.getItems().length);
        assertSame(diamond, enderDragon.getItems()[0]);
        assertSame(gold, enderDragon.getItems()[1]);
        assertEquals(Collections.singletonList("PEDITED EnderDragon"), editor.messages());
        assertTrue(this.repository.saved.isEmpty());

        this.messages.prefix = "Q";
        editor.clearMessages();
        service.editLoot(editor.asPlayer(), enderDragon);
        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(inventory, editor.asPlayer())));
        assertEquals(Collections.singletonList("QEDITED EnderDragon"), editor.messages());
    }

    @Test
    void inventoryCloseIgnoresNonPlayersAndNonEditorsAndRetainsStateOnUnknownInventory() {
        LootService service = this.newService();
        service.start();
        LootData conquest = service.getLootByName("Conquest");
        Inventory inventory = conquest.getInventory();
        TestPlayer editor = new TestPlayer("Editor");
        Inventory other = TestInventories.create(9, "other");
        ItemStack diamond = new ItemStack(Material.DIAMOND);
        other.setItem(0, diamond);

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(inventory, mock(HumanEntity.class))));

        TestPlayer nonEditor = new TestPlayer("NonEditor");
        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(inventory, nonEditor.asPlayer())));
        assertTrue(nonEditor.messages().isEmpty());
        assertEquals(Material.COOKIE, conquest.getItems()[0].getType());

        service.editLoot(editor.asPlayer(), conquest);
        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(other, editor.asPlayer())));
        assertTrue(editor.messages().isEmpty());

        InventoryClickEvent stillEditingClick = LootTestSupport.clickEvent(
            LootTestSupport.view(inventory, editor.asPlayer()));
        service.onInventoryClick(stillEditingClick);
        assertFalse(stillEditingClick.isCancelled());

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(inventory, editor.asPlayer())));
        assertEquals(Collections.singletonList("PEDITED Conquest"), editor.messages());
    }

    @Test
    void inventoryCloseMatchesLootByInventoryNameAndReadsLootInventoryContents() {
        LootService service = this.newService();
        service.start();
        LootData conquest = service.getLootByName("Conquest");
        LootData enderDragon = service.getLootByName("EnderDragon");
        TestPlayer editor = new TestPlayer("Editor");

        service.editLoot(editor.asPlayer(), conquest);
        Inventory eventInventory = TestInventories.create(9, conquest.getInventory().getName());
        eventInventory.setItem(0, new ItemStack(Material.GOLD_INGOT));

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(eventInventory, editor.asPlayer())));

        assertEquals(1, conquest.getItems().length);
        assertEquals(Material.COOKIE, conquest.getItems()[0].getType());
        assertEquals(1, enderDragon.getItems().length);
        assertEquals(Material.COOKIE, enderDragon.getItems()[0].getType());
        assertEquals(Collections.singletonList("PEDITED Conquest"), editor.messages());
    }

    @Test
    void inventoryCloseOnOtherLootInventoryUsesThatLootAndClearsEditingEntry() {
        LootService service = this.newService();
        service.start();
        LootData conquest = service.getLootByName("Conquest");
        LootData enderDragon = service.getLootByName("EnderDragon");
        enderDragon.getInventory().clear();
        ItemStack diamond = new ItemStack(Material.DIAMOND);
        enderDragon.getInventory().setItem(0, diamond);
        TestPlayer editor = new TestPlayer("Editor");
        service.editLoot(editor.asPlayer(), conquest);

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(enderDragon.getInventory(), editor.asPlayer())));

        assertEquals(Collections.singletonList("PEDITED EnderDragon"), editor.messages());
        assertEquals(1, enderDragon.getItems().length);
        assertSame(diamond, enderDragon.getItems()[0]);
        assertEquals(Material.COOKIE, conquest.getItems()[0].getType());

        InventoryClickEvent click = LootTestSupport.clickEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer()));
        service.onInventoryClick(click);
        assertTrue(click.isCancelled());
    }

    @Test
    void stopSavesClearsEditingAndUnregistersListener() {
        LootService service = this.newService();
        service.start();
        LootData conquest = service.getLootByName("Conquest");
        TestPlayer editor = new TestPlayer("Editor");
        service.editLoot(editor.asPlayer(), conquest);

        service.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(3, this.repository.saved.get(0).size());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(service, this.listeners.unregistered.get(0));
        assertNull(service.getLootByName("Conquest"));

        InventoryClickEvent click = LootTestSupport.clickEvent(
            LootTestSupport.view(conquest.getInventory(), new TestPlayer("Viewer").asPlayer()));
        service.onInventoryClick(click);
        assertFalse(click.isCancelled());

        service.onInventoryClose(LootTestSupport.closeEvent(
            LootTestSupport.view(conquest.getInventory(), editor.asPlayer())));
        assertTrue(editor.messages().isEmpty());
    }

    @Test
    void eventHandlerAnnotationsPreserveCancellationPolicy() throws NoSuchMethodException {
        EventHandler clickHandler = LootService.class
            .getMethod("onInventoryClick", InventoryClickEvent.class)
            .getAnnotation(EventHandler.class);
        EventHandler closeHandler = LootService.class
            .getMethod("onInventoryClose", InventoryCloseEvent.class)
            .getAnnotation(EventHandler.class);

        assertNotNull(clickHandler);
        assertTrue(clickHandler.ignoreCancelled());
        assertNotNull(closeHandler);
        assertFalse(closeHandler.ignoreCancelled());
    }
}
