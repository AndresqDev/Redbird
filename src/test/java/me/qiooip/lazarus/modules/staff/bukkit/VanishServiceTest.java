package me.qiooip.lazarus.modules.staff.bukkit;

import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staff.support.FakeStaffCapzones;
import me.qiooip.lazarus.modules.staff.support.FakeStaffClickableBlocks;
import me.qiooip.lazarus.modules.staff.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staff.support.FakeStaffPlayers;
import me.qiooip.lazarus.modules.staff.support.FakeStaffSettings;
import me.qiooip.lazarus.modules.staff.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.staff.support.TestBukkitServer;
import me.qiooip.lazarus.modules.staff.support.TestInventories;
import me.qiooip.lazarus.modules.staff.support.TestStaffPlayer;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VanishServiceTest {

    private TestBukkitServer server;
    private World world;
    private FakeStaffSettings settings;
    private FakeStaffMessages messages;
    private FakeStaffPlayers players;
    private FakeStaffBroadcasts broadcasts;
    private FakeStaffCapzones capzones;
    private FakeStaffClickableBlocks clickable;
    private RecordingListenerRegistrar listeners;
    private VanishService service;
    private TestStaffPlayer alice;
    private TestStaffPlayer bob;
    private TestStaffPlayer outsider;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.settings = new FakeStaffSettings();
        this.messages = new FakeStaffMessages();
        this.players = new FakeStaffPlayers();
        this.broadcasts = new FakeStaffBroadcasts();
        this.capzones = new FakeStaffCapzones();
        this.clickable = new FakeStaffClickableBlocks();
        this.listeners = new RecordingListenerRegistrar();
        this.service = new VanishService(this.settings, this.messages, this.players, this.broadcasts,
            this.capzones, this.clickable, this.listeners);
        this.alice = new TestStaffPlayer("Alice", this.world).permission("lazarus.vanish");
        this.bob = new TestStaffPlayer("Bob", this.world).permission("lazarus.vanish");
        this.outsider = new TestStaffPlayer("Outsider", this.world);
        this.players.add(this.alice);
        this.players.add(this.bob);
        this.players.add(this.outsider);
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private void start() {
        this.service.start();
    }

    private void vanish(TestStaffPlayer player) {
        this.service.toggleVanish(player.asPlayer());
        this.broadcasts.sent.clear();
        this.capzones.toggles.clear();
        player.clearMessages();
    }

    @Test
    void startRegistersListener() {
        this.start();

        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));
    }

    @Test
    void toggleVanishHidesFromPlayersWithoutPermissionAndBroadcastsWithoutPlayer() {
        this.start();

        this.service.toggleVanish(this.alice.asPlayer());

        assertTrue(this.service.isVanished(this.alice.asPlayer()));
        assertTrue(this.service.isVanished(this.alice.getUniqueId()));
        assertEquals(1, this.service.vanishedAmount());
        assertEquals(Collections.singletonList(this.alice.getUniqueId()), this.service.getAllVanished());
        assertFalse(this.alice.collidesWithEntities());
        assertFalse(this.outsider.canSee(this.alice));
        assertTrue(this.bob.canSee(this.alice));
        assertEquals(1, this.broadcasts.sent.size());
        assertSame(this.alice.asPlayer(), this.broadcasts.sent.get(0).excluded);
        assertEquals("PVANISH_ON Alice", this.broadcasts.sent.get(0).message);
        assertEquals("lazarus.vanish", this.broadcasts.sent.get(0).permission);
        assertEquals(Collections.singletonList("PVANISH_ENABLED"), this.alice.messages());
        assertEquals(1, this.capzones.toggles.size());
        assertFalse(this.capzones.toggles.get(0).join);

        this.broadcasts.sent.clear();
        this.capzones.toggles.clear();
        this.alice.clearMessages();

        this.service.toggleVanish(this.alice.asPlayer());

        assertFalse(this.service.isVanished(this.alice.asPlayer()));
        assertEquals(0, this.service.vanishedAmount());
        assertTrue(this.alice.collidesWithEntities());
        assertTrue(this.outsider.canSee(this.alice));
        assertEquals(1, this.broadcasts.sent.size());
        assertSame(this.alice.asPlayer(), this.broadcasts.sent.get(0).excluded);
        assertEquals("PVANISH_OFF Alice", this.broadcasts.sent.get(0).message);
        assertEquals(Collections.singletonList("PVANISH_DISABLED"), this.alice.messages());
        assertEquals(1, this.capzones.toggles.size());
        assertTrue(this.capzones.toggles.get(0).join);
    }

    @Test
    void onJoinNonStaffHidesVanishedPlayers() {
        this.start();
        this.service.toggleVanish(this.alice.asPlayer());
        this.broadcasts.sent.clear();
        TestStaffPlayer joining = new TestStaffPlayer("Joining", this.world);
        this.players.add(joining);

        this.service.onPlayerJoin(new PlayerJoinEvent(joining.asPlayer(), ""));

        assertFalse(joining.canSee(this.alice));
        assertFalse(this.service.isVanished(joining.asPlayer()));
        assertTrue(this.broadcasts.sent.isEmpty());
        assertTrue(joining.messages().isEmpty());
    }

    @Test
    void onJoinVanishRequiresEnabledConfigAndBothPermissions() {
        this.settings.vanishOnJoinEnabled = true;
        TestStaffPlayer eligible = new TestStaffPlayer("Eligible", this.world)
            .permission("lazarus.vanish").permission("lazarus.vanish.onjoin");
        TestStaffPlayer noOnJoin = new TestStaffPlayer("NoOnJoin", this.world)
            .permission("lazarus.vanish");
        TestStaffPlayer noVanish = new TestStaffPlayer("NoVanish", this.world)
            .permission("lazarus.vanish.onjoin");
        this.players.add(eligible);
        this.players.add(noOnJoin);
        this.players.add(noVanish);
        this.start();

        this.service.onPlayerJoin(new PlayerJoinEvent(eligible.asPlayer(), ""));

        assertTrue(this.service.isVanished(eligible.asPlayer()));
        assertFalse(eligible.collidesWithEntities());
        assertFalse(this.outsider.canSee(eligible));
        assertTrue(eligible.messages().isEmpty());
        assertEquals(1, this.broadcasts.sent.size());
        assertSame(null, this.broadcasts.sent.get(0).excluded);
        assertEquals("PJOIN_VANISHED Eligible", this.broadcasts.sent.get(0).message);
        assertEquals("lazarus.vanish", this.broadcasts.sent.get(0).permission);
        assertTrue(this.capzones.toggles.isEmpty());

        this.service.onPlayerJoin(new PlayerJoinEvent(noOnJoin.asPlayer(), ""));
        this.service.onPlayerJoin(new PlayerJoinEvent(noVanish.asPlayer(), ""));
        assertFalse(this.service.isVanished(noOnJoin.asPlayer()));
        assertFalse(this.service.isVanished(noVanish.asPlayer()));
        assertEquals(1, this.broadcasts.sent.size());
    }

    @Test
    void onJoinVanishDisabledByConfigDoesNothing() {
        this.settings.vanishOnJoinEnabled = false;
        TestStaffPlayer eligible = new TestStaffPlayer("Eligible", this.world)
            .permission("lazarus.vanish").permission("lazarus.vanish.onjoin");
        this.players.add(eligible);
        this.start();

        this.service.onPlayerJoin(new PlayerJoinEvent(eligible.asPlayer(), ""));

        assertFalse(this.service.isVanished(eligible.asPlayer()));
        assertTrue(this.broadcasts.sent.isEmpty());
    }

    @Test
    void quitRemovesVanishAndShowsHiddenPlayersWithoutBroadcast() {
        this.start();
        this.vanish(this.alice);

        this.service.onPlayerQuit(new PlayerQuitEvent(this.alice.asPlayer(), ""));

        assertFalse(this.service.isVanished(this.alice.asPlayer()));
        assertTrue(this.alice.collidesWithEntities());
        assertTrue(this.outsider.canSee(this.alice));
        assertTrue(this.broadcasts.sent.isEmpty());
        assertTrue(this.alice.messages().isEmpty());

        this.service.onPlayerQuit(new PlayerQuitEvent(this.bob.asPlayer(), ""));
        assertTrue(this.broadcasts.sent.isEmpty());
    }

    @Test
    void hideStaffHidesAndShowsOnlyCurrentlyVanishedPlayers() {
        this.start();
        this.vanish(this.alice);

        this.service.toggleHideStaff(this.outsider.asPlayer());

        assertFalse(this.outsider.canSee(this.alice));
        assertTrue(this.outsider.canSee(this.bob));
        assertEquals(Collections.singletonList("PHIDE_STAFF_HIDDEN"), this.outsider.messages());
        this.outsider.clearMessages();

        this.service.toggleHideStaff(this.outsider.asPlayer());

        assertTrue(this.outsider.canSee(this.alice));
        assertEquals(Collections.singletonList("PHIDE_STAFF_SHOWN"), this.outsider.messages());
    }

    @Test
    void vanishBuildToggleMessagesAndBypassesVanishBlockRestrictions() {
        this.start();
        this.vanish(this.alice);
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.STONE);

        BlockBreakEvent blockedBreak = new BlockBreakEvent(block, this.alice.asPlayer());
        this.service.onBlockBreak(blockedBreak);
        assertTrue(blockedBreak.isCancelled());
        assertEquals(Collections.singletonList("PVANISH_BREAK_DENY"), this.alice.messages());

        this.alice.clearMessages();
        this.service.toggleVanishBuild(this.alice.asPlayer());
        assertEquals(Collections.singletonList("PVANISH_BUILD_ENABLED"), this.alice.messages());

        this.alice.clearMessages();
        BlockBreakEvent allowedBreak = new BlockBreakEvent(block, this.alice.asPlayer());
        this.service.onBlockBreak(allowedBreak);
        assertFalse(allowedBreak.isCancelled());
        assertTrue(this.alice.messages().isEmpty());

        BlockPlaceEvent allowedPlace = mock(BlockPlaceEvent.class);
        when(allowedPlace.getPlayer()).thenReturn(this.alice.asPlayer());
        when(allowedPlace.getBlock()).thenReturn(block);
        this.service.onBlockPlace(allowedPlace);
        verify(allowedPlace, never()).setCancelled(true);

        this.service.toggleVanishBuild(this.alice.asPlayer());
        assertEquals(Collections.singletonList("PVANISH_BUILD_DISABLED"), this.alice.messages());
        BlockBreakEvent blockedAgain = new BlockBreakEvent(block, this.alice.asPlayer());
        this.service.onBlockBreak(blockedAgain);
        assertTrue(blockedAgain.isCancelled());
    }

    @Test
    void stopRestoresVanishedPlayersClearsStateAndUnregistersOnce() {
        this.start();
        this.service.toggleVanish(this.alice.asPlayer());
        this.service.toggleHideStaff(this.outsider.asPlayer());
        this.service.toggleVanishBuild(this.alice.asPlayer());

        this.service.stop();

        assertFalse(this.service.isVanished(this.alice.asPlayer()));
        assertTrue(this.alice.collidesWithEntities());
        assertTrue(this.outsider.canSee(this.alice));
        assertEquals(0, this.service.vanishedAmount());
        assertTrue(this.service.getAllVanished().isEmpty());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.service, this.listeners.unregistered.get(0));

        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void entityTargetAndDamageEventsCancelForVanishedPlayers() {
        this.start();
        this.vanish(this.alice);

        EntityTargetEvent targetEvent = mock(EntityTargetEvent.class);
        when(targetEvent.getTarget()).thenReturn(this.alice.asPlayer());
        this.service.onEntityTarget(targetEvent);
        verify(targetEvent).setCancelled(true);

        EntityTargetEvent nonPlayerTarget = mock(EntityTargetEvent.class);
        when(nonPlayerTarget.getTarget()).thenReturn(mock(Entity.class));
        this.service.onEntityTarget(nonPlayerTarget);
        verify(nonPlayerTarget, never()).setCancelled(true);

        EntityTargetEvent normalTarget = mock(EntityTargetEvent.class);
        when(normalTarget.getTarget()).thenReturn(this.bob.asPlayer());
        this.service.onEntityTarget(normalTarget);
        verify(normalTarget, never()).setCancelled(true);

        EntityDamageEvent damageEvent = new EntityDamageEvent(this.alice.asPlayer(),
            EntityDamageEvent.DamageCause.FALL, 2.0D);
        this.service.onEntityDamage(damageEvent);
        assertTrue(damageEvent.isCancelled());

        EntityDamageEvent normalDamage = new EntityDamageEvent(this.bob.asPlayer(),
            EntityDamageEvent.DamageCause.FALL, 2.0D);
        this.service.onEntityDamage(normalDamage);
        assertFalse(normalDamage.isCancelled());

        EntityDamageEvent nonPlayerDamage = new EntityDamageEvent(mock(Entity.class),
            EntityDamageEvent.DamageCause.FALL, 2.0D);
        this.service.onEntityDamage(nonPlayerDamage);
        assertFalse(nonPlayerDamage.isCancelled());
    }

    @Test
    void entityDamageByEntityCancelsForVanishedAttackerAndProjectileShooter() {
        this.start();
        this.vanish(this.alice);

        EntityDamageByEntityEvent direct = new EntityDamageByEntityEvent(this.alice.asPlayer(),
            this.bob.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(direct);
        assertTrue(direct.isCancelled());
        assertEquals(Collections.singletonList("PVANISH_DAMAGE_DENY"), this.alice.messages());

        Projectile projectile = mock(Projectile.class);
        when(projectile.getShooter()).thenReturn(this.alice.asPlayer());
        EntityDamageByEntityEvent ranged = new EntityDamageByEntityEvent(projectile,
            this.bob.asPlayer(), EntityDamageEvent.DamageCause.PROJECTILE, 1.0D);
        this.service.onEntityDamageByEntity(ranged);
        assertTrue(ranged.isCancelled());

        EntityDamageByEntityEvent normal = new EntityDamageByEntityEvent(this.bob.asPlayer(),
            this.alice.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(normal);
        assertFalse(normal.isCancelled());

        EntityDamageByEntityEvent nonPlayer = new EntityDamageByEntityEvent(mock(Entity.class),
            this.bob.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(nonPlayer);
        assertFalse(nonPlayer.isCancelled());
    }

    @Test
    void blockPlaceAndBucketEventsCancelWithVanishMessagesAndBucketsIgnoreBuildBypass() {
        this.start();
        this.vanish(this.alice);
        this.service.toggleVanishBuild(this.alice.asPlayer());

        BlockPlaceEvent place = mock(BlockPlaceEvent.class);
        Block sign = mock(Block.class);
        when(place.getPlayer()).thenReturn(this.alice.asPlayer());
        when(place.getBlock()).thenReturn(sign);
        when(sign.getType()).thenReturn(Material.SIGN_POST);
        this.service.onBlockPlace(place);
        verify(place, never()).setCancelled(true);

        PlayerBucketEmptyEvent empty = mock(PlayerBucketEmptyEvent.class);
        when(empty.getPlayer()).thenReturn(this.alice.asPlayer());
        this.service.onBlockPlace(empty);
        verify(empty).setCancelled(true);
        assertEquals("PVANISH_PLACE_DENY", this.alice.messages().get(this.alice.messages().size() - 1));

        PlayerBucketFillEvent fill = mock(PlayerBucketFillEvent.class);
        when(fill.getPlayer()).thenReturn(this.alice.asPlayer());
        this.service.onBlockBreak(fill);
        verify(fill).setCancelled(true);
        assertEquals("PVANISH_BREAK_DENY", this.alice.messages().get(this.alice.messages().size() - 1));
    }

    @Test
    void blockPlaceWithoutBuildBypassCancelsAndClosesInventoryForSigns() {
        this.start();
        this.vanish(this.alice);
        Block sign = mock(Block.class);
        when(sign.getType()).thenReturn(Material.WALL_SIGN);
        BlockPlaceEvent place = mock(BlockPlaceEvent.class);
        when(place.getPlayer()).thenReturn(this.alice.asPlayer());
        when(place.getBlock()).thenReturn(sign);

        this.service.onBlockPlace(place);

        verify(place).setCancelled(true);
        assertEquals("PVANISH_PLACE_DENY", this.alice.messages().get(0));
        assertEquals(1, this.alice.closeInventoryCalls());

        BlockPlaceEvent normal = mock(BlockPlaceEvent.class);
        when(normal.getPlayer()).thenReturn(this.outsider.asPlayer());
        this.service.onBlockPlace(normal);
        verify(normal, never()).setCancelled(true);
    }

    @Test
    void pickupAndDropEventsCancelForVanishedPlayersEvenWithBuildBypass() {
        this.start();
        this.vanish(this.alice);
        this.service.toggleVanishBuild(this.alice.asPlayer());

        PlayerPickupItemEvent pickup = mock(PlayerPickupItemEvent.class);
        when(pickup.getPlayer()).thenReturn(this.alice.asPlayer());
        this.service.onPlayerPickupItem(pickup);
        verify(pickup).setCancelled(true);

        PlayerDropItemEvent drop = mock(PlayerDropItemEvent.class);
        when(drop.getPlayer()).thenReturn(this.alice.asPlayer());
        this.service.onPlayerDropItem(drop);
        verify(drop).setCancelled(true);

        PlayerPickupItemEvent normalPickup = mock(PlayerPickupItemEvent.class);
        when(normalPickup.getPlayer()).thenReturn(this.bob.asPlayer());
        this.service.onPlayerPickupItem(normalPickup);
        verify(normalPickup, never()).setCancelled(true);

        PlayerDropItemEvent normalDrop = mock(PlayerDropItemEvent.class);
        when(normalDrop.getPlayer()).thenReturn(this.bob.asPlayer());
        this.service.onPlayerDropItem(normalDrop);
        verify(normalDrop, never()).setCancelled(true);
    }

    @Test
    void silentViewInventoryClicksAreCancelledForAnyone() {
        this.start();
        Inventory silent = TestInventories.create(27, "Silent View");
        InventoryClickEvent event = clickEvent(silent, this.outsider, 0);
        this.service.onInventoryClick(event);
        assertTrue(event.isCancelled());

        Inventory normal = TestInventories.create(27, "Chest");
        InventoryClickEvent normalEvent = clickEvent(normal, this.bob, 0);
        this.service.onInventoryClick(normalEvent);
        assertFalse(normalEvent.isCancelled());
    }

    @Test
    void vanishChestInteractionOpensSilentViewAndDeniesClickableBlocks() {
        this.start();
        this.vanish(this.alice);
        Inventory chestInventory = TestInventories.create(27, "Chest");
        ItemStack item = mock(ItemStack.class);
        chestInventory.setItem(0, item);
        Chest chest = mock(Chest.class);
        when(chest.getInventory()).thenReturn(chestInventory);
        Block chestBlock = mock(Block.class);
        when(chestBlock.getType()).thenReturn(Material.CHEST);
        when(chestBlock.getState()).thenReturn(chest);

        PlayerInteractEvent chestEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, null, chestBlock, BlockFace.UP);
        this.service.onPlayerInteract(chestEvent);

        assertTrue(chestEvent.isCancelled());
        assertEquals(1, this.alice.openedInventories().size());
        Inventory silent = this.alice.openedInventories().get(0);
        assertEquals("Silent View", silent.getName());
        assertEquals(27, silent.getSize());
        assertSame(item, silent.getItem(0));
        assertEquals(Collections.singletonList("VANISH_CHEST_MESSAGE"), this.alice.messages());

        this.alice.clearMessages();
        this.alice.sneaking(true);
        this.alice.openedInventories().clear();
        PlayerInteractEvent sneakingEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, null, chestBlock, BlockFace.UP);
        this.service.onPlayerInteract(sneakingEvent);
        assertFalse(sneakingEvent.isCancelled());
        assertTrue(this.alice.openedInventories().isEmpty());

        this.clickable.clickable.add(Material.STONE_BUTTON);
        Block button = mock(Block.class);
        when(button.getType()).thenReturn(Material.STONE_BUTTON);
        PlayerInteractEvent clickableEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, null, button, BlockFace.UP);
        this.service.onPlayerInteract(clickableEvent);
        assertTrue(clickableEvent.isCancelled());
        assertEquals(Collections.singletonList("PVANISH_INTERACT_DENY"), this.alice.messages());

        this.alice.clearMessages();
        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        PlayerInteractEvent stoneEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_BLOCK, null, stone, BlockFace.UP);
        this.service.onPlayerInteract(stoneEvent);
        assertFalse(stoneEvent.isCancelled());
        assertTrue(this.alice.messages().isEmpty());

        PlayerInteractEvent physical = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.PHYSICAL, null, stone, BlockFace.UP);
        this.service.onPlayerInteract(physical);
        assertTrue(physical.isCancelled());
    }

    @Test
    void projectileCancelHandlesInteractablesBowAndArrowDenyBranch() {
        this.start();
        this.vanish(this.alice);
        ItemStack pearl = new ItemStack(Material.ENDER_PEARL);
        this.alice.itemInHand(pearl);
        PlayerInteractEvent pearlEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_AIR, pearl, null, null);

        this.service.onProjectileCancel(pearlEvent);

        assertTrue(pearlEvent.isCancelled());
        assertEquals(1, this.alice.updateInventoryCalls());
        assertEquals(Collections.singletonList("PVANISH_INTERACT_DENY"), this.alice.messages());

        this.alice.clearMessages();
        this.alice.itemInHand(new ItemStack(Material.BOW));
        this.alice.contents(new ItemStack(Material.ARROW));
        PlayerInteractEvent bowEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.alice.itemInHand(), null, null);
        this.service.onProjectileCancel(bowEvent);
        assertTrue(bowEvent.isCancelled());

        this.alice.contents();
        PlayerInteractEvent bowWithoutArrow = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.alice.itemInHand(), null, null);
        this.service.onProjectileCancel(bowWithoutArrow);
        assertFalse(bowWithoutArrow.isCancelled());

        this.alice.itemInHand(new ItemStack(Material.DIAMOND));
        PlayerInteractEvent diamondEvent = new PlayerInteractEvent(this.alice.asPlayer(),
            Action.RIGHT_CLICK_AIR, this.alice.itemInHand(), null, null);
        this.service.onProjectileCancel(diamondEvent);
        assertFalse(diamondEvent.isCancelled());

        PlayerInteractEvent denied = spyEvent(this.alice, Action.RIGHT_CLICK_AIR, pearl);
        denied.setUseInteractedBlock(org.bukkit.event.Event.Result.DENY);
        denied.setUseItemInHand(org.bukkit.event.Event.Result.DENY);
        this.service.onProjectileCancel(denied);
        assertFalse(denied.isCancelled());
    }

    private static PlayerInteractEvent spyEvent(TestStaffPlayer player, Action action, ItemStack item) {
        return new PlayerInteractEvent(player.asPlayer(), action, item, null, null);
    }

    private static InventoryView view(Inventory inventory, TestStaffPlayer player) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(TestInventories.create(36, "Player"));
        when(view.getPlayer()).thenReturn(player.asPlayer());
        when(view.getItem(anyInt())).thenAnswer(invocation -> inventory.getItem(invocation.getArgument(0)));
        return view;
    }

    private static InventoryClickEvent clickEvent(Inventory inventory, TestStaffPlayer player, int slot) {
        return new InventoryClickEvent(view(inventory, player), InventoryType.SlotType.CONTAINER, slot, false, false);
    }
}
