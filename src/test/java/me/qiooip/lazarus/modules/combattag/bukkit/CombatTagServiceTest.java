package me.qiooip.lazarus.modules.combattag.bukkit;

import me.qiooip.lazarus.modules.combattag.api.CombatTagAttackers;
import me.qiooip.lazarus.modules.combattag.api.CombatTagClock;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessage;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessages;
import me.qiooip.lazarus.modules.combattag.api.CombatTagSettings;
import me.qiooip.lazarus.modules.combattag.api.CombatTagTimers;
import me.qiooip.lazarus.modules.combattag.support.FakeListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CombatTagServiceTest {

    private CombatTagSettings settings;
    private CombatTagTimers timers;
    private CombatTagAttackers attackers;
    private CombatTagClock clock;
    private CombatTagMessages messages;
    private FakeListenerRegistrar listeners;
    private CombatTagService service;
    private Player player;
    private Player attacker;
    private Set<Player> active;
    private long now;

    @BeforeEach
    void setUp() {
        this.settings = mock(CombatTagSettings.class);
        this.timers = mock(CombatTagTimers.class);
        this.attackers = mock(CombatTagAttackers.class);
        this.clock = mock(CombatTagClock.class);
        this.messages = mock(CombatTagMessages.class);
        this.listeners = new FakeListenerRegistrar();
        this.service = new CombatTagService(this.settings, this.timers, this.attackers,
            this.clock, this.messages, this.listeners);
        this.player = mock(Player.class);
        this.attacker = mock(Player.class);
        this.active = new HashSet<>();
        this.now = 1000L;
        when(this.player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes("p".getBytes()));
        when(this.attacker.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes("a".getBytes()));
        when(this.clock.currentTimeMillis()).thenAnswer(i -> this.now);
        when(this.timers.isActive(any(Player.class))).thenAnswer(i -> this.active.contains(i.getArgument(0)));
        doAnswer(i -> this.active.add(i.getArgument(0))).when(this.timers).activate(any(Player.class));
        doAnswer(i -> this.active.remove(i.getArgument(0))).when(this.timers).cancel(any(Player.class));
        when(this.messages.prefix()).thenReturn("P");
        when(this.messages.message(any(CombatTagMessage.class))).thenAnswer(i ->
            i.<CombatTagMessage>getArgument(0).name());
        doAnswer(i -> null).when(this.player).sendMessage(anyString());
        when(this.settings.disabledCommands()).thenReturn(Arrays.asList("/spawn", "/tp"));
    }

    @Test
    void startRegisterStopUnregisterAndClear() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void damageTagsAttackerAndVictimAndIgnoresGuards() {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getEntity()).thenReturn(this.player);
        when(event.getCause()).thenReturn(DamageCause.ENTITY_ATTACK);
        when(this.attackers.getAttacker(event)).thenReturn(this.attacker);
        this.service.onEntityDamageByEntity(event);
        verify(this.timers).activate(this.attacker);
        verify(this.timers).activate(this.player);

    }

    @Test
    void deadAttackerAndSelfFallAreIgnored() {
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getEntity()).thenReturn(this.player);
        when(this.attackers.getAttacker(event)).thenReturn(this.attacker);
        when(this.attacker.isDead()).thenReturn(true);
        this.service.onEntityDamageByEntity(event);
        verify(this.timers, never()).activate(any(Player.class));

        EntityDamageByEntityEvent selfFall = mock(EntityDamageByEntityEvent.class);
        when(selfFall.getEntity()).thenReturn(this.player);
        when(selfFall.getCause()).thenReturn(DamageCause.FALL);
        when(this.attacker.isDead()).thenReturn(false);
        when(this.attackers.getAttacker(selfFall)).thenReturn(this.player);
        this.service.onEntityDamageByEntity(selfFall);
        verify(this.timers, never()).activate(this.player);
    }

    @Test
    void commandsDeniedOnlyWhenActiveAndMatchingPrefix() {
        PlayerCommandPreprocessEvent untagged = new PlayerCommandPreprocessEvent(this.player, "/SPAWN now", Collections.emptySet());
        this.service.onPlayerCommandPreprocess(untagged);
        assertFalse(untagged.isCancelled());

        this.active.add(this.player);
        PlayerCommandPreprocessEvent blocked = new PlayerCommandPreprocessEvent(this.player, "/SPAWN now", Collections.emptySet());
        this.service.onPlayerCommandPreprocess(blocked);
        assertTrue(blocked.isCancelled());
        PlayerCommandPreprocessEvent allowed = new PlayerCommandPreprocessEvent(this.player, "/help", Collections.emptySet());
        this.service.onPlayerCommandPreprocess(allowed);
        assertFalse(allowed.isCancelled());
    }

    @Test
    void blockBreakAndPlaceFollowSettings() {
        Block block = mock(Block.class);
        this.active.add(this.player);
        when(this.settings.breakBlocks()).thenReturn(false);
        BlockBreakEvent deniedBreak = new BlockBreakEvent(block, this.player);
        this.service.onBlockBreak(deniedBreak);
        assertTrue(deniedBreak.isCancelled());

        when(this.settings.breakBlocks()).thenReturn(true);
        BlockBreakEvent allowedBreak = new BlockBreakEvent(block, this.player);
        this.service.onBlockBreak(allowedBreak);
        assertFalse(allowedBreak.isCancelled());

        when(this.settings.placeBlocks()).thenReturn(false);
        BlockPlaceEvent deniedPlace = new BlockPlaceEvent(block, mock(org.bukkit.block.BlockState.class),
            block, mock(ItemStack.class), this.player, true);
        this.service.onBlockPlace(deniedPlace);
        assertTrue(deniedPlace.isCancelled());

        when(this.settings.placeBlocks()).thenReturn(true);
        BlockPlaceEvent allowedPlace = new BlockPlaceEvent(block, mock(org.bukkit.block.BlockState.class),
            block, mock(ItemStack.class), this.player, true);
        this.service.onBlockPlace(allowedPlace);
        assertFalse(allowedPlace.isCancelled());
    }

    @Test
    void enderChestInteractionRequiresFlagActiveAndBlockType() {
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.ENDER_CHEST);
        when(this.settings.disableEnderchests()).thenReturn(true);
        PlayerInteractEvent untagged = new PlayerInteractEvent(this.player, Action.RIGHT_CLICK_BLOCK,
            mock(ItemStack.class), block, org.bukkit.block.BlockFace.UP);
        this.service.onPlayerInteract(untagged);
        assertFalse(untagged.isCancelled());

        this.active.add(this.player);
        PlayerInteractEvent denied = new PlayerInteractEvent(this.player, Action.RIGHT_CLICK_BLOCK,
            mock(ItemStack.class), block, org.bukkit.block.BlockFace.UP);
        this.service.onPlayerInteract(denied);
        assertTrue(denied.isCancelled());

        PlayerInteractEvent left = new PlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK,
            mock(ItemStack.class), block, org.bukkit.block.BlockFace.UP);
        this.service.onPlayerInteract(left);
        assertFalse(left.isCancelled());
    }

    @Test
    void endPortalDeniesAndThrottlesMessageForThreeSeconds() {
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
        Location location = new Location(world, 0, 64, 0);
        this.active.add(this.player);
        when(this.settings.disableEndEntry()).thenReturn(true);
        PlayerPortalEvent first = new PlayerPortalEvent(this.player, location, location,
            null,
            TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(first);
        assertTrue(first.isCancelled());

        this.now = 3999L;
        PlayerPortalEvent throttled = new PlayerPortalEvent(this.player, location, location, null,
            TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(throttled);
        assertTrue(throttled.isCancelled());

        this.now = 4000L;
        PlayerPortalEvent again = new PlayerPortalEvent(this.player, location, location, null,
            TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(again);
        assertTrue(again.isCancelled());
        verify(this.player, times(2)).sendMessage("PCOMBAT_TAG_END_PORTAL_TELEPORT_DENY");
    }

    @Test
    void portalGuardsAndRespawnCancel() {
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
        Location location = new Location(world, 0, 64, 0);
        when(this.settings.disableEndEntry()).thenReturn(true);
        PlayerPortalEvent nether = new PlayerPortalEvent(this.player, location, location, null,
            TeleportCause.NETHER_PORTAL);
        this.active.add(this.player);
        this.service.onPlayerPortal(nether);
        assertFalse(nether.isCancelled());

        PlayerRespawnEvent respawn = new PlayerRespawnEvent(this.player, location, false);
        this.service.onPlayerRespawn(respawn);
        verify(this.timers).cancel(this.player);
        assertFalse(this.active.contains(this.player));
    }
}
