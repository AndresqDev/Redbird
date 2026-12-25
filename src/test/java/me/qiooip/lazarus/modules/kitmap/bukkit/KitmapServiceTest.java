package me.qiooip.lazarus.modules.kitmap.bukkit;

import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapClaims;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapCommands;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapMessages;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapScheduler;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapSettings;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapTimers;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapWorlds;
import me.qiooip.lazarus.modules.kitmap.support.FakeListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KitmapServiceTest {

    private FakeKitmapSettings settings;
    private FakeKitmapTimers timers;
    private FakeKitmapClaims claims;
    private FakeKitmapCommands commands;
    private FakeKitmapMessages messages;
    private FakeKitmapScheduler scheduler;
    private FakeKitmapWorlds worlds;
    private FakeListenerRegistrar listeners;
    private KitmapService service;
    private Player player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeKitmapSettings();
        this.timers = new FakeKitmapTimers();
        this.claims = new FakeKitmapClaims();
        this.commands = new FakeKitmapCommands();
        this.messages = new FakeKitmapMessages();
        this.scheduler = new FakeKitmapScheduler();
        this.worlds = new FakeKitmapWorlds();
        this.listeners = new FakeListenerRegistrar();
        this.service = new KitmapService(this.settings, this.timers, this.claims,
            this.commands, this.messages, this.scheduler, this.worlds, this.listeners);
        this.player = mock(Player.class);
    }

    @Test
    void disabledModeDoesNothingOnStartAndStop() {
        this.settings.kitmapModeEnabled = false;
        this.settings.clearItemsEnabled = true;
        this.service.start();
        this.service.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.scheduler.timers.isEmpty());
        assertEquals(0, this.timers.clearPvpProtectionsCalls);
    }

    @Test
    void enabledModeWithClearingSchedulesTaskClearsPvpAndRegistersListener() {
        this.settings.clearItemsEnabled = true;
        this.settings.clearItemsInterval = 15;
        this.service.start();
        assertEquals(1, this.scheduler.timers.size());
        FakeKitmapScheduler.Timer timer = this.scheduler.lastTimer();
        assertEquals(0L, timer.delayTicks);
        assertEquals(300L, timer.periodTicks);
        assertEquals(1, this.timers.clearPvpProtectionsCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertNotNull(timer.action);

        this.service.stop();
        assertTrue(timer.handle.cancelled);
        assertEquals(1, timer.handle.cancelCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, timer.handle.cancelCalls);
    }

    @Test
    void enabledModeWithoutClearingStillClearsPvpAndRegistersListener() {
        this.settings.clearItemsEnabled = false;
        this.service.start();
        assertTrue(this.scheduler.timers.isEmpty());
        assertEquals(1, this.timers.clearPvpProtectionsCalls);
        assertEquals(1, this.listeners.registered.size());
    }

    @Test
    void eventAnnotationsMatchLegacyContract() throws Exception {
        EventHandler drop = KitmapService.class.getMethod("onPlayerDropItem",
            PlayerDropItemEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(drop);
        assertTrue(drop.ignoreCancelled());
        assertEquals(org.bukkit.event.EventPriority.NORMAL, drop.priority());
        for(String name : Arrays.asList("onPlayerDeath", "onPlayerJoin", "onPlayerQuit")) {
            EventHandler handler = null;
            for(java.lang.reflect.Method method : KitmapService.class.getMethods()) {
                if(method.getName().equals(name)) {
                    handler = method.getAnnotation(EventHandler.class);
                }
            }
            assertNotNull(handler);
            assertEquals(false, handler.ignoreCancelled());
            assertEquals(org.bukkit.event.EventPriority.NORMAL, handler.priority());
        }
    }

    @Test
    void dropInSafezoneCancelledWithMessageOnlyWhenEnabled() {
        PlayerDropItemEvent event = mock(PlayerDropItemEvent.class);
        when(event.getPlayer()).thenReturn(this.player);
        this.claims.safezones.add(this.player);
        this.settings.disableItemDropInSafezone = true;

        this.service.onPlayerDropItem(event);

        verify(event).setCancelled(true);
        verify(this.player).sendMessage("PDENY");

        PlayerDropItemEvent allowedByFlag = mock(PlayerDropItemEvent.class);
        when(allowedByFlag.getPlayer()).thenReturn(this.player);
        this.settings.disableItemDropInSafezone = false;
        this.service.onPlayerDropItem(allowedByFlag);
        verify(allowedByFlag, never()).setCancelled(true);

        this.settings.disableItemDropInSafezone = true;
        this.claims.safezones.remove(this.player);
        PlayerDropItemEvent outside = mock(PlayerDropItemEvent.class);
        when(outside.getPlayer()).thenReturn(this.player);
        this.service.onPlayerDropItem(outside);
        verify(outside, never()).setCancelled(true);
    }

    @Test
    void deathDispatchesKillRewardCommandsForKillerWhenEnabled() {
        Player victim = mock(Player.class);
        Player killer = mock(Player.class);
        when(killer.getName()).thenReturn("Killer");
        when(victim.getKiller()).thenReturn(killer);
        PlayerDeathEvent event = mock(PlayerDeathEvent.class);
        when(event.getEntity()).thenReturn(victim);
        this.settings.killRewardEnabled = true;
        this.settings.killRewardCommands.addAll(Arrays.asList(
            "give <player> 1", "say killed by <player>"));

        this.service.onPlayerDeath(event);

        assertEquals(Arrays.asList("give Killer 1", "say killed by Killer"),
            this.commands.dispatched);
    }

    @Test
    void deathSkipsRewardWhenKillerMissingOrDisabled() {
        Player victim = mock(Player.class);
        Player killer = mock(Player.class);
        when(killer.getName()).thenReturn("Killer");
        PlayerDeathEvent event = mock(PlayerDeathEvent.class);
        when(event.getEntity()).thenReturn(victim);
        this.settings.killRewardCommands.add("give <player> 1");

        when(victim.getKiller()).thenReturn(null);
        this.service.onPlayerDeath(event);
        assertTrue(this.commands.dispatched.isEmpty());

        when(victim.getKiller()).thenReturn(killer);
        this.settings.killRewardEnabled = false;
        this.service.onPlayerDeath(event);
        assertTrue(this.commands.dispatched.isEmpty());
    }

    @Test
    void firstJoinTeleportsToConfiguredSpawnOrWorldSpawnAndReturningSkips() {
        PlayerJoinEvent event = mock(PlayerJoinEvent.class);
        when(event.getPlayer()).thenReturn(this.player);
        World world = mock(World.class);
        Location worldSpawn = new Location(world, 1, 2, 3);
        Location configured = new Location(world, 4, 5, 6);
        when(this.player.getWorld()).thenReturn(world);
        when(world.getSpawnLocation()).thenReturn(worldSpawn);
        when(this.player.hasPlayedBefore()).thenReturn(false);

        this.settings.normalSpawn = null;
        this.service.onPlayerJoin(event);
        verify(this.player).teleport(worldSpawn);

        org.mockito.Mockito.clearInvocations(this.player);
        this.settings.normalSpawn = configured;
        this.service.onPlayerJoin(event);
        verify(this.player).teleport(configured);

        org.mockito.Mockito.clearInvocations(this.player);
        when(this.player.hasPlayedBefore()).thenReturn(true);
        this.service.onPlayerJoin(event);
        verify(this.player, never()).teleport(org.mockito.ArgumentMatchers.any(Location.class));
    }

    @Test
    void quitCancelsTeleportTimer() {
        PlayerQuitEvent event = mock(PlayerQuitEvent.class);
        when(event.getPlayer()).thenReturn(this.player);
        this.service.onPlayerQuit(event);
        assertEquals(Collections.singletonList(this.player), this.timers.cancelledTeleports);
    }

    @Test
    void itemClearTaskSchedulesOneAsyncActionPerWorldAndRemovesOnlyItems() {
        this.settings.clearItemsEnabled = true;
        this.settings.clearItemsInterval = 2;
        World firstWorld = mock(World.class);
        World secondWorld = mock(World.class);
        Item dropped = mock(Item.class);
        Entity mob = mock(Entity.class);
        when(firstWorld.getEntities()).thenReturn(Arrays.asList(dropped, mob));
        when(secondWorld.getEntities()).thenReturn(Collections.emptyList());
        this.worlds.worlds.addAll(Arrays.asList(firstWorld, secondWorld));
        this.service.start();

        this.scheduler.lastTimer().action.run();

        assertEquals(2, this.scheduler.asyncActions.size());
        verify(dropped, never()).remove();
        this.scheduler.runAllAsync();
        verify(dropped).remove();
        verify(mob, never()).remove();
    }

    @Test
    void stopCancelsNoTimerWhenClearingWasDisabled() {
        this.settings.clearItemsEnabled = false;
        this.service.start();
        this.service.stop();
        assertNull(this.scheduler.timers.isEmpty() ? null : this.scheduler.lastTimer());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopWhenStartWasSkippedDoesNotUnregister() {
        this.settings.kitmapModeEnabled = false;
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());
    }
}
