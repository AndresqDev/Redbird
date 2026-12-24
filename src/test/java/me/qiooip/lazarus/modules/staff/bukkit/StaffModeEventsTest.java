package me.qiooip.lazarus.modules.staff.bukkit;

import me.qiooip.lazarus.modules.staff.api.StaffItemConfig;
import me.qiooip.lazarus.modules.staff.support.FakeStaffAttackers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffCapzones;
import me.qiooip.lazarus.modules.staff.support.FakeStaffEvents;
import me.qiooip.lazarus.modules.staff.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staff.support.FakeStaffPlayers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffScheduler;
import me.qiooip.lazarus.modules.staff.support.FakeStaffSettings;
import me.qiooip.lazarus.modules.staff.support.FakeStaffTabRelations;
import me.qiooip.lazarus.modules.staff.support.FakeStaffTargetStats;
import me.qiooip.lazarus.modules.staff.support.FakeVanishApi;
import me.qiooip.lazarus.modules.staff.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.staff.support.TestBukkitServer;
import me.qiooip.lazarus.modules.staff.support.TestInventories;
import me.qiooip.lazarus.modules.staff.support.TestStaffPlayer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StaffModeEventsTest {

    private TestBukkitServer server;
    private World world;
    private FakeStaffMessages messages;
    private FakeStaffPlayers players;
    private FakeStaffAttackers attackers;
    private FakeStaffScheduler scheduler;
    private StaffModeService service;
    private ItemStack vanishOn;
    private ItemStack vanishOff;
    private ItemStack inspect;
    private ItemStack randomTeleport;
    private TestStaffPlayer player;
    private TestStaffPlayer target;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        FakeStaffSettings settings = new FakeStaffSettings();
        this.messages = new FakeStaffMessages();
        this.players = new FakeStaffPlayers();
        this.attackers = new FakeStaffAttackers();
        FakeVanishApi vanishApi = new FakeVanishApi();
        this.scheduler = new FakeStaffScheduler();
        this.vanishOn = item(Material.WOOL, 14, "Vanish");
        this.vanishOff = item(Material.WOOL, 8, "Unvanish");
        this.inspect = item(Material.CHEST, 0, "Inspect");
        this.randomTeleport = item(Material.COMPASS, 0, "Random");
        settings
            .addItem(new StaffItemConfig(6, "vanish", "VANISH_ON", "VANISH_OFF", this.vanishOn))
            .addItem(new StaffItemConfig(6, "vanish", "VANISH_OFF", "VANISH_ON", this.vanishOff))
            .addItem(new StaffItemConfig(1, "invinspect <player>", "INV_INSPECT", null, this.inspect))
            .addItem(new StaffItemConfig(8, "randomteleport", "RANDOM_TELEPORT", null, this.randomTeleport));
        this.service = new StaffModeService(settings, this.messages, this.players, vanishApi,
            new FakeStaffCapzones(), new FakeStaffTabRelations(), new FakeStaffTargetStats(), this.attackers,
            new FakeStaffEvents(), this.scheduler, new RecordingListenerRegistrar());
        this.player = new TestStaffPlayer("Admin", this.world).permission("lazarus.staffmode");
        this.target = new TestStaffPlayer("Target", this.world);
        this.players.add(this.player);
        this.players.add(this.target);
        this.service.start();
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private static ItemStack item(Material material, int durability, String name) {
        ItemStack item = new ItemStack(material, 1, (short) durability);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    private void enterStaffMode(TestStaffPlayer staffPlayer) {
        this.service.toggleStaffMode(staffPlayer.asPlayer());
        staffPlayer.clearMessages();
    }

    @Test
    void blockBreakCancelsAndDeniesOnlyForStaffModePlayers() {
        this.enterStaffMode(this.player);
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.STONE);
        BlockBreakEvent staffEvent = new BlockBreakEvent(block, this.player.asPlayer());

        this.service.onBlockBreak(staffEvent);

        assertTrue(staffEvent.isCancelled());
        assertEquals(Collections.singletonList("PSTAFF_MODE_BREAK_DENY"), this.player.messages());

        this.target.clearMessages();
        BlockBreakEvent normalEvent = new BlockBreakEvent(block, this.target.asPlayer());
        this.service.onBlockBreak(normalEvent);

        assertFalse(normalEvent.isCancelled());
        assertTrue(this.target.messages().isEmpty());
    }

    @Test
    void blockPlaceCancelsDeniesAndClosesInventoryOnlyForSigns() {
        this.enterStaffMode(this.player);
        Block stoneBlock = mock(Block.class);
        when(stoneBlock.getType()).thenReturn(Material.STONE);
        BlockPlaceEvent stone = placeEvent(stoneBlock, this.player);

        this.service.onBlockPlace(stone);

        assertTrue(stone.isCancelled());
        assertEquals(Collections.singletonList("PSTAFF_MODE_PLACE_DENY"), this.player.messages());
        assertEquals(0, this.player.closeInventoryCalls());

        Block signBlock = mock(Block.class);
        when(signBlock.getType()).thenReturn(Material.SIGN_POST);
        BlockPlaceEvent sign = placeEvent(signBlock, this.player);

        this.service.onBlockPlace(sign);

        assertTrue(sign.isCancelled());
        assertEquals(1, this.player.closeInventoryCalls());

        Block wallSignBlock = mock(Block.class);
        when(wallSignBlock.getType()).thenReturn(Material.WALL_SIGN);
        BlockPlaceEvent wallSign = placeEvent(wallSignBlock, this.player);
        this.service.onBlockPlace(wallSign);
        assertEquals(2, this.player.closeInventoryCalls());

        BlockPlaceEvent normal = placeEvent(stoneBlock, this.target);
        this.service.onBlockPlace(normal);
        assertFalse(normal.isCancelled());
    }

    private static BlockPlaceEvent placeEvent(Block block, TestStaffPlayer player) {
        return new BlockPlaceEvent(block, mock(BlockState.class), mock(Block.class),
            new ItemStack(Material.STONE), player.asPlayer(), true);
    }

    @Test
    void pickupAndDropCancelOnlyForStaffModePlayers() {
        this.enterStaffMode(this.player);
        Item item = mock(Item.class);
        PlayerPickupItemEvent pickup = new PlayerPickupItemEvent(this.player.asPlayer(), item, 0);
        this.service.onPlayerPickupItem(pickup);
        assertTrue(pickup.isCancelled());

        PlayerDropItemEvent drop = new PlayerDropItemEvent(this.player.asPlayer(), item);
        this.service.onPlayerDropItem(drop);
        assertTrue(drop.isCancelled());

        PlayerPickupItemEvent normalPickup = new PlayerPickupItemEvent(this.target.asPlayer(), item, 0);
        this.service.onPlayerPickupItem(normalPickup);
        assertFalse(normalPickup.isCancelled());

        PlayerDropItemEvent normalDrop = new PlayerDropItemEvent(this.target.asPlayer(), item);
        this.service.onPlayerDropItem(normalDrop);
        assertFalse(normalDrop.isCancelled());
    }

    @Test
    void deathClearsDropsOnlyForStaffModePlayers() {
        this.enterStaffMode(this.player);
        List<ItemStack> staffDrops = new ArrayList<>(Collections.singletonList(this.vanishOn));
        PlayerDeathEvent staffDeath = new PlayerDeathEvent(this.player.asPlayer(), staffDrops, 0, "");

        this.service.onPlayerDeath(staffDeath);

        assertTrue(staffDeath.getDrops().isEmpty());

        List<ItemStack> normalDrops = new ArrayList<>(Collections.singletonList(this.vanishOn));
        PlayerDeathEvent normalDeath = new PlayerDeathEvent(this.target.asPlayer(), normalDrops, 0, "");

        this.service.onPlayerDeath(normalDeath);

        assertEquals(1, normalDeath.getDrops().size());
    }

    @Test
    void entityDamageCancelsForStaffModePlayerAndProjectileShooter() {
        this.enterStaffMode(this.player);
        this.attackers.map(this.player.asPlayer(), this.player.asPlayer());
        EntityDamageByEntityEvent direct = new EntityDamageByEntityEvent(this.player.asPlayer(),
            this.target.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);

        this.service.onEntityDamageByEntity(direct);

        assertTrue(direct.isCancelled());
        assertEquals(Collections.singletonList("PSTAFF_MODE_DAMAGE_DENY"), this.player.messages());

        Entity projectile = mock(Entity.class);
        this.attackers.map(projectile, this.player.asPlayer());
        EntityDamageByEntityEvent ranged = new EntityDamageByEntityEvent(projectile,
            this.target.asPlayer(), EntityDamageEvent.DamageCause.PROJECTILE, 1.0D);
        this.service.onEntityDamageByEntity(ranged);
        assertTrue(ranged.isCancelled());

        this.attackers.map(this.target.asPlayer(), this.target.asPlayer());
        EntityDamageByEntityEvent normal = new EntityDamageByEntityEvent(this.target.asPlayer(),
            this.player.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(normal);
        assertFalse(normal.isCancelled());

        Entity nonPlayer = mock(Entity.class);
        this.attackers.map(this.player.asPlayer(), this.player.asPlayer());
        EntityDamageByEntityEvent notPlayerTarget = new EntityDamageByEntityEvent(this.player.asPlayer(),
            nonPlayer, EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(notPlayerTarget);
        assertFalse(notPlayerTarget.isCancelled());

        Entity nonPlayerAttacker = mock(Entity.class);
        EntityDamageByEntityEvent noAttacker = new EntityDamageByEntityEvent(nonPlayerAttacker,
            this.target.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(noAttacker);
        assertFalse(noAttacker.isCancelled());
    }

    @Test
    void inventoryClickCancelsForStaffModePlayersAndCloseButtonSchedulesClose() {
        this.enterStaffMode(this.player);
        Inventory some = TestInventories.create(9, "Some");
        InventoryClickEvent staffClick = clickEvent(view(some, this.player), 0);
        this.service.onInventoryClick(staffClick);
        assertTrue(staffClick.isCancelled());

        InventoryClickEvent normalClick = clickEvent(view(some, this.target), 0);
        this.service.onInventoryClick(normalClick);
        assertFalse(normalClick.isCancelled());

        Inventory preview = this.service.previewInventory(this.target.asPlayer());
        InventoryView previewView = view(preview, this.player);
        InventoryClickEvent emptySlot = clickEvent(previewView, 0);
        this.service.onPreviewInventoryClick(emptySlot);
        assertTrue(emptySlot.isCancelled());
        assertTrue(this.scheduler.syncTasks.isEmpty());

        InventoryClickEvent placeholder = clickEvent(previewView, 36);
        this.service.onPreviewInventoryClick(placeholder);
        assertTrue(placeholder.isCancelled());
        assertTrue(this.scheduler.syncTasks.isEmpty());

        InventoryClickEvent closeButton = clickEvent(previewView, 53);
        this.service.onPreviewInventoryClick(closeButton);
        assertTrue(closeButton.isCancelled());
        assertEquals(1, this.scheduler.syncTasks.size());
        this.scheduler.runAll();
        assertEquals(1, this.player.closeInventoryCalls());

        InventoryClickEvent otherInventory = clickEvent(view(some, this.target), 0);
        this.service.onPreviewInventoryClick(otherInventory);
        assertFalse(otherInventory.isCancelled());
    }

    @Test
    void playerInteractFiresCommandsReplacementAndSkipsEntityOnlyCommands() {
        this.enterStaffMode(this.player);
        PlayerInteractEvent vanishClick = new PlayerInteractEvent(this.player.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.vanishOn, null, null);

        this.service.onPlayerInteract(vanishClick);

        assertEquals(Collections.singletonList("/vanish"), this.player.chats());
        assertEquals(this.vanishOff, this.player.contents()[6]);

        PlayerInteractEvent entityCommandOnAir = new PlayerInteractEvent(this.player.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.inspect, null, null);
        this.service.onPlayerInteract(entityCommandOnAir);
        assertEquals(Collections.singletonList("/vanish"), this.player.chats());

        PlayerInteractEvent randomClick = new PlayerInteractEvent(this.player.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.randomTeleport, null, null);
        this.service.onPlayerInteract(randomClick);
        assertEquals(Arrays.asList("/vanish", "/randomteleport"), this.player.chats());

        PlayerInteractEvent leftClick = new PlayerInteractEvent(this.player.asPlayer(),
            Action.LEFT_CLICK_AIR, this.randomTeleport, null, null);
        this.service.onPlayerInteract(leftClick);
        assertEquals(Arrays.asList("/vanish", "/randomteleport"), this.player.chats());

        this.target.clearMessages();
        this.target.chats().clear();
        PlayerInteractEvent notStaff = new PlayerInteractEvent(this.target.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.randomTeleport, null, null);
        this.service.onPlayerInteract(notStaff);
        assertTrue(this.target.chats().isEmpty());

        TestStaffPlayer noPermission = new TestStaffPlayer("NoPerm", this.world);
        this.players.add(noPermission);
        this.enterStaffMode(noPermission);
        PlayerInteractEvent denied = new PlayerInteractEvent(noPermission.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.randomTeleport, null, null);
        this.service.onPlayerInteract(denied);
        assertTrue(noPermission.chats().isEmpty());
    }

    @Test
    void playerInteractEntityFiresEntityCommandsWithTargetAndReplacement() {
        this.enterStaffMode(this.player);
        this.player.itemInHand(this.inspect);
        PlayerInteractEntityEvent inspectEvent = new PlayerInteractEntityEvent(this.player.asPlayer(),
            this.target.asPlayer());

        this.service.onPlayerInteractEntity(inspectEvent);

        assertEquals(Collections.singletonList("/invinspect Target"), this.player.chats());

        this.player.chats().clear();
        this.player.itemInHand(this.randomTeleport);
        PlayerInteractEntityEvent randomEvent = new PlayerInteractEntityEvent(this.player.asPlayer(),
            this.target.asPlayer());
        this.service.onPlayerInteractEntity(randomEvent);
        assertTrue(this.player.chats().isEmpty());

        this.player.itemInHand(this.inspect);
        PlayerInteractEntityEvent nonPlayer = new PlayerInteractEntityEvent(this.player.asPlayer(),
            mock(Entity.class));
        this.service.onPlayerInteractEntity(nonPlayer);
        assertTrue(this.player.chats().isEmpty());

        this.target.chats().clear();
        this.target.itemInHand(this.inspect);
        PlayerInteractEntityEvent notStaff = new PlayerInteractEntityEvent(this.target.asPlayer(),
            this.player.asPlayer());
        this.service.onPlayerInteractEntity(notStaff);
        assertTrue(this.target.chats().isEmpty());
    }

    private static InventoryView view(Inventory inventory, TestStaffPlayer player) {
        InventoryView view = mock(InventoryView.class);
        Inventory bottom = TestInventories.create(36, "Player");
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(bottom);
        when(view.getPlayer()).thenReturn(player.asPlayer());
        when(view.getItem(anyInt())).thenAnswer(invocation -> inventory.getItem(invocation.getArgument(0)));
        return view;
    }

    private static InventoryClickEvent clickEvent(InventoryView view, int slot) {
        return new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER, slot, false, false);
    }
}
