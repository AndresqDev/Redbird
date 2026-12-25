package me.qiooip.lazarus.modules.stats.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.stats.api.StatsItemTemplate;
import me.qiooip.lazarus.modules.stats.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.stats.support.FakeStatsInventories;
import me.qiooip.lazarus.modules.stats.support.FakeStatsItems;
import me.qiooip.lazarus.modules.stats.support.FakeStatsSettings;
import me.qiooip.lazarus.modules.stats.support.FakeStatsStatistics;
import me.qiooip.lazarus.modules.stats.support.TestBukkitServer;
import me.qiooip.lazarus.modules.stats.support.TestStatsPlayer;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatsServiceTest {

    private FakeStatsSettings settings;
    private FakeStatsItems items;
    private FakeStatsInventories inventories;
    private FakeStatsStatistics statistics;
    private ProfilesApi profiles;
    private FakeListenerRegistrar listeners;
    private StatsService service;
    private ItemStack killsBase;
    private ItemStack deathsBase;
    private ItemStack balanceBase;
    private ItemStack diamondBase;
    private ItemStack emeraldBase;
    private ItemStack unknownBase;

    @BeforeEach
    void setUp() {
        this.settings = new FakeStatsSettings();
        this.items = new FakeStatsItems();
        this.inventories = new FakeStatsInventories();
        this.statistics = new FakeStatsStatistics();
        this.profiles = mock(ProfilesApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.service = new StatsService(this.settings, this.items, this.inventories, this.statistics,
            this.profiles, this.listeners);
        this.killsBase = mock(ItemStack.class);
        this.deathsBase = mock(ItemStack.class);
        this.balanceBase = mock(ItemStack.class);
        this.diamondBase = mock(ItemStack.class);
        this.emeraldBase = mock(ItemStack.class);
        this.unknownBase = mock(ItemStack.class);
        this.items.parsed.put("KILLS", this.killsBase);
        this.items.parsed.put("DEATHS", this.deathsBase);
        this.items.parsed.put("BALANCE", this.balanceBase);
        this.items.parsed.put("DIAMOND", this.diamondBase);
        this.items.parsed.put("EMERALD", this.emeraldBase);
        this.items.parsed.put("UNKNOWN", this.unknownBase);
    }

    private void standardTemplates() {
        this.settings.itemTemplates = Arrays.asList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12),
            new StatsItemTemplate("&cDeaths: &7", "<deaths>", "DEATHS", 13),
            new StatsItemTemplate("&6Balance: &7$", "<balance>", "BALANCE", 14),
            new StatsItemTemplate("&bDiamonds: &c", "<diamonds>", "DIAMOND", 15));
    }

    private void stubUserdata(Player player, int kills, int deaths, int balance) {
        Userdata data = mock(Userdata.class);
        when(data.getKills()).thenReturn(kills);
        when(data.getDeaths()).thenReturn(deaths);
        when(data.getBalance()).thenReturn(balance);
        when(this.profiles.getUserdata(player)).thenReturn(data);
    }

    @Test
    void startLoadsTemplatesSkipsNullItemsAndRegistersListener() {
        this.settings.itemTemplates = Arrays.asList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12),
            new StatsItemTemplate("&cMissing", "<deaths>", "MISSING", 13),
            new StatsItemTemplate("&cDeaths: &7", "<deaths>", "DEATHS", 14));
        this.service.start();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);

        TestStatsPlayer player = new TestStatsPlayer("Player");
        this.stubUserdata(player.asPlayer(), 7, 3, 450);
        this.service.openStatsInventory(player.asPlayer(), player.asPlayer());

        assertEquals(Arrays.asList("&aKills: &77", "&cDeaths: &73", "&aKills: &77", "&cDeaths: &73"),
            this.items.namedItems);
    }

    @Test
    void stopClearsStateAndUnregistersOnlyOnce() {
        this.settings.itemTemplates = Collections.singletonList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12));
        this.service.start();
        TestStatsPlayer player = new TestStatsPlayer("Player");
        this.stubUserdata(player.asPlayer(), 1, 0, 0);
        this.service.openStatsInventory(player.asPlayer(), player.asPlayer());
        Inventory inventory = this.inventories.nextInventory;
        InventoryClickEvent click = clickEvent(inventory, player.asPlayer());
        this.service.onInventoryClick(click);
        assertTrue(click.isCancelled());

        this.service.stop();

        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
        InventoryClickEvent afterStop = clickEvent(inventory, player.asPlayer());
        this.service.onInventoryClick(afterStop);
        assertFalse(afterStop.isCancelled());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());
        this.settings.itemTemplates = Collections.emptyList();
        this.service.start();
        this.service.stop();
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void startTemplateFailureDoesNotRegisterListenerAndStopIsSafe() {
        this.settings.templatesFailure = new IllegalStateException("templates failed");

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void startItemParseFailurePropagatesWithoutListener() {
        this.items.parseFailure = new IllegalStateException("parse failed");
        this.settings.itemTemplates = Collections.singletonList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12));

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void startListenerFailureDoesNotMarkRegistered() {
        this.listeners.failOnRegisterCall = 0;

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void openStatsInventorySelfCreatesInventoryUpdatesAllReplacementsAndOpensTwiceUpdated() {
        this.settings.inventoryName = "&cStats &7- &6<player>";
        this.settings.inventorySize = 45;
        this.settings.itemTemplates = Arrays.asList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12),
            new StatsItemTemplate("&cDeaths: &7", "<deaths>", "DEATHS", 13),
            new StatsItemTemplate("&6Balance: &7$", "<balance>", "BALANCE", 14),
            new StatsItemTemplate("&bDiamonds: &c", "<diamonds>", "DIAMOND", 15),
            new StatsItemTemplate("&2Emeralds: &c", "<emeralds>", "EMERALD", 16),
            new StatsItemTemplate("&6Gold: &c", "<gold>", "DEATHS", 17),
            new StatsItemTemplate("&7Iron: &c", "<iron>", "DEATHS", 18),
            new StatsItemTemplate("&9Lapis: &c", "<lapis>", "DEATHS", 19),
            new StatsItemTemplate("&4Redstone: &c", "<redstone>", "DEATHS", 20),
            new StatsItemTemplate("&8Coal: &c", "<coal>", "DEATHS", 21),
            new StatsItemTemplate("&dUnknown: &7", "<unknown>", "UNKNOWN", 22));
        this.service.start();
        TestStatsPlayer player = new TestStatsPlayer("Player")
            .mined(Material.DIAMOND_ORE, 4)
            .mined(Material.EMERALD_ORE, 5)
            .mined(Material.GOLD_ORE, 6)
            .mined(Material.IRON_ORE, 7)
            .mined(Material.LAPIS_ORE, 8)
            .mined(Material.REDSTONE_ORE, 9)
            .mined(Material.COAL_ORE, 10);
        this.stubUserdata(player.asPlayer(), 7, 3, 450);

        this.service.openStatsInventory(player.asPlayer(), player.asPlayer());

        assertEquals(1, this.inventories.created.size());
        assertEquals(Collections.singletonList(45), this.inventories.sizes);
        assertEquals(Collections.singletonList("&cStats &7- &6Player"), this.inventories.titles);
        Inventory inventory = this.inventories.nextInventory;
        assertEquals(Collections.singletonList(inventory), player.openedInventories());
        assertEquals(20, this.items.namedItems.size());
        assertEquals("&aKills: &77", this.items.namedItems.get(0));
        assertEquals("&cDeaths: &73", this.items.namedItems.get(1));
        assertEquals("&6Balance: &7$450", this.items.namedItems.get(2));
        assertEquals("&bDiamonds: &c4", this.items.namedItems.get(3));
        assertEquals("&2Emeralds: &c5", this.items.namedItems.get(4));
        assertEquals("&6Gold: &c6", this.items.namedItems.get(5));
        assertEquals("&7Iron: &c7", this.items.namedItems.get(6));
        assertEquals("&9Lapis: &c8", this.items.namedItems.get(7));
        assertEquals("&4Redstone: &c9", this.items.namedItems.get(8));
        assertEquals("&8Coal: &c10", this.items.namedItems.get(9));
        assertEquals("&aKills: &77", this.items.namedItems.get(10));
        verify(inventory, times(2)).setItem(12, this.killsBase);
        verify(inventory, times(2)).setItem(13, this.deathsBase);
        verify(inventory, times(2)).setItem(14, this.balanceBase);
        verify(inventory, times(2)).setItem(15, this.diamondBase);
        verify(inventory, times(2)).setItem(16, this.emeraldBase);
        verify(inventory, times(2)).setItem(22, this.unknownBase);
    }

    @Test
    void openStatsInventoryOtherPlayerCachesTargetAndReusesInventoryAfterClose() {
        this.settings.itemTemplates = Collections.singletonList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12));
        this.service.start();
        TestStatsPlayer sender = new TestStatsPlayer("Sender");
        TestStatsPlayer target = new TestStatsPlayer("Target");
        this.stubUserdata(target.asPlayer(), 9, 2, 100);

        this.service.openStatsInventory(sender.asPlayer(), target.asPlayer());

        assertEquals(Collections.singletonList("&cStats &7- &6Target"), this.inventories.titles);
        assertEquals(Collections.singletonList(this.inventories.nextInventory), sender.openedInventories());
        assertTrue(target.openedInventories().isEmpty());
        Inventory inventory = this.inventories.nextInventory;

        InventoryClickEvent senderClick = clickEvent(inventory, sender.asPlayer());
        this.service.onInventoryClick(senderClick);
        assertTrue(senderClick.isCancelled());
        InventoryClickEvent targetClick = clickEvent(inventory, target.asPlayer());
        this.service.onInventoryClick(targetClick);
        assertFalse(targetClick.isCancelled());

        this.service.onInventoryClose(closeEvent(inventory, sender.asPlayer()));
        InventoryClickEvent afterClose = clickEvent(inventory, sender.asPlayer());
        this.service.onInventoryClick(afterClose);
        assertFalse(afterClose.isCancelled());

        this.service.openStatsInventory(sender.asPlayer(), target.asPlayer());
        assertEquals(1, this.inventories.created.size());
        assertEquals(2, sender.openedInventories().size());

        this.service.onPlayerQuit(new PlayerQuitEvent(target.asPlayer(), "quit"));
        this.service.openStatsInventory(sender.asPlayer(), target.asPlayer());
        assertEquals(2, this.inventories.created.size());
    }

    @Test
    void openStatsInventoryClickEventWhoClickedUsesViewPlayer() {
        this.settings.itemTemplates = Collections.singletonList(
            new StatsItemTemplate("&aKills: &7", "<kills>", "KILLS", 12));
        this.service.start();
        TestStatsPlayer viewer = new TestStatsPlayer("Viewer");
        TestStatsPlayer other = new TestStatsPlayer("Other");
        this.stubUserdata(viewer.asPlayer(), 1, 0, 0);
        this.service.openStatsInventory(viewer.asPlayer(), viewer.asPlayer());

        InventoryClickEvent otherClick = clickEvent(this.inventories.nextInventory, other.asPlayer());
        this.service.onInventoryClick(otherClick);
        assertFalse(otherClick.isCancelled());
    }

    @Test
    void blockBreakDecrementsMinedStatisticOnlyForSurvivalSilkTouchOre() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.service.start();
            TestStatsPlayer player = new TestStatsPlayer("Player");
            ItemStack silk = mock(ItemStack.class);
            when(silk.containsEnchantment(Enchantment.SILK_TOUCH)).thenReturn(true);
            ItemStack normal = mock(ItemStack.class);
            when(normal.containsEnchantment(Enchantment.SILK_TOUCH)).thenReturn(false);
            Block diamond = mock(Block.class);
            when(diamond.getType()).thenReturn(Material.DIAMOND_ORE);
            Block stone = mock(Block.class);
            when(stone.getType()).thenReturn(Material.STONE);

            player.itemInHand(normal);
            this.service.onBlockBreak(new BlockBreakEvent(diamond, player.asPlayer()));
            assertTrue(this.statistics.materials.isEmpty());

            player.itemInHand(silk).gameMode(GameMode.CREATIVE);
            this.service.onBlockBreak(new BlockBreakEvent(diamond, player.asPlayer()));
            assertTrue(this.statistics.materials.isEmpty());

            player.gameMode(GameMode.SURVIVAL);
            this.service.onBlockBreak(new BlockBreakEvent(stone, player.asPlayer()));
            assertTrue(this.statistics.materials.isEmpty());

            this.service.onBlockBreak(new BlockBreakEvent(diamond, player.asPlayer()));
            assertEquals(Collections.singletonList(player.asPlayer()), this.statistics.players);
            assertEquals(Collections.singletonList(Material.DIAMOND_ORE), this.statistics.materials);
        }
    }

    @Test
    void blockBreakWithoutItemThrowsSameNullPointerAsLegacy() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.service.start();
            TestStatsPlayer player = new TestStatsPlayer("Player");
            Block diamond = mock(Block.class);
            when(diamond.getType()).thenReturn(Material.DIAMOND_ORE);

            assertThrows(NullPointerException.class,
                () -> this.service.onBlockBreak(new BlockBreakEvent(diamond, player.asPlayer())));
        }
    }

    private static InventoryView view(Inventory inventory, Player player) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(mock(Inventory.class));
        when(view.getPlayer()).thenReturn(player);
        when(view.getItem(anyInt())).thenAnswer(invocation -> inventory.getItem(invocation.getArgument(0)));
        return view;
    }

    private static InventoryClickEvent clickEvent(Inventory inventory, Player player) {
        return new InventoryClickEvent(view(inventory, player), InventoryType.SlotType.CONTAINER, 0, false, false);
    }

    private static InventoryCloseEvent closeEvent(Inventory inventory, Player player) {
        return new InventoryCloseEvent(view(inventory, player));
    }
}
