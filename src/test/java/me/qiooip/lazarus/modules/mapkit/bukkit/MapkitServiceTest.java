package me.qiooip.lazarus.modules.mapkit.bukkit;

import me.qiooip.lazarus.modules.mapkit.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitCodec;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitInventoryFactory;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitMessages;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitSettings;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitStorage;
import me.qiooip.lazarus.modules.mapkit.support.TestMapkitPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MapkitServiceTest {

    private FakeMapkitSettings settings;
    private FakeMapkitStorage storage;
    private FakeMapkitCodec codec;
    private FakeMapkitInventoryFactory factory;
    private FakeMapkitMessages messages;
    private FakeListenerRegistrar listeners;
    private MapkitService service;
    private Inventory inventory;
    private TestMapkitPlayer admin;
    private ItemStack[] storedContents;

    @BeforeEach
    void setUp() {
        this.settings = new FakeMapkitSettings();
        this.storage = new FakeMapkitStorage();
        this.codec = new FakeMapkitCodec();
        this.factory = new FakeMapkitInventoryFactory();
        this.messages = new FakeMapkitMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new MapkitService(this.settings, this.storage, this.codec, this.factory,
            this.messages, this.listeners);
        this.inventory = mock(Inventory.class);
        when(this.inventory.getName()).thenReturn("§4§lMapKit");
        this.storedContents = new ItemStack[]{mock(ItemStack.class), mock(ItemStack.class)};
        when(this.inventory.getContents()).thenReturn(this.storedContents);
        this.factory.inventory = this.inventory;
        this.admin = new TestMapkitPlayer("Admin").permission("lazarus.mapkit.edit");
    }

    private InventoryView view(Inventory top, Player player) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(top);
        when(view.getPlayer()).thenReturn(player);
        return view;
    }

    private InventoryClickEvent clickEvent(Inventory top, Player player) {
        return new InventoryClickEvent(this.view(top, player), InventoryType.SlotType.CONTAINER, 0,
            ClickType.LEFT, InventoryAction.PICKUP_ALL);
    }

    private InventoryCloseEvent closeEvent(Inventory top, Player player) {
        return new InventoryCloseEvent(this.view(top, player));
    }

    @Test
    void startLoadsEmptyInventoryRegistersListenerAndStopSavesAndUnregistersOnce() {
        this.settings.inventoryName = "Title";
        this.settings.inventorySize = 9;
        this.service.start();

        assertEquals(1, this.factory.calls);
        assertEquals("Title", this.factory.createdName);
        assertEquals(9, this.factory.createdSize);
        assertEquals(1, this.settings.nameCalls);
        assertEquals(1, this.settings.sizeCalls);
        assertEquals(1, this.storage.loadCalls);
        assertTrue(this.codec.decodeInputs.isEmpty());
        verify(this.inventory, never()).setContents(any(ItemStack[].class));
        assertSame(this.inventory, this.service.getMapkitInventory());
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);

        this.service.stop();

        assertEquals(1, this.storage.saveCalls);
        assertEquals("encoded", this.storage.saved);
        assertEquals(1, this.codec.encodeInputs.size());
        assertSame(this.storedContents, this.codec.encodeInputs.get(0));
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);

        this.service.stop();
        assertEquals(1, this.storage.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void nullOrEmptyStorageSkipsDecodingAndSettingContents() {
        this.storage.load = null;
        this.service.start();
        assertTrue(this.codec.decodeInputs.isEmpty());
        verify(this.inventory, never()).setContents(any(ItemStack[].class));
        this.service.stop();
        assertEquals(1, this.storage.saveCalls);
    }

    @Test
    void startLoadsStoredContentsWhenWithinConfiguredSize() {
        this.storage.load = "payload";
        this.codec.decoded = this.storedContents;
        this.settings.inventorySize = 54;
        this.service.start();

        assertEquals(Collections.singletonList("payload"), this.codec.decodeInputs);
        verify(this.inventory).setContents(this.storedContents);
        assertEquals(2, this.settings.sizeCalls);
        this.service.stop();
    }

    @Test
    void startTruncatesStoredContentsLargerThanConfiguredSize() {
        this.storage.load = "payload";
        ItemStack[] decoded = new ItemStack[12];
        for(int index = 0; index < decoded.length; index++) {
            decoded[index] = mock(ItemStack.class);
        }
        this.codec.decoded = decoded;
        this.settings.inventorySize = 9;
        this.service.start();

        ArgumentCaptor<ItemStack[]> captor = ArgumentCaptor.forClass(ItemStack[].class);
        verify(this.inventory).setContents(captor.capture());
        ItemStack[] applied = captor.getValue();
        assertEquals(9, applied.length);
        assertArrayEquals(Arrays.copyOf(decoded, 9), applied);
        assertEquals(2, this.settings.sizeCalls);
        this.service.stop();
    }

    @Test
    void startDecodeFailureKeepsAssignedInventoryAndDoesNotRegisterOrSaveOnStop() {
        this.storage.load = "broken";
        this.codec.decodeFailure = new IllegalStateException("bad data");
        assertThrows(IllegalStateException.class, this.service::start);

        assertSame(this.inventory, this.service.getMapkitInventory());
        assertTrue(this.listeners.registered.isEmpty());
        this.service.stop();
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void startStorageFailureDoesNotRegisterOrSaveOnStop() {
        this.storage.loadFailure = new IllegalStateException("cannot load");
        assertThrows(IllegalStateException.class, this.service::start);

        assertSame(this.inventory, this.service.getMapkitInventory());
        assertTrue(this.listeners.registered.isEmpty());
        this.service.stop();
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void startListenerFailureDoesNotUnregisterOrSaveOnStop() {
        this.listeners.failOnRegisterCall = 0;
        assertThrows(IllegalStateException.class, this.service::start);

        assertSame(this.inventory, this.service.getMapkitInventory());
        assertTrue(this.listeners.registered.isEmpty());
        this.service.stop();
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void stopSaveFailureStillUnregistersAndRemainsIdempotent() {
        this.service.start();
        this.storage.saveFailure = new IllegalStateException("cannot save");
        assertThrows(IllegalStateException.class, this.service::stop);

        assertEquals(1, this.storage.saveCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.storage.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartDoesNothing() {
        this.service.stop();
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void clickOnMatchingInventoryCancelsWithoutEditModeOrPermission() {
        this.service.start();
        TestMapkitPlayer player = new TestMapkitPlayer("Player");
        InventoryClickEvent denied = this.clickEvent(this.inventory, player.asPlayer());
        this.service.onInventoryClick(denied);
        assertTrue(denied.isCancelled());

        TestMapkitPlayer editor = new TestMapkitPlayer("Editor").permission("lazarus.mapkit.edit");
        InventoryClickEvent notEditing = this.clickEvent(this.inventory, editor.asPlayer());
        this.service.onInventoryClick(notEditing);
        assertTrue(notEditing.isCancelled());

        this.service.setEditingMapkit(player.asPlayer());
        InventoryClickEvent noPermission = this.clickEvent(this.inventory, player.asPlayer());
        this.service.onInventoryClick(noPermission);
        assertTrue(noPermission.isCancelled());
    }

    @Test
    void clickOnDifferentInventoryNameIsIgnored() {
        this.service.start();
        Inventory other = mock(Inventory.class);
        when(other.getName()).thenReturn("Other");
        InventoryClickEvent event = this.clickEvent(other, new TestMapkitPlayer("Player").asPlayer());
        this.service.onInventoryClick(event);
        assertFalse(event.isCancelled());
    }

    @Test
    void clickAllowsEditorAndDuplicateEditingEntriesRemainUntilEachClose() {
        this.service.start();
        this.service.setEditingMapkit(this.admin.asPlayer());
        this.service.setEditingMapkit(this.admin.asPlayer());

        InventoryClickEvent firstClick = this.clickEvent(this.inventory, this.admin.asPlayer());
        this.service.onInventoryClick(firstClick);
        assertFalse(firstClick.isCancelled());

        this.service.onInventoryClose(this.closeEvent(this.inventory, this.admin.asPlayer()));
        assertEquals(1, this.storage.saveCalls);
        assertEquals(Collections.singletonList("PMAPKIT_EDIT_MESSAGE"), this.admin.messages());

        InventoryClickEvent secondClick = this.clickEvent(this.inventory, this.admin.asPlayer());
        this.service.onInventoryClick(secondClick);
        assertFalse(secondClick.isCancelled());

        this.service.onInventoryClose(this.closeEvent(this.inventory, this.admin.asPlayer()));
        assertEquals(2, this.storage.saveCalls);
        assertEquals(Arrays.asList("PMAPKIT_EDIT_MESSAGE", "PMAPKIT_EDIT_MESSAGE"),
            this.admin.messages());

        InventoryClickEvent thirdClick = this.clickEvent(this.inventory, this.admin.asPlayer());
        this.service.onInventoryClick(thirdClick);
        assertTrue(thirdClick.isCancelled());
    }

    @Test
    void closeIgnoresOtherInventoriesAndNonEditors() {
        this.service.start();
        Inventory other = mock(Inventory.class);
        when(other.getName()).thenReturn("Other");

        this.service.onInventoryClose(this.closeEvent(other, this.admin.asPlayer()));
        this.service.onInventoryClose(this.closeEvent(this.inventory, this.admin.asPlayer()));
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.admin.messages().isEmpty());

        this.service.setEditingMapkit(this.admin.asPlayer());
        this.service.onInventoryClose(this.closeEvent(other, this.admin.asPlayer()));
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.admin.messages().isEmpty());

        this.service.onInventoryClose(this.closeEvent(this.inventory, this.admin.asPlayer()));
        assertEquals(1, this.storage.saveCalls);
        assertEquals(Collections.singletonList("PMAPKIT_EDIT_MESSAGE"), this.admin.messages());
    }

    @Test
    void closeMessagesAreReadLive() {
        this.service.start();
        this.service.setEditingMapkit(this.admin.asPlayer());
        this.messages.prefix = "NEW";
        this.messages.put(me.qiooip.lazarus.modules.mapkit.api.MapkitMessage.MAPKIT_EDIT_MESSAGE, "EDITED");
        this.service.onInventoryClose(this.closeEvent(this.inventory, this.admin.asPlayer()));
        assertEquals(Collections.singletonList("NEWEDITED"), this.admin.messages());
    }

    @Test
    void eventAnnotationsMatchLegacy() throws Exception {
        Method click = MapkitService.class.getMethod("onInventoryClick", InventoryClickEvent.class);
        EventHandler clickAnnotation = click.getAnnotation(EventHandler.class);
        assertEquals(true, clickAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, clickAnnotation.priority());

        Method close = MapkitService.class.getMethod("onInventoryClose", InventoryCloseEvent.class);
        EventHandler closeAnnotation = close.getAnnotation(EventHandler.class);
        assertEquals(false, closeAnnotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, closeAnnotation.priority());
    }
}
