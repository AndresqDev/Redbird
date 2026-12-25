package me.qiooip.lazarus.modules.freeze.bukkit;

import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.api.FreezeScope;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeAttackers;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeBroadcasts;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeEffects;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeEvents;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeMessages;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeScheduler;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeServer;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeSettings;
import me.qiooip.lazarus.modules.freeze.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.freeze.support.TestBukkitServer;
import me.qiooip.lazarus.modules.freeze.support.TestConsoleSender;
import me.qiooip.lazarus.modules.freeze.support.TestFreezePlayer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FreezeServiceTest {

    private FakeFreezeSettings settings;
    private FakeFreezeMessages messages;
    private FakeFreezeEvents events;
    private FakeFreezeBroadcasts broadcasts;
    private FakeFreezeServer server;
    private FakeFreezeScheduler scheduler;
    private FakeFreezeEffects effects;
    private FakeFreezeAttackers attackers;
    private FakeListenerRegistrar listeners;
    private FreezeService service;
    private TestConsoleSender console;
    private TestFreezePlayer target;

    @BeforeEach
    void setUp() {
        this.settings = new FakeFreezeSettings();
        this.messages = new FakeFreezeMessages();
        this.events = new FakeFreezeEvents();
        this.broadcasts = new FakeFreezeBroadcasts();
        this.server = new FakeFreezeServer();
        this.console = new TestConsoleSender();
        this.server.consoleSender = this.console;
        this.scheduler = new FakeFreezeScheduler();
        this.effects = new FakeFreezeEffects();
        this.attackers = new FakeFreezeAttackers();
        this.listeners = new FakeListenerRegistrar();
        this.service = new FreezeService(this.settings, this.messages, this.events, this.broadcasts, this.server,
            this.scheduler, this.effects, this.attackers, this.listeners);
        this.target = new TestFreezePlayer("Target");
        this.server.playersByUuid.put(this.target.getUniqueId(), this.target.asPlayer());
        this.server.playersByName.put("Target", this.target.asPlayer());
        this.server.onlinePlayers.add(this.target.asPlayer());
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private void start() {
        this.service.start();
    }

    private void freezeTarget() {
        this.start();
        this.service.toggleFreeze(this.console, this.target.asPlayer());
    }

    @Test
    void startRegistersListenerAndStopUnregistersAndClearsFrozenMap() {
        this.start();
        this.service.toggleFreeze(this.console, this.target.asPlayer());
        assertTrue(this.service.isFrozen(this.target.asPlayer()));

        this.service.stop();

        assertFalse(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(1, this.listeners.unregistered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        this.service = new FreezeService(this.settings, this.messages, this.events, this.broadcasts, this.server,
            this.scheduler, this.effects, this.attackers, this.listeners);
        try {
            this.service.start();
        } catch(IllegalStateException ignored) {
        }
        this.service.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void freezePlayerSchedulesTaskAppliesRestrictionsAndSendsStaffMessage() {
        this.start();
        this.service.toggleFreeze(this.console, this.target.asPlayer());

        assertEquals(1, this.events.freezeCalls.size());
        assertSame(this.console, this.events.freezeCalls.get(0).sender);
        assertSame(this.target.asPlayer(), this.events.freezeCalls.get(0).target);
        assertEquals(FreezeScope.PLAYER, this.events.freezeCalls.get(0).scope);
        assertTrue(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(1, this.scheduler.tasks.size());
        FakeFreezeScheduler.Scheduled task = this.scheduler.tasks.get(0);
        assertEquals(0L, task.delayTicks);
        assertEquals(200L, task.periodTicks);
        assertEquals(0.0F, this.target.walkSpeed());
        assertEquals(0, this.target.foodLevel());
        assertFalse(this.target.sprinting());
        assertFalse(this.target.allowFlight());
        assertFalse(this.target.flying());
        assertEquals(1, this.target.addedEffects().size());
        PotionEffect effect = this.target.addedEffects().get(0);
        assertEquals(PotionEffectType.JUMP, effect.getType());
        assertEquals(Integer.MAX_VALUE, effect.getDuration());
        assertEquals(128, effect.getAmplifier());
        assertEquals(Collections.singletonList("PFROZEN Target Console"), this.broadcasts.staffMessages);
        assertTrue(this.target.messages().isEmpty());

        task.run();
        assertEquals(Arrays.asList("FROZEN1", "FROZEN2"), this.target.messages());
        this.target.clearMessages();
        task.run();
        assertEquals(Arrays.asList("FROZEN1", "FROZEN2"), this.target.messages());
        this.server.playersByUuid.remove(this.target.getUniqueId());
        this.target.clearMessages();
        task.run();
        assertTrue(this.target.messages().isEmpty());
    }

    @Test
    void cancelledFreezeEventPreventsTaskAttributesAndBroadcast() {
        this.start();
        this.events.cancelFreeze = true;

        this.service.toggleFreeze(this.console, this.target.asPlayer());

        assertEquals(1, this.events.freezeCalls.size());
        assertFalse(this.service.isFrozen(this.target.asPlayer()));
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(0.2F, this.target.walkSpeed());
        assertTrue(this.target.addedEffects().isEmpty());
        assertTrue(this.broadcasts.staffMessages.isEmpty());
    }

    @Test
    void unfreezeCancelsTaskResetsRestrictionsAndSendsMessages() {
        this.freezeTarget();
        this.scheduler.tasks.get(0).runnable.run();
        this.target.clearMessages();

        this.service.toggleFreeze(this.console, this.target.asPlayer());

        assertEquals(1, this.events.unfreezeCalls.size());
        assertEquals(FreezeScope.PLAYER, this.events.unfreezeCalls.get(0).scope);
        assertEquals(1, this.scheduler.tasks.get(0).cancelCalls);
        assertFalse(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(0.2F, this.target.walkSpeed());
        assertEquals(20, this.target.foodLevel());
        assertEquals(Collections.singletonList(PotionEffectType.JUMP), this.target.removedEffects());
        assertEquals(Arrays.asList("PFROZEN Target Console", "PUNFROZEN Target Console"),
            this.broadcasts.staffMessages);
        assertEquals(Collections.singletonList("PTARGET_UNFROZEN Console"), this.target.messages());
    }

    @Test
    void cancelledUnfreezeEventKeepsPlayerFrozenAndDoesNotCancelTask() {
        this.freezeTarget();
        this.events.cancelUnfreeze = true;

        this.service.toggleFreeze(this.console, this.target.asPlayer());

        assertEquals(1, this.events.unfreezeCalls.size());
        assertTrue(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(0, this.scheduler.tasks.get(0).cancelCalls);
        assertEquals(0.0F, this.target.walkSpeed());
        assertTrue(this.target.removedEffects().isEmpty());
        assertEquals(Collections.singletonList("PFROZEN Target Console"), this.broadcasts.staffMessages);
    }

    @Test
    void unfreezeIsIgnoredWhileFreezeAllIsActive() {
        this.start();
        this.service.toggleFreezeAll(this.console);
        assertTrue(this.service.isFrozen(this.target.asPlayer()));

        this.service.toggleFreeze(this.console, this.target.asPlayer());

        assertTrue(this.service.isFrozen(this.target.asPlayer()));
        assertTrue(this.events.unfreezeCalls.isEmpty());
        assertEquals(Collections.singletonList("PALL_FROZEN Console"), this.broadcasts.messages);
    }

    @Test
    void freezeAllFreezesNonStaffWithServerScopeAndUnfreezesAll() {
        TestFreezePlayer staff = new TestFreezePlayer("Staff").permission("lazarus.staff");
        TestFreezePlayer other = new TestFreezePlayer("Other");
        this.server.onlinePlayers.clear();
        this.server.onlinePlayers.addAll(Arrays.asList(staff.asPlayer(), this.target.asPlayer(), other.asPlayer()));
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");
        this.start();

        this.service.toggleFreezeAll(sender);

        assertEquals(2, this.events.freezeCalls.size());
        assertSame(this.console, this.events.freezeCalls.get(0).sender);
        assertEquals(FreezeScope.SERVER, this.events.freezeCalls.get(0).scope);
        assertTrue(this.service.isFrozen(this.target.asPlayer()));
        assertTrue(this.service.isFrozen(other.asPlayer()));
        assertFalse(this.service.isFrozen(staff.asPlayer()));
        assertEquals(0.0F, this.target.walkSpeed());
        assertEquals(0, this.target.foodLevel());
        assertEquals(0.0F, other.walkSpeed());
        assertEquals(0.2F, staff.walkSpeed());
        assertEquals(2, this.effects.players.size());
        assertEquals(PotionEffectType.JUMP, this.effects.effects.get(0).getType());
        assertEquals(Integer.MAX_VALUE, this.effects.effects.get(0).getDuration());
        assertEquals(128, this.effects.effects.get(0).getAmplifier());
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(Collections.singletonList("ALL_FROZEN Admin"), this.broadcasts.messages);
        assertTrue(this.broadcasts.staffMessages.isEmpty());

        this.events.unfreezeCalls.clear();
        this.broadcasts.messages.clear();
        this.service.toggleFreezeAll(sender);

        assertEquals(2, this.events.unfreezeCalls.size());
        assertEquals(FreezeScope.SERVER, this.events.unfreezeCalls.get(0).scope);
        assertFalse(this.service.isFrozen(this.target.asPlayer()));
        assertFalse(this.service.isFrozen(other.asPlayer()));
        assertEquals(0.2F, this.target.walkSpeed());
        assertEquals(20, this.target.foodLevel());
        assertEquals(Collections.singletonList(PotionEffectType.JUMP), this.target.removedEffects());
        assertEquals(Collections.singletonList("ALL_UNFROZEN Admin"), this.broadcasts.messages);
        assertTrue(this.target.messages().isEmpty());
        assertTrue(this.broadcasts.staffMessages.isEmpty());
    }

    @Test
    void freezeAllUnfreezeRespectsCancelledEventAndStillClearsFreezeAllFlag() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");
        this.start();
        this.service.toggleFreezeAll(sender);
        this.events.cancelUnfreeze = true;
        this.broadcasts.messages.clear();

        this.service.toggleFreezeAll(sender);

        assertTrue(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(0.0F, this.target.walkSpeed());
        assertEquals(Collections.singletonList("ALL_UNFROZEN Admin"), this.broadcasts.messages);

        this.events.cancelUnfreeze = false;
        this.broadcasts.messages.clear();
        this.service.toggleFreezeAll(sender);
        assertTrue(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(Collections.singletonList("ALL_FROZEN Admin"), this.broadcasts.messages);
        this.service.toggleFreezeAll(sender);
        assertFalse(this.service.isFrozen(this.target.asPlayer()));
    }

    @Test
    void joinWhileFreezeAllFreezesNewNonStaffAndSkipsStaff() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");
        this.server.onlinePlayers.clear();
        this.start();
        this.service.toggleFreezeAll(sender);
        TestFreezePlayer newcomer = new TestFreezePlayer("Newcomer");
        TestFreezePlayer staff = new TestFreezePlayer("Staff").permission("lazarus.staff");

        this.service.onPlayerJoin(new PlayerJoinEvent(newcomer.asPlayer(), ""));
        this.service.onPlayerJoin(new PlayerJoinEvent(staff.asPlayer(), ""));

        assertTrue(this.service.isFrozen(newcomer.asPlayer()));
        assertFalse(this.service.isFrozen(staff.asPlayer()));
        assertEquals(0.0F, newcomer.walkSpeed());
        assertEquals(1, this.effects.players.size());
        assertSame(newcomer.asPlayer(), this.effects.players.get(0));
    }

    @Test
    void quitWhileIndividuallyFrozenResetsCancelsAndBroadcasts() {
        this.freezeTarget();
        this.scheduler.tasks.get(0).runnable.run();
        this.target.clearMessages();

        this.service.onPlayerQuit(new PlayerQuitEvent(this.target.asPlayer(), "quit"));

        assertFalse(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(0.2F, this.target.walkSpeed());
        assertEquals(20, this.target.foodLevel());
        assertEquals(Collections.singletonList(PotionEffectType.JUMP), this.target.removedEffects());
        assertEquals(1, this.scheduler.tasks.get(0).cancelCalls);
        assertEquals(Arrays.asList("PFROZEN Target Console", "PQUIT Target"), this.broadcasts.staffMessages);
        this.target.clearMessages();
        this.scheduler.tasks.get(0).runnable.run();
        assertTrue(this.target.messages().isEmpty());

        this.service.onPlayerQuit(new PlayerQuitEvent(this.target.asPlayer(), "again"));
        assertEquals(2, this.broadcasts.staffMessages.size());
    }

    @Test
    void quitWhileFreezeAllFrozenDoesNotCancelNullTaskAndStillBroadcasts() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");
        this.start();
        this.service.toggleFreezeAll(sender);

        this.service.onPlayerQuit(new PlayerQuitEvent(this.target.asPlayer(), "quit"));

        assertFalse(this.service.isFrozen(this.target.asPlayer()));
        assertEquals(0.2F, this.target.walkSpeed());
        assertEquals(20, this.target.foodLevel());
        assertEquals(Collections.singletonList(PotionEffectType.JUMP), this.target.removedEffects());
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(Collections.singletonList("PQUIT Target"), this.broadcasts.staffMessages);

        TestFreezePlayer notFrozen = new TestFreezePlayer("NotFrozen");
        this.service.onPlayerQuit(new PlayerQuitEvent(notFrozen.asPlayer(), ""));
        assertEquals(Collections.singletonList("PQUIT Target"), this.broadcasts.staffMessages);
    }

    @Test
    void disabledCommandsAreBlockedCaseInsensitivelyOnlyWhenFrozen() {
        this.freezeTarget();
        PlayerCommandPreprocessEvent blocked = new PlayerCommandPreprocessEvent(this.target.asPlayer(),
            "/F HoMe extra", new java.util.HashSet<>());
        this.service.onPlayerCommandPreprocess(blocked);
        assertTrue(blocked.isCancelled());
        assertEquals(Collections.singletonList("PDISABLED"), this.target.messages());

        this.target.clearMessages();
        PlayerCommandPreprocessEvent allowed = new PlayerCommandPreprocessEvent(this.target.asPlayer(),
            "/balance", new java.util.HashSet<>());
        this.service.onPlayerCommandPreprocess(allowed);
        assertFalse(allowed.isCancelled());
        assertTrue(this.target.messages().isEmpty());

        this.settings.disabledCommands = Collections.singletonList("/balance");
        this.service.onPlayerCommandPreprocess(allowed);
        assertTrue(allowed.isCancelled());

        TestFreezePlayer other = new TestFreezePlayer("Other");
        PlayerCommandPreprocessEvent otherEvent = new PlayerCommandPreprocessEvent(other.asPlayer(),
            "/f home", new java.util.HashSet<>());
        this.service.onPlayerCommandPreprocess(otherEvent);
        assertFalse(otherEvent.isCancelled());
    }

    @Test
    void damageByEntityCancelsFrozenAttackerAndFrozenVictimWithExactMessages() {
        TestFreezePlayer victimFrozen = new TestFreezePlayer("VictimFrozen");
        TestFreezePlayer attackerNormal = new TestFreezePlayer("AttackerNormal");
        TestFreezePlayer attackerFrozen = new TestFreezePlayer("AttackerFrozen");
        this.freezeTarget();
        this.service.toggleFreeze(this.console, victimFrozen.asPlayer());
        this.service.toggleFreeze(this.console, attackerFrozen.asPlayer());

        this.attackers.attacker = attackerFrozen.asPlayer();
        EntityDamageByEntityEvent frozenAttacker = new EntityDamageByEntityEvent(attackerFrozen.asPlayer(),
            this.target.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10.0D);
        this.service.onEntityDamageByEntity(frozenAttacker);
        assertTrue(frozenAttacker.isCancelled());
        assertEquals(Collections.singletonList("PDENY_DAMAGER"), attackerFrozen.messages());

        this.attackers.attacker = attackerNormal.asPlayer();
        EntityDamageByEntityEvent frozenVictim = new EntityDamageByEntityEvent(attackerNormal.asPlayer(),
            victimFrozen.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10.0D);
        this.service.onEntityDamageByEntity(frozenVictim);
        assertTrue(frozenVictim.isCancelled());
        assertEquals(Collections.singletonList("PDENY_VICTIM VictimFrozen"), attackerNormal.messages());

        TestFreezePlayer normalVictim = new TestFreezePlayer("NormalVictim");
        EntityDamageByEntityEvent allowed = new EntityDamageByEntityEvent(attackerNormal.asPlayer(),
            normalVictim.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10.0D);
        this.service.onEntityDamageByEntity(allowed);
        assertFalse(allowed.isCancelled());

        this.attackers.attacker = null;
        EntityDamageByEntityEvent noAttacker = new EntityDamageByEntityEvent(attackerNormal.asPlayer(),
            victimFrozen.asPlayer(), EntityDamageEvent.DamageCause.ENTITY_ATTACK, 10.0D);
        this.service.onEntityDamageByEntity(noAttacker);
        assertFalse(noAttacker.isCancelled());
    }

    @Test
    void genericDamageCancelsOnlyFrozenPlayers() {
        this.freezeTarget();
        EntityDamageEvent frozen = new EntityDamageEvent(this.target.asPlayer(),
            EntityDamageEvent.DamageCause.VOID, 1.0D);
        this.service.onEntityDamage(frozen);
        assertTrue(frozen.isCancelled());

        TestFreezePlayer other = new TestFreezePlayer("Other");
        EntityDamageEvent allowed = new EntityDamageEvent(other.asPlayer(),
            EntityDamageEvent.DamageCause.VOID, 1.0D);
        this.service.onEntityDamage(allowed);
        assertFalse(allowed.isCancelled());
    }

    @Test
    void blockBreakPlaceInteractClickDropAndPickupCancelOnlyFrozenPlayers() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            this.freezeTarget();
            Block block = mock(Block.class);
            BlockBreakEvent breakEvent = new BlockBreakEvent(block, this.target.asPlayer());
            this.service.onBlockBreak(breakEvent);
            assertTrue(breakEvent.isCancelled());

            BlockState state = mock(BlockState.class);
            BlockPlaceEvent placeEvent = new BlockPlaceEvent(block, state, block, mock(ItemStack.class),
                this.target.asPlayer(), true);
            this.service.onBlockPlace(placeEvent);
            assertTrue(placeEvent.isCancelled());

            PlayerInteractEvent interactEvent = new PlayerInteractEvent(this.target.asPlayer(),
                Action.RIGHT_CLICK_AIR, null, null, BlockFace.SELF);
            this.service.onPlayerInteract(interactEvent);
            assertTrue(interactEvent.isCancelled());

            Inventory inventory = mock(Inventory.class);
            InventoryView view = view(inventory, this.target.asPlayer());
            InventoryClickEvent clickEvent = new InventoryClickEvent(view, InventoryType.SlotType.CONTAINER, 0,
                false, false);
            this.service.onInventoryClick(clickEvent);
            assertTrue(clickEvent.isCancelled());

            PlayerDropItemEvent dropEvent = new PlayerDropItemEvent(this.target.asPlayer(), mock(Item.class));
            this.service.onPlayerItemDrop(dropEvent);
            assertTrue(dropEvent.isCancelled());

            PlayerPickupItemEvent pickupEvent = new PlayerPickupItemEvent(this.target.asPlayer(),
                mock(Item.class), 0);
            this.service.onPlayerPickupItem(pickupEvent);
            assertTrue(pickupEvent.isCancelled());

            TestFreezePlayer other = new TestFreezePlayer("Other");
            BlockPlaceEvent otherPlace = new BlockPlaceEvent(block, state, block, mock(ItemStack.class),
                other.asPlayer(), true);
            this.service.onBlockPlace(otherPlace);
            assertFalse(otherPlace.isCancelled());
            PlayerDropItemEvent otherDrop = new PlayerDropItemEvent(other.asPlayer(), mock(Item.class));
            this.service.onPlayerItemDrop(otherDrop);
            assertFalse(otherDrop.isCancelled());
        }
    }

    private static InventoryView view(Inventory inventory, org.bukkit.entity.Player player) {
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(inventory);
        when(view.getBottomInventory()).thenReturn(mock(Inventory.class));
        when(view.getPlayer()).thenReturn(player);
        when(view.getItem(anyInt())).thenAnswer(invocation -> inventory.getItem(invocation.getArgument(0)));
        return view;
    }
}
