package me.qiooip.lazarus.modules.pvpprot.bukkit;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClock;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChangeReason;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtAttackers;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtClaims;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtClock;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtEotw;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtEvents;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtItems;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtListenerRegistrar;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtMessages;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtScheduler;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtSettings;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtTags;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtTimers;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PvpProtServiceTest {

    private FakePvpProtSettings settings;
    private FakePvpProtTimers timers;
    private FakePvpProtAttackers attackers;
    private FakePvpProtItems items;
    private FakePvpProtMessages messages;
    private FakePvpProtClaims claims;
    private FakePvpProtEvents events;
    private FakePvpProtScheduler scheduler;
    private FakePvpProtClock clock;
    private FakePvpProtEotw eotw;
    private FakePvpProtTags tags;
    private FakePvpProtListenerRegistrar listeners;
    private PvpProtService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakePvpProtSettings();
        this.timers = new FakePvpProtTimers();
        this.attackers = new FakePvpProtAttackers();
        this.items = new FakePvpProtItems();
        this.messages = new FakePvpProtMessages();
        this.claims = new FakePvpProtClaims();
        this.events = new FakePvpProtEvents();
        this.scheduler = new FakePvpProtScheduler();
        this.clock = new FakePvpProtClock();
        this.eotw = new FakePvpProtEotw();
        this.tags = new FakePvpProtTags();
        this.listeners = new FakePvpProtListenerRegistrar();
        this.service = this.newService();
    }

    private PvpProtService newService() {
        return new PvpProtService(this.settings, this.timers, this.attackers, this.items,
            this.messages, this.claims, this.events, this.scheduler, this.clock, this.eotw,
            this.tags, this.listeners);
    }

    private Player player(String name) {
        Player player = mock(Player.class);
        when(player.getName()).thenReturn(name);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        return player;
    }

    private ItemStack item(Material type, int durability) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(type);
        when(item.getDurability()).thenReturn((short) durability);
        return item;
    }

    private Location location(int x, int y, int z) {
        Location location = mock(Location.class);
        when(location.getBlockX()).thenReturn(x);
        when(location.getBlockY()).thenReturn(y);
        when(location.getBlockZ()).thenReturn(z);
        return location;
    }

    private List<String> capture(Player player) {
        List<String> sent = new ArrayList<>();
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(anyString());
        return sent;
    }

    @Test
    void lifecycleRegistersBindsDespiteListsAndClearsOnStop() {
        ItemStack disabled = this.item(Material.STONE, 0);
        this.settings.disabledItems.add(disabled);
        this.service = this.newService();
        Player player = this.player("Player");
        ItemStack held = this.item(Material.STONE, 0);
        this.timers.active.add(player);

        this.service.start();
        this.service.start();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.events.bindCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);

        PlayerInteractEvent interact = mock(PlayerInteractEvent.class);
        when(interact.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(interact.useItemInHand()).thenReturn(Result.ALLOW);
        when(interact.hasItem()).thenReturn(true);
        when(interact.getItem()).thenReturn(held);
        when(interact.getPlayer()).thenReturn(player);
        when(interact.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
        this.service.onPlayerInteract(interact);
        verify(interact).setCancelled(true);

        this.service.stop();
        this.service.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
        assertTrue(this.settings.disabledItems.contains(disabled));

        PlayerInteractEvent afterStop = mock(PlayerInteractEvent.class);
        when(afterStop.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(afterStop.useItemInHand()).thenReturn(Result.ALLOW);
        when(afterStop.hasItem()).thenReturn(true);
        when(afterStop.getItem()).thenReturn(held);
        when(afterStop.getPlayer()).thenReturn(player);
        when(afterStop.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
        this.service.onPlayerInteract(afterStop);
        verify(afterStop, never()).setCancelled(true);
    }

    @Test
    void entityDamageByEntityPreservesBranchOrderAndMessages() {
        Player attacker = this.player("Attacker");
        Player victim = this.player("Victim");
        Entity nonPlayer = mock(Entity.class);

        EntityDamageByEntityEvent nonPlayerEvent = new EntityDamageByEntityEvent(attacker,
            nonPlayer, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(nonPlayerEvent);
        assertEquals(0, this.attackers.calls);
        assertFalse(nonPlayerEvent.isCancelled());

        this.attackers.attacker = null;
        EntityDamageByEntityEvent noAttacker = new EntityDamageByEntityEvent(attacker,
            victim, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(noAttacker);
        assertEquals(1, this.attackers.calls);
        assertFalse(noAttacker.isCancelled());

        this.attackers.attacker = attacker;
        this.timers.active.add(attacker);
        this.timers.calls.clear();
        EntityDamageByEntityEvent self = new EntityDamageByEntityEvent(attacker, attacker,
            DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(self);
        assertTrue(self.isCancelled());
        assertEquals(Collections.singletonList("active:Attacker"), this.timers.calls);
        verify(attacker, never()).sendMessage(anyString());

        this.timers.calls.clear();
        EntityDamageByEntityEvent attackerProtected = new EntityDamageByEntityEvent(attacker,
            victim, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(attackerProtected);
        assertTrue(attackerProtected.isCancelled());
        assertEquals(Arrays.asList("active:Attacker", "active:Attacker"), this.timers.calls);
        verify(attacker).sendMessage("Pdeny-victim");

        this.timers.calls.clear();
        this.timers.active.clear();
        this.timers.active.add(victim);
        EntityDamageByEntityEvent victimProtected = new EntityDamageByEntityEvent(attacker,
            victim, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(victimProtected);
        assertTrue(victimProtected.isCancelled());
        assertEquals(Arrays.asList("active:Attacker", "active:Attacker", "active:Victim"),
            this.timers.calls);
        verify(attacker).sendMessage("Pdeny-attacker Victim");

        this.timers.calls.clear();
        this.timers.active.clear();
        EntityDamageByEntityEvent none = new EntityDamageByEntityEvent(attacker, victim,
            DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(none);
        assertFalse(none.isCancelled());
        assertEquals(Arrays.asList("active:Attacker", "active:Attacker", "active:Victim"),
            this.timers.calls);
    }

    @Test
    void entityDamageCausesAndFoodLevel() {
        Player player = this.player("Player");
        Entity nonPlayer = mock(Entity.class);

        EntityDamageEvent nonPlayerEvent = new EntityDamageEvent(nonPlayer, DamageCause.FIRE, 1.0D);
        this.service.onEntityDamage(nonPlayerEvent);
        assertTrue(this.timers.calls.isEmpty());
        assertFalse(nonPlayerEvent.isCancelled());

        EntityDamageEvent inactive = new EntityDamageEvent(player, DamageCause.FIRE, 1.0D);
        this.service.onEntityDamage(inactive);
        assertFalse(inactive.isCancelled());

        this.timers.active.add(player);
        EntityDamageEvent allowed = new EntityDamageEvent(player, DamageCause.FALL, 1.0D);
        this.service.onEntityDamage(allowed);
        assertFalse(allowed.isCancelled());

        for(DamageCause cause : Arrays.asList(DamageCause.DROWNING, DamageCause.SUFFOCATION,
            DamageCause.POISON, DamageCause.FIRE, DamageCause.FIRE_TICK)) {
            EntityDamageEvent event = new EntityDamageEvent(player, cause, 1.0D);
            this.service.onEntityDamage(event);
            assertTrue(event.isCancelled(), cause.name());
        }
        EntityDamageEvent lightning = new EntityDamageEvent(player, DamageCause.LIGHTNING, 1.0D);
        this.service.onEntityDamage(lightning);
        assertFalse(lightning.isCancelled());

        FoodLevelChangeEvent nonPlayerFood = mock(FoodLevelChangeEvent.class);
        when(nonPlayerFood.getEntity()).thenReturn(mock(org.bukkit.entity.HumanEntity.class));
        this.timers.calls.clear();
        this.timers.active.clear();
        this.service.onFoodLevelChange(nonPlayerFood);
        assertTrue(this.timers.calls.isEmpty());

        this.timers.calls.clear();
        FoodLevelChangeEvent inactiveFood = new FoodLevelChangeEvent(player, 5);
        this.service.onFoodLevelChange(inactiveFood);
        assertEquals(5, inactiveFood.getFoodLevel());
        assertEquals(Collections.singletonList("active:Player"), this.timers.calls);

        this.timers.calls.clear();
        this.timers.active.add(player);
        FoodLevelChangeEvent activeFood = new FoodLevelChangeEvent(player, 5);
        this.service.onFoodLevelChange(activeFood);
        assertEquals(20, activeFood.getFoodLevel());
        verify(player).setSaturation(20.0F);
        assertEquals(Collections.singletonList("active:Player"), this.timers.calls);
    }

    @Test
    void playerInteractHandlesDisabledItemsGuardsDuplicatesAndMessages() {
        ItemStack disabledStone = this.item(Material.STONE, 0);
        ItemStack disabledIron = this.item(Material.IRON_INGOT, 5);
        this.settings.disabledItems.addAll(Arrays.asList(disabledStone, disabledIron));
        this.service = this.newService();
        Player player = this.player("Player");
        List<String> sent = this.capture(player);
        this.timers.active.add(player);
        ItemStack stone = this.item(Material.STONE, 0);
        ItemStack ironWrongData = this.item(Material.IRON_INGOT, 6);
        ItemStack dirt = this.item(Material.DIRT, 0);

        PlayerInteractEvent deniedBoth = mock(PlayerInteractEvent.class);
        when(deniedBoth.useInteractedBlock()).thenReturn(Result.DENY);
        when(deniedBoth.useItemInHand()).thenReturn(Result.DENY);
        this.service.onPlayerInteract(deniedBoth);
        verify(deniedBoth, never()).setCancelled(true);
        assertTrue(sent.isEmpty());

        PlayerInteractEvent oneDeny = mock(PlayerInteractEvent.class);
        when(oneDeny.useInteractedBlock()).thenReturn(Result.DENY);
        when(oneDeny.useItemInHand()).thenReturn(Result.ALLOW);
        when(oneDeny.hasItem()).thenReturn(true);
        when(oneDeny.getItem()).thenReturn(stone);
        when(oneDeny.getPlayer()).thenReturn(player);
        when(oneDeny.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
        this.service.onPlayerInteract(oneDeny);
        verify(oneDeny).setCancelled(true);
        assertEquals(Collections.singletonList("Pitem-deny FakeItem"), sent);

        sent.clear();
        PlayerInteractEvent noItem = mock(PlayerInteractEvent.class);
        when(noItem.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(noItem.useItemInHand()).thenReturn(Result.ALLOW);
        when(noItem.hasItem()).thenReturn(false);
        this.service.onPlayerInteract(noItem);
        verify(noItem, never()).setCancelled(true);
        assertTrue(sent.isEmpty());

        when(player.isOp()).thenReturn(true);
        PlayerInteractEvent op = mock(PlayerInteractEvent.class);
        when(op.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(op.useItemInHand()).thenReturn(Result.ALLOW);
        when(op.hasItem()).thenReturn(true);
        this.service.onPlayerInteract(op);
        verify(op, never()).setCancelled(true);
        when(player.isOp()).thenReturn(false);

        this.timers.active.clear();
        PlayerInteractEvent inactive = mock(PlayerInteractEvent.class);
        when(inactive.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(inactive.useItemInHand()).thenReturn(Result.ALLOW);
        when(inactive.hasItem()).thenReturn(true);
        when(inactive.getPlayer()).thenReturn(player);
        this.service.onPlayerInteract(inactive);
        verify(inactive, never()).setCancelled(true);
        this.timers.active.add(player);

        PlayerInteractEvent leftClick = mock(PlayerInteractEvent.class);
        when(leftClick.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(leftClick.useItemInHand()).thenReturn(Result.ALLOW);
        when(leftClick.hasItem()).thenReturn(true);
        when(leftClick.getPlayer()).thenReturn(player);
        when(leftClick.getAction()).thenReturn(Action.LEFT_CLICK_BLOCK);
        this.service.onPlayerInteract(leftClick);
        verify(leftClick, never()).setCancelled(true);

        PlayerInteractEvent wrongData = mock(PlayerInteractEvent.class);
        when(wrongData.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(wrongData.useItemInHand()).thenReturn(Result.ALLOW);
        when(wrongData.hasItem()).thenReturn(true);
        when(wrongData.getItem()).thenReturn(ironWrongData);
        when(wrongData.getPlayer()).thenReturn(player);
        when(wrongData.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(wrongData);
        verify(wrongData, never()).setCancelled(true);

        PlayerInteractEvent wrongType = mock(PlayerInteractEvent.class);
        when(wrongType.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(wrongType.useItemInHand()).thenReturn(Result.ALLOW);
        when(wrongType.hasItem()).thenReturn(true);
        when(wrongType.getItem()).thenReturn(dirt);
        when(wrongType.getPlayer()).thenReturn(player);
        when(wrongType.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
        this.service.onPlayerInteract(wrongType);
        verify(wrongType, never()).setCancelled(true);

        sent.clear();
        this.items.name = "Iron Ingot";
        PlayerInteractEvent iron = mock(PlayerInteractEvent.class);
        when(iron.useInteractedBlock()).thenReturn(Result.ALLOW);
        when(iron.useItemInHand()).thenReturn(Result.ALLOW);
        when(iron.hasItem()).thenReturn(true);
        when(iron.getItem()).thenReturn(this.item(Material.IRON_INGOT, 5));
        when(iron.getPlayer()).thenReturn(player);
        when(iron.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
        this.service.onPlayerInteract(iron);
        verify(iron).setCancelled(true);
        assertEquals(Collections.singletonList("Pitem-deny Iron Ingot"), sent);
        assertTrue(sent.stream().noneMatch(message -> message.contains("<item>")));
    }

    @Test
    void playerPickupHandlesDisabledItemsGuardsAndDurability() {
        ItemStack disabled = this.item(Material.ARROW, 3);
        this.settings.pickupDenyItems.add(disabled);
        this.service = this.newService();
        Player player = this.player("Player");
        this.timers.active.add(player);
        Item entity = mock(Item.class);
        ItemStack matching = this.item(Material.ARROW, 3);
        ItemStack wrongData = this.item(Material.ARROW, 4);
        ItemStack wrongType = this.item(Material.STICK, 3);

        PlayerPickupItemEvent cancelled = new PlayerPickupItemEvent(player, entity, 0);
        when(entity.getItemStack()).thenReturn(matching);
        this.service.onPlayerPickupItem(cancelled);
        assertTrue(cancelled.isCancelled());

        PlayerPickupItemEvent inactive = new PlayerPickupItemEvent(player, entity, 0);
        this.timers.active.clear();
        this.service.onPlayerPickupItem(inactive);
        assertFalse(inactive.isCancelled());

        this.timers.active.add(player);
        when(player.isOp()).thenReturn(true);
        PlayerPickupItemEvent op = new PlayerPickupItemEvent(player, entity, 0);
        this.service.onPlayerPickupItem(op);
        assertFalse(op.isCancelled());
        when(player.isOp()).thenReturn(false);

        PlayerPickupItemEvent data = new PlayerPickupItemEvent(player, entity, 0);
        when(entity.getItemStack()).thenReturn(wrongData);
        this.service.onPlayerPickupItem(data);
        assertFalse(data.isCancelled());

        PlayerPickupItemEvent type = new PlayerPickupItemEvent(player, entity, 0);
        when(entity.getItemStack()).thenReturn(wrongType);
        this.service.onPlayerPickupItem(type);
        assertFalse(type.isCancelled());
    }

    @Test
    void factionClaimSafezoneNonClaimReasonSchedulesPauseTask() {
        FakePvpProtClaimChange change = new FakePvpProtClaimChange();
        change.reason = PvpProtClaimChangeReason.UNCLAIM;
        change.factionSafezone = true;
        FakePvpProtClaim first = new FakePvpProtClaim();
        FakePvpProtClaim second = new FakePvpProtClaim();
        Player one = this.player("One");
        Player two = this.player("Two");
        Player three = this.player("Three");
        first.players.addAll(Arrays.asList(one, two));
        second.players.add(three);
        change.claims.addAll(Arrays.asList(first, second));
        this.timers.active.clear();

        this.service.start();
        this.events.fire(change);

        assertEquals(1, this.scheduler.tasks.size());
        assertTrue(this.timers.pauses.isEmpty());
        assertEquals(0, this.timers.calls.size());

        this.scheduler.runAll();

        assertEquals(0, this.scheduler.tasks.size());
        assertEquals(3, this.timers.pauses.size());
        assertEquals(one, this.timers.pauses.get(0).player);
        assertFalse(this.timers.pauses.get(0).pause);
        assertEquals(two, this.timers.pauses.get(1).player);
        assertEquals(three, this.timers.pauses.get(2).player);
        assertEquals(0, change.factionSafezoneCalls);

        FakePvpProtClaimChange claimReason = new FakePvpProtClaimChange();
        claimReason.reason = PvpProtClaimChangeReason.CLAIM;
        claimReason.factionSafezone = true;
        claimReason.claims.add(first);
        this.events.fire(claimReason);
        assertEquals(1, claimReason.reasonCalls);
        assertEquals(0, claimReason.factionSafezoneCalls);
        assertTrue(this.scheduler.tasks.isEmpty());

        FakePvpProtClaimChange unsafeFaction = new FakePvpProtClaimChange();
        unsafeFaction.reason = PvpProtClaimChangeReason.DISBAND;
        unsafeFaction.factionSafezone = false;
        unsafeFaction.claims.add(second);
        this.events.fire(unsafeFaction);
        assertEquals(1, unsafeFaction.factionSafezoneCalls);
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(3, this.timers.pauses.size());
    }

    @Test
    void factionClaimNonSafezoneIteratesClaimsOwnersActivePlayersAndTeleports() {
        FakePvpProtClaimChange change = new FakePvpProtClaimChange();
        change.reason = PvpProtClaimChangeReason.CLAIM;
        FakePvpProtClaim safeClaim = new FakePvpProtClaim();
        safeClaim.owner.safezone = true;
        Player safeActive = this.player("SafeActive");
        Player safeInactive = this.player("SafeInactive");
        safeClaim.players.addAll(Arrays.asList(safeActive, safeInactive));
        this.timers.active.add(safeActive);

        FakePvpProtClaim teleportClaim = new FakePvpProtClaim();
        teleportClaim.owner.safezone = false;
        teleportClaim.owner.cancelsEntrance = true;
        Player moving = this.player("Moving");
        Player nonCancelling = this.player("NonCancelling");
        Location oldLocation = this.location(1, 2, 3);
        when(oldLocation.getPitch()).thenReturn(12.5F);
        when(oldLocation.getYaw()).thenReturn(-45.0F);
        when(moving.getLocation()).thenReturn(oldLocation);
        Location safeLocation = this.location(10, 20, 30);
        teleportClaim.safeLocation = safeLocation;
        teleportClaim.players.add(moving);
        this.timers.active.add(moving);

        FakePvpProtClaim skipClaim = new FakePvpProtClaim();
        skipClaim.owner.safezone = false;
        skipClaim.owner.cancelsEntrance = false;
        Player skipped = this.player("Skipped");
        skipClaim.players.add(skipped);
        this.timers.active.add(skipped);

        change.claims.addAll(Arrays.asList(safeClaim, teleportClaim, skipClaim));
        this.service.start();
        this.events.fire(change);

        assertEquals(1, safeClaim.ownerCalls);
        assertEquals(1, teleportClaim.ownerCalls);
        assertEquals(1, skipClaim.ownerCalls);
        assertEquals(1, safeClaim.owner.safezoneCalls);
        assertEquals(0, safeClaim.owner.cancelsCalls);
        assertEquals(0, safeClaim.safeLocationCalls);
        assertEquals(1, teleportClaim.owner.cancelsCalls);
        assertEquals(moving, teleportClaim.owner.lastCancelsPlayer);
        assertEquals(1, teleportClaim.safeLocationCalls);
        assertEquals(1, skipClaim.owner.cancelsCalls);
        assertEquals(skipped, skipClaim.owner.lastCancelsPlayer);
        assertEquals(0, skipClaim.safeLocationCalls);

        assertEquals(1, this.timers.pauses.size());
        assertEquals(safeActive, this.timers.pauses.get(0).player);
        assertTrue(this.timers.pauses.get(0).pause);
        verify(moving).teleport(safeLocation);
        verify(safeLocation).setPitch(12.5F);
        verify(safeLocation).setYaw(-45.0F);
        verify(moving).sendMessage("Fteleport-claim");
        verify(skipped, never()).sendMessage(anyString());
        assertEquals(Arrays.asList("active:SafeActive", "pause:SafeActive:true",
            "active:SafeInactive", "active:Moving", "active:Skipped"), this.timers.calls);
    }

    @Test
    void changedWorldPortalAndDelayedMessagesUseClock() {
        Player player = this.player("Player");
        Player other = this.player("Other");
        World normal = mock(World.class);
        World nether = mock(World.class);
        when(normal.getEnvironment()).thenReturn(Environment.NORMAL);
        when(nether.getEnvironment()).thenReturn(Environment.NETHER);

        PlayerChangedWorldEvent changedInactive = new PlayerChangedWorldEvent(player, normal);
        this.service.onPlayerChangedWorld(changedInactive);
        assertEquals(0, this.claims.safezoneCalls);

        this.timers.active.add(player);
        this.claims.safezonePlayers.add(player);
        this.service.onPlayerChangedWorld(new PlayerChangedWorldEvent(player, normal));
        assertEquals(1, this.timers.pauses.size());
        assertTrue(this.timers.pauses.get(0).pause);
        assertEquals(1, this.claims.safezoneCalls);

        this.timers.active.add(other);
        this.service.onPlayerChangedWorld(new PlayerChangedWorldEvent(other, normal));
        assertEquals(2, this.timers.pauses.size());
        assertFalse(this.timers.pauses.get(1).pause);

        PlayerPortalEvent wrongCause = this.portal(player, normal, TeleportCause.NETHER_PORTAL);
        this.service.onPlayerPortal(wrongCause);
        assertFalse(wrongCause.isCancelled());
        assertEquals(0, this.settings.disableEndEntryCalls);

        this.settings.disableEndEntry = false;
        PlayerPortalEvent disabled = this.portal(player, normal, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(disabled);
        assertFalse(disabled.isCancelled());
        assertEquals(1, this.settings.disableEndEntryCalls);

        this.settings.disableEndEntry = true;
        PlayerPortalEvent netherFrom = this.portal(player, nether, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(netherFrom);
        assertFalse(netherFrom.isCancelled());

        PlayerPortalEvent inactive = this.portal(player, normal, TeleportCause.END_PORTAL);
        this.timers.active.remove(player);
        this.service.onPlayerPortal(inactive);
        assertFalse(inactive.isCancelled());
        this.timers.active.add(player);

        List<String> sent = this.capture(player);
        List<String> otherSent = this.capture(other);
        this.clock.time = 1000L;
        PlayerPortalEvent first = this.portal(player, normal, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(first);
        assertTrue(first.isCancelled());
        assertEquals(Collections.singletonList("Pend-deny"), sent);
        assertEquals(1, this.clock.calls);

        this.clock.time = 1500L;
        PlayerPortalEvent throttled = this.portal(player, normal, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(throttled);
        assertTrue(throttled.isCancelled());
        assertEquals(1, sent.size());
        assertEquals(2, this.clock.calls);

        PlayerPortalEvent otherPortal = this.portal(other, normal, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(otherPortal);
        assertTrue(otherPortal.isCancelled());
        assertEquals(Collections.singletonList("Pend-deny"), otherSent);
        assertEquals(3, this.clock.calls);

        this.clock.time = 4001L;
        PlayerPortalEvent afterDelay = this.portal(player, normal, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(afterDelay);
        assertEquals(2, sent.size());
        assertEquals(5, this.clock.calls);

        this.clock.time = 5000L;
        this.service.onPlayerQuit(new PlayerQuitEvent(player, ""));
        assertEquals(3, this.timers.pauses.size());
        assertEquals(player, this.timers.pauses.get(2).player);
        assertTrue(this.timers.pauses.get(2).pause);
        PlayerPortalEvent afterQuit = this.portal(player, normal, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(afterQuit);
        assertEquals(3, sent.size());
    }

    private PlayerPortalEvent portal(Player player, World world, TeleportCause cause) {
        Location from = this.location(1, 64, 1);
        Location to = this.location(2, 64, 2);
        when(from.getWorld()).thenReturn(world);
        when(to.getWorld()).thenReturn(world);
        return new PlayerPortalEvent(player, from, to, null, cause);
    }

    @Test
    void teleportAndMoveCheckClaimEntranceAndEnderPearlRefund() {
        Player player = this.player("Player");
        Location from = this.location(1, 64, 1);
        Location to = this.location(2, 64, 2);
        when(player.getLocation()).thenReturn(to);
        List<String> sent = this.capture(player);

        PlayerTeleportEvent inactive = new PlayerTeleportEvent(player, from, to, TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(inactive);
        assertFalse(inactive.isCancelled());
        assertEquals(0, this.claims.cancelsEntranceCalls);

        this.timers.active.add(player);
        this.claims.cancelsEntrance = false;
        PlayerTeleportEvent allowed = new PlayerTeleportEvent(player, from, to, TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(allowed);
        assertFalse(allowed.isCancelled());
        assertEquals(1, this.claims.cancelsEntranceCalls);
        assertSame(to, this.claims.lastEntranceLocation);
        assertSame(player, this.claims.lastEntrancePlayer);
        assertTrue(sent.isEmpty());

        this.claims.cancelsEntrance = true;
        PlayerTeleportEvent denied = new PlayerTeleportEvent(player, from, to, TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(denied);
        assertTrue(denied.isCancelled());
        assertEquals(Collections.singletonList("Pdeny-teleport"), sent);
        assertTrue(this.timers.pearlCancellations.isEmpty());
        assertTrue(this.tags.marked.isEmpty());

        sent.clear();
        PlayerTeleportEvent pearl = new PlayerTeleportEvent(player, from, to,
            TeleportCause.ENDER_PEARL);
        this.service.onPlayerTeleport(pearl);
        assertTrue(pearl.isCancelled());
        assertEquals(Collections.singletonList("Pdeny-teleport"), sent);
        assertEquals(Collections.singletonList(player), this.timers.pearlCancellations);
        assertEquals(Collections.singletonList(player), this.tags.marked);

        this.timers.calls.clear();
        PlayerMoveEvent moveInactive = new PlayerMoveEvent(player, from, to);
        this.timers.active.clear();
        this.service.onPlayerMove(moveInactive);
        assertSame(to, moveInactive.getTo());

        this.timers.active.add(player);
        this.claims.cancelsEntrance = false;
        PlayerMoveEvent moveAllowed = new PlayerMoveEvent(player, from, to);
        this.service.onPlayerMove(moveAllowed);
        assertSame(to, moveAllowed.getTo());

        this.claims.cancelsEntrance = true;
        PlayerMoveEvent moveDenied = new PlayerMoveEvent(player, from, to);
        this.service.onPlayerMove(moveDenied);
        assertSame(from, moveDenied.getTo());
        assertFalse(moveDenied.isCancelled());
        assertEquals(Arrays.asList("active:Player", "active:Player", "active:Player"),
            this.timers.calls);
    }

    @Test
    void respawnKitmapGuardsAndSyncTeleportTask() {
        Player player = this.player("Player");
        Location respawnLocation = this.location(10, 64, 10);
        Location oldLocation = this.location(1, 65, 1);
        when(oldLocation.getPitch()).thenReturn(5.0F);
        when(oldLocation.getYaw()).thenReturn(90.0F);
        when(player.getLocation()).thenReturn(oldLocation);

        this.settings.kitmapModeEnabled = true;
        this.settings.kitmapPvpTimerEnabled = false;
        this.service.onPlayerRespawn(new PlayerRespawnEvent(player, respawnLocation, false));
        assertTrue(this.timers.activations.isEmpty());
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(1, this.settings.kitmapModeCalls);
        assertEquals(1, this.settings.kitmapTimerCalls);

        this.settings.kitmapModeEnabled = false;
        this.settings.kitmapTimerCalls = 0;
        this.service.onPlayerRespawn(new PlayerRespawnEvent(player, respawnLocation, false));
        assertEquals(1, this.timers.activations.size());
        assertEquals(player, this.timers.activations.get(0).player);
        assertSame(respawnLocation, this.timers.activations.get(0).location);
        assertEquals(0, this.settings.kitmapTimerCalls);
        assertEquals(1, this.scheduler.tasks.size());

        this.claims.claimAtResult = null;
        this.scheduler.runAll();
        assertEquals(1, this.claims.claimAtCalls);
        assertSame(respawnLocation, this.claims.lastClaimAtLocation);
        verify(player, never()).teleport(any(Location.class));
        verify(player, never()).sendMessage(anyString());

        FakePvpProtClaim claim = new FakePvpProtClaim();
        claim.owner.cancelsEntrance = false;
        Location safeLocation = this.location(20, 64, 20);
        claim.safeLocation = safeLocation;
        this.claims.claimAtResult = claim;
        this.service.onPlayerRespawn(new PlayerRespawnEvent(player, respawnLocation, false));
        this.scheduler.runAll();
        assertEquals(2, this.claims.claimAtCalls);
        assertEquals(1, claim.owner.cancelsCalls);
        assertEquals(0, claim.safeLocationCalls);
        verify(player, never()).teleport(any(Location.class));

        claim.owner.cancelsEntrance = true;
        this.service.onPlayerRespawn(new PlayerRespawnEvent(player, respawnLocation, false));
        this.scheduler.runAll();
        assertEquals(3, this.claims.claimAtCalls);
        assertEquals(2, claim.owner.cancelsCalls);
        assertEquals(1, claim.safeLocationCalls);
        verify(safeLocation).setPitch(5.0F);
        verify(safeLocation).setYaw(90.0F);
        verify(player).teleport(safeLocation);
        verify(player).sendMessage("Pdeny-teleport");
    }

    @Test
    void deathAndJoinGuardsAndFlows() {
        Player player = this.player("Player");
        PlayerDeathEvent death = mock(PlayerDeathEvent.class);
        when(death.getEntity()).thenReturn(player);
        this.settings.kitmapModeEnabled = true;
        this.settings.kitmapPvpTimerEnabled = false;
        this.service.onPlayerDeath(death);
        assertTrue(this.timers.cancellations.isEmpty());

        this.settings.kitmapModeEnabled = false;
        this.service.onPlayerDeath(death);
        assertEquals(Collections.singletonList(player), this.timers.cancellations);

        this.timers.cancellations.clear();
        this.settings.kitmapModeEnabled = true;
        this.settings.kitmapPvpTimerEnabled = true;
        this.service.onPlayerDeath(death);
        assertEquals(Collections.singletonList(player), this.timers.cancellations);

        this.settings.kitmapModeEnabled = false;
        this.settings.kitmapPvpTimerEnabled = false;
        this.timers.calls.clear();
        this.timers.active.add(player);
        this.eotw.active = true;
        List<String> sent = this.capture(player);
        this.service.onPlayerJoin(new PlayerJoinEvent(player, ""));
        assertEquals(Arrays.asList("active:Player", "cancel:Player"), this.timers.calls);
        assertEquals(Collections.singletonList("Peotw-off"), sent);
        verify(player, never()).teleport(any(Location.class));

        this.timers.calls.clear();
        sent.clear();
        this.eotw.active = false;
        Location oldLocation = this.location(4, 5, 6);
        Location configuredSpawn = this.location(100, 70, 100);
        World world = mock(World.class);
        Location worldSpawn = this.location(0, 64, 0);
        when(player.hasPlayedBefore()).thenReturn(false);
        when(player.getWorld()).thenReturn(world);
        when(world.getSpawnLocation()).thenReturn(worldSpawn);
        when(player.getLocation()).thenReturn(oldLocation);
        this.settings.spawns.put(Environment.NORMAL, configuredSpawn);
        this.service.onPlayerJoin(new PlayerJoinEvent(player, ""));
        verify(player).teleport(configuredSpawn);
        assertEquals(1, this.timers.activations.size());
        assertSame(oldLocation, this.timers.activations.get(0).location);
        assertEquals(Collections.singletonList("activate:Player"), this.timers.calls);
        assertTrue(sent.isEmpty());

        this.timers.activations.clear();
        this.settings.spawns.put(Environment.NORMAL, null);
        this.service.onPlayerJoin(new PlayerJoinEvent(player, ""));
        verify(player).teleport(worldSpawn);
        assertEquals(1, this.timers.activations.size());

        this.timers.calls.clear();
        this.timers.activations.clear();
        when(player.hasPlayedBefore()).thenReturn(true);
        this.claims.safezonePlayers.add(player);
        this.service.onPlayerJoin(new PlayerJoinEvent(player, ""));
        assertEquals(Collections.singletonList("safezone:Player"), this.claims.calls);
        assertTrue(this.timers.calls.isEmpty());

        this.claims.calls.clear();
        this.claims.safezonePlayers.clear();
        this.service.onPlayerJoin(new PlayerJoinEvent(player, ""));
        assertEquals(Collections.singletonList("safezone:Player"), this.claims.calls);
        assertEquals(Collections.singletonList("pause:Player:false"), this.timers.calls);

    }

    @Test
    void quitPausesAndRemovesDelayedMessage() {
        Player player = this.player("Player");
        this.service.onPlayerQuit(new PlayerQuitEvent(player, ""));
        assertEquals(1, this.timers.pauses.size());
        assertTrue(this.timers.pauses.get(0).pause);
        assertEquals(player, this.timers.pauses.get(0).player);
        assertEquals(Collections.singletonList("pause:Player:true"), this.timers.calls);
    }

    @Test
    void eventAnnotationsKeepPrioritiesAndIgnoreCancelledFlags() throws Exception {
        assertHandler("onEntityDamageByEntity", true, EventPriority.LOW);
        assertHandler("onEntityDamage", true, EventPriority.NORMAL);
        assertHandler("onFoodLevelChange", true, EventPriority.NORMAL);
        assertHandler("onPlayerInteract", false, EventPriority.NORMAL);
        assertHandler("onPlayerPickupItem", true, EventPriority.NORMAL);
        assertHandler("onPlayerChangedWorld", true, EventPriority.NORMAL);
        assertHandler("onPlayerPortal", true, EventPriority.NORMAL);
        assertHandler("onPlayerTeleport", true, EventPriority.LOWEST);
        assertHandler("onPlayerMove", true, EventPriority.LOWEST);
        assertHandler("onPlayerRespawn", false, EventPriority.HIGH);
        assertHandler("onPlayerDeath", false, EventPriority.NORMAL);
        assertHandler("onPlayerJoin", false, EventPriority.NORMAL);
        assertHandler("onPlayerQuit", false, EventPriority.NORMAL);
    }

    private void assertHandler(String name, boolean ignoreCancelled, EventPriority priority) {
        Method found = null;
        for(Method method : PvpProtService.class.getMethods()) {
            if(method.getName().equals(name)) found = method;
        }
        assertTrue(found != null, name);
        EventHandler annotation = found.getAnnotation(EventHandler.class);
        assertTrue(annotation != null, name);
        assertEquals(ignoreCancelled, annotation.ignoreCancelled(), name);
        assertEquals(priority, annotation.priority(), name);
        assertNull(found.getAnnotation(Deprecated.class));
    }
}
