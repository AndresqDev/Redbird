package me.qiooip.lazarus.modules.settings.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.settings.api.SettingsEntry;
import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import me.qiooip.lazarus.modules.settings.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsConfig;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsInventories;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsMessages;
import me.qiooip.lazarus.modules.settings.support.FakeSettingsServer;
import me.qiooip.lazarus.modules.settings.support.TestSettingsPlayer;
import me.qiooip.lazarus.modules.settings.support.TestSettingsProfile;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SettingsServiceTest {

    private ProfilesApi profiles;
    private FakeSettingsConfig config;
    private FakeSettingsMessages messages;
    private FakeSettingsInventories inventories;
    private FakeSettingsServer server;
    private FakeListenerRegistrar listeners;
    private SettingsService service;
    private Map<UUID, Userdata> userdata;
    private TestSettingsPlayer player;
    private TestSettingsProfile profile;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = new HashMap<>();
        when(this.profiles.getUserdata(any(Player.class))).thenAnswer(invocation ->
            this.userdata.get(((Player) invocation.getArgument(0)).getUniqueId()));
        this.config = new FakeSettingsConfig();
        this.messages = new FakeSettingsMessages();
        this.inventories = new FakeSettingsInventories();
        this.server = new FakeSettingsServer();
        this.listeners = new FakeListenerRegistrar();
        this.player = new TestSettingsPlayer("Player");
        this.profile = new TestSettingsProfile();
        this.userdata.put(this.player.getUniqueId(), this.profile.asUserdata());
        this.service = this.newService();
    }

    private SettingsService newService() {
        return new SettingsService(this.profiles, this.config, this.messages, this.inventories, this.server,
            this.listeners);
    }

    private SettingsEntry entry(String displayName, int slot, String type, String command,
                                List<String> onLore, List<String> offLore) {
        ItemStack item = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(item.getItemMeta()).thenReturn(meta);
        when(meta.getDisplayName()).thenReturn(displayName);
        return new SettingsEntry(item, slot, type, command, onLore, offLore);
    }

    private InventoryClickEvent clickEvent(Inventory inventory, HumanEntity who, ItemStack current,
                                           InventoryType.SlotType slotType) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(mock(Inventory.class));
        when(view.getPlayer()).thenReturn(who);
        when(view.getItem(anyInt())).thenReturn(current);
        return new InventoryClickEvent(view, slotType, 0, false, false);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    @Test
    void constructorLoadsEntriesAndOnlineInventoriesWithCurrentLore() {
        SettingsEntry first = this.entry("Toggle messages", 2, "<messages>", "/togglemessages",
            Collections.singletonList("on"), Collections.singletonList("off"));
        SettingsEntry second = this.entry("Toggle cobble", 4, "<cobble>", "/togglecobble",
            Collections.singletonList("cobble on"), Collections.singletonList("cobble off"));
        this.config.entries = Arrays.asList(first, second);
        this.config.inventorySize = 27;
        this.config.inventoryName = "Custom";
        this.profile.settings.setMessages(true);
        this.profile.settings.setCobble(false);
        this.server.onlinePlayers.add(this.player.asPlayer());
        this.config.loadCalls = 0;

        SettingsService loaded = this.newService();

        assertEquals(1, this.config.loadCalls);
        assertEquals(1, this.inventories.created.size());
        FakeSettingsInventories.CreatedInventory created = this.inventories.created.get(0);
        assertSame(this.player.asPlayer(), created.player);
        assertEquals(27, created.size);
        assertEquals("Custom", created.title);
        assertSame(first.getItem(), created.items.get(2));
        assertSame(second.getItem(), created.items.get(4));
        assertEquals(2, this.inventories.loreCalls.size());
        assertSame(first.getItem(), this.inventories.loreCalls.get(0).item);
        assertEquals(Collections.singletonList("on"), this.inventories.loreCalls.get(0).lore);
        assertEquals(Collections.singletonList("cobble off"), this.inventories.loreCalls.get(1).lore);
        assertSame(created.inventory, loaded.getSettingsInventory(this.player.asPlayer()));
        loaded.stop();
    }

    @Test
    void joinUsesLiveConfigAndQuitRemovesInventory() {
        this.service.start();
        this.config.inventorySize = 36;
        this.config.inventoryName = "Live title";
        TestSettingsPlayer other = new TestSettingsPlayer("Other");
        TestSettingsProfile otherProfile = new TestSettingsProfile();
        this.userdata.put(other.getUniqueId(), otherProfile.asUserdata());

        this.service.onPlayerJoin(new PlayerJoinEvent(other.asPlayer(), ""));

        assertEquals(1, this.inventories.created.size());
        FakeSettingsInventories.CreatedInventory created = this.inventories.created.get(0);
        assertSame(other.asPlayer(), created.player);
        assertEquals(36, created.size);
        assertEquals("Live title", created.title);
        assertSame(created.inventory, this.service.getSettingsInventory(other.asPlayer()));

        this.service.onPlayerQuit(new PlayerQuitEvent(other.asPlayer(), "quit"));
        assertNull(this.service.getSettingsInventory(other.asPlayer()));
    }

    @Test
    void startStopRegistersUnregistersOnceAndClearsInventories() {
        this.service.start();
        this.service.onPlayerJoin(new PlayerJoinEvent(this.player.asPlayer(), ""));
        assertSame(this.inventories.created.get(0).inventory,
            this.service.getSettingsInventory(this.player.asPlayer()));

        this.service.stop();

        assertNull(this.service.getSettingsInventory(this.player.asPlayer()));
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        SettingsService failed = this.newService();
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void toggleMethodsMutateSettingsAndUseLiveMessages() {
        this.messages.prefix = "LIVE";

        this.service.togglePublicChat(this.player.asPlayer());
        assertFalse(this.profile.settings.isPublicChat());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_PUBLIC_CHAT_TOGGLED_OFF,
            this.player.messages().get(0));
        this.service.togglePublicChat(this.player.asPlayer());
        assertTrue(this.profile.settings.isPublicChat());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_PUBLIC_CHAT_TOGGLED_ON,
            this.player.messages().get(1));

        this.resetMessages();
        this.service.toggleCobble(this.player.asPlayer());
        assertFalse(this.profile.settings.isCobble());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_COBBLE_TOGGLED_OFF, this.player.messages().get(0));
        this.service.toggleCobble(this.player.asPlayer());
        assertTrue(this.profile.settings.isCobble());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_COBBLE_TOGGLED_ON, this.player.messages().get(1));

        this.resetMessages();
        this.service.toggleDeathMessages(this.player.asPlayer());
        assertFalse(this.profile.settings.isDeathMessages());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_DEATHMESSAGES_TOGGLED_OFF,
            this.player.messages().get(0));
        this.service.toggleDeathMessages(this.player.asPlayer());
        assertTrue(this.profile.settings.isDeathMessages());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_DEATHMESSAGES_TOGGLED_ON,
            this.player.messages().get(1));

        this.resetMessages();
        this.service.toggleFoundOre(this.player.asPlayer());
        assertFalse(this.profile.settings.isFoundOre());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_FOUND_ORE_TOGGLED_OFF, this.player.messages().get(0));
        this.service.toggleFoundOre(this.player.asPlayer());
        assertTrue(this.profile.settings.isFoundOre());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_FOUND_ORE_TOGGLED_ON, this.player.messages().get(1));

        this.resetMessages();
        this.service.toggleLightning(this.player.asPlayer());
        assertFalse(this.profile.settings.isLightning());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_LIGHTNING_TOGGLED_OFF, this.player.messages().get(0));
        this.service.toggleLightning(this.player.asPlayer());
        assertTrue(this.profile.settings.isLightning());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_LIGHTNING_TOGGLED_ON, this.player.messages().get(1));

        this.resetMessages();
        this.service.toggleScoreboard(this.player.asPlayer());
        assertFalse(this.profile.settings.isScoreboard());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_SCOREBOARD_TOGGLED_OFF, this.player.messages().get(0));
        this.service.toggleScoreboard(this.player.asPlayer());
        assertTrue(this.profile.settings.isScoreboard());
        assertEquals("LIVE" + SettingsMessage.TOGGLE_SCOREBOARD_TOGGLED_ON, this.player.messages().get(1));
    }

    private void resetMessages() {
        this.player.clearMessages();
        this.player.messages().clear();
    }

    @Test
    void clickCancelsChatsCommandAndUpdatesLore() {
        SettingsEntry entry = this.entry("Toggle messages", 3, "<messages>", "/togglemessages",
            Collections.singletonList("on"), Collections.singletonList("off"));
        this.config.entries = Collections.singletonList(entry);
        this.profile.settings.setMessages(false);
        SettingsService loaded = this.newService();
        this.inventories.loreCalls.clear();

        Inventory inventory = mock(Inventory.class);
        when(inventory.getName()).thenReturn("Title");
        when(inventory.getItem(anyInt())).thenReturn(null);
        ItemStack clicked = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(clicked.hasItemMeta()).thenReturn(true);
        when(clicked.getItemMeta()).thenReturn(meta);
        when(meta.hasDisplayName()).thenReturn(true);
        when(meta.getDisplayName()).thenReturn("Toggle messages");

        InventoryClickEvent event = this.clickEvent(inventory, this.player.asPlayer(), clicked,
            InventoryType.SlotType.CONTAINER);
        loaded.onInventoryClick(event);

        assertTrue(event.isCancelled());
        assertEquals(Collections.singletonList("/togglemessages"), this.player.chat());
        assertEquals(1, this.inventories.loreCalls.size());
        assertSame(entry.getItem(), this.inventories.loreCalls.get(0).item);
        assertEquals(Collections.singletonList("off"), this.inventories.loreCalls.get(0).lore);
        loaded.stop();
    }

    @Test
    void clickIgnoresOutsideNonPlayerWrongInventoryAndInvalidItems() {
        SettingsEntry entry = this.entry("Toggle messages", 3, "<messages>", "/togglemessages",
            Collections.singletonList("on"), Collections.singletonList("off"));
        this.config.entries = Collections.singletonList(entry);

        Inventory outsideInventory = mock(Inventory.class);
        when(outsideInventory.getName()).thenReturn("Title");
        InventoryClickEvent outside = this.clickEvent(outsideInventory, this.player.asPlayer(), null,
            InventoryType.SlotType.OUTSIDE);
        this.service.onInventoryClick(outside);
        assertFalse(outside.isCancelled());

        Inventory wrongInventory = mock(Inventory.class);
        when(wrongInventory.getName()).thenReturn("Wrong");
        InventoryClickEvent wrong = this.clickEvent(wrongInventory, this.player.asPlayer(), null,
            InventoryType.SlotType.CONTAINER);
        this.service.onInventoryClick(wrong);
        assertFalse(wrong.isCancelled());

        Inventory inventory = mock(Inventory.class);
        when(inventory.getName()).thenReturn("Title");
        InventoryClickEvent nonPlayer = this.clickEvent(inventory, mock(HumanEntity.class), null,
            InventoryType.SlotType.CONTAINER);
        this.service.onInventoryClick(nonPlayer);
        assertFalse(nonPlayer.isCancelled());

        InventoryClickEvent nullItem = this.clickEvent(inventory, this.player.asPlayer(), null,
            InventoryType.SlotType.CONTAINER);
        this.service.onInventoryClick(nullItem);
        assertTrue(nullItem.isCancelled());
        assertTrue(this.player.chat().isEmpty());

        ItemStack noMeta = mock(ItemStack.class);
        InventoryClickEvent noMetaEvent = this.clickEvent(inventory, this.player.asPlayer(), noMeta,
            InventoryType.SlotType.CONTAINER);
        this.service.onInventoryClick(noMetaEvent);
        assertTrue(noMetaEvent.isCancelled());

        ItemStack metaNoName = mock(ItemStack.class);
        ItemMeta meta = mock(ItemMeta.class);
        when(metaNoName.getItemMeta()).thenReturn(meta);
        when(metaNoName.hasItemMeta()).thenReturn(true);
        when(meta.hasDisplayName()).thenReturn(false);
        InventoryClickEvent noNameEvent = this.clickEvent(inventory, this.player.asPlayer(), metaNoName,
            InventoryType.SlotType.CONTAINER);
        this.service.onInventoryClick(noNameEvent);
        assertTrue(noNameEvent.isCancelled());

        ItemStack unknown = mock(ItemStack.class);
        ItemMeta unknownMeta = mock(ItemMeta.class);
        when(unknown.getItemMeta()).thenReturn(unknownMeta);
        when(unknown.hasItemMeta()).thenReturn(true);
        when(unknownMeta.hasDisplayName()).thenReturn(true);
        when(unknownMeta.getDisplayName()).thenReturn("Unknown");
        InventoryClickEvent unknownEvent = this.clickEvent(inventory, this.player.asPlayer(), unknown,
            InventoryType.SlotType.CONTAINER);
        this.service.onInventoryClick(unknownEvent);
        assertTrue(unknownEvent.isCancelled());
        assertTrue(this.player.chat().isEmpty());
        assertTrue(this.inventories.loreCalls.isEmpty());
    }
}
