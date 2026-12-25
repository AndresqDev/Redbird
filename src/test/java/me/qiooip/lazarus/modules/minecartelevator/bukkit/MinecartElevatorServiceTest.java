package me.qiooip.lazarus.modules.minecartelevator.bukkit;

import me.qiooip.lazarus.modules.minecartelevator.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorClaims;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorMessages;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorScheduler;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorSettings;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorTimers;
import me.qiooip.lazarus.modules.minecartelevator.support.TestElevatorGrid;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MinecartElevatorServiceTest {

    private FakeMinecartElevatorSettings settings;
    private FakeMinecartElevatorClaims claims;
    private FakeMinecartElevatorTimers timers;
    private FakeMinecartElevatorMessages messages;
    private FakeMinecartElevatorScheduler scheduler;
    private FakeListenerRegistrar listeners;
    private MinecartElevatorService service;
    private Player player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeMinecartElevatorSettings();
        this.claims = new FakeMinecartElevatorClaims();
        this.timers = new FakeMinecartElevatorTimers();
        this.messages = new FakeMinecartElevatorMessages();
        this.scheduler = new FakeMinecartElevatorScheduler();
        this.listeners = new FakeListenerRegistrar();
        this.service = new MinecartElevatorService(this.settings, this.claims, this.timers,
            this.messages, this.scheduler, this.listeners);
        this.player = mock(Player.class);
        when(this.player.getLocation()).thenReturn(mock(Location.class));
    }

    @Test
    void startStopRegistersAndUnregistersOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void eventAnnotationsMatchLegacyContract() throws Exception {
        for(String name : new String[] { "onVehicleEnter", "onVehicleExit" }) {
            Class<?> parameter = name.equals("onVehicleEnter")
                ? VehicleEnterEvent.class : VehicleExitEvent.class;
            EventHandler handler = MinecartElevatorService.class.getMethod(name, parameter)
                .getAnnotation(EventHandler.class);
            assertNotNull(handler);
            assertTrue(handler.ignoreCancelled());
            assertEquals(EventPriority.NORMAL, handler.priority());
        }
    }

    private Minecart minecartAt(Location location) {
        Minecart minecart = mock(Minecart.class);
        when(minecart.getLocation()).thenReturn(location);
        return minecart;
    }

    private VehicleEnterEvent enterEvent(Entity vehicle, Entity entered) {
        VehicleEnterEvent event = mock(VehicleEnterEvent.class);
        when(event.getVehicle()).thenReturn((org.bukkit.entity.Vehicle) vehicle);
        when(event.getEntered()).thenReturn(entered);
        return event;
    }

    @Test
    void enterIgnoredWhenDisabledWrongTypesNotSneakingOrNotFenceGate() {
        TestElevatorGrid grid = new TestElevatorGrid(10);
        grid.set(5, Material.FENCE_GATE);
        Minecart cart = this.minecartAt(grid.location(5));
        when(this.player.isSneaking()).thenReturn(true);

        this.settings.enabled = false;
        VehicleEnterEvent disabled = this.enterEvent(cart, this.player);
        this.service.onVehicleEnter(disabled);
        verify(disabled, never()).setCancelled(true);

        this.settings.enabled = true;
        VehicleEnterEvent wrongEntered = this.enterEvent(cart, mock(Entity.class));
        this.service.onVehicleEnter(wrongEntered);
        verify(wrongEntered, never()).setCancelled(true);

        when(this.player.isSneaking()).thenReturn(false);
        VehicleEnterEvent notSneaking = this.enterEvent(cart, this.player);
        this.service.onVehicleEnter(notSneaking);
        verify(notSneaking, never()).setCancelled(true);

        when(this.player.isSneaking()).thenReturn(true);
        grid.set(5, Material.STONE);
        VehicleEnterEvent notGate = this.enterEvent(cart, this.player);
        this.service.onVehicleEnter(notGate);
        verify(notGate, never()).setCancelled(true);
    }

    @Test
    void enterCancelsAndTeleportsToValidLocationAbove() {
        TestElevatorGrid grid = new TestElevatorGrid(10);
        grid.set(5, Material.FENCE_GATE);
        grid.set(6, Material.STONE);
        grid.set(7, Material.AIR);
        grid.set(8, Material.AIR);
        Minecart cart = this.minecartAt(grid.location(5));
        when(this.player.isSneaking()).thenReturn(true);
        VehicleEnterEvent event = this.enterEvent(cart, this.player);

        this.service.onVehicleEnter(event);

        verify(event).setCancelled(true);
        ArgumentCaptor<Location> destination = ArgumentCaptor.forClass(Location.class);
        verify(this.player).teleport(destination.capture());
        assertEquals(7.0, destination.getValue().getY(), 0.0);
        assertTrue(destination.getValue().getX() == 0.5);
        assertTrue(destination.getValue().getZ() == 0.5);
    }

    @Test
    void ownClaimAndCombatGuardsSendMessagesWithoutTeleporting() {
        TestElevatorGrid grid = new TestElevatorGrid(10);
        grid.set(5, Material.FENCE_GATE);
        grid.set(6, Material.STONE);
        grid.set(7, Material.AIR);
        grid.set(8, Material.AIR);
        Minecart cart = this.minecartAt(grid.location(5));
        when(this.player.isSneaking()).thenReturn(true);

        this.settings.ownClaimOnly = true;
        this.claims.ownClaim = false;
        VehicleEnterEvent claimDenied = this.enterEvent(cart, this.player);
        this.service.onVehicleEnter(claimDenied);
        verify(claimDenied).setCancelled(true);
        verify(this.player).sendMessage("POWN");

        this.settings.ownClaimOnly = false;
        this.settings.disabledInCombat = true;
        this.timers.combatTagged = true;
        VehicleEnterEvent combatDenied = this.enterEvent(cart, this.player);
        this.service.onVehicleEnter(combatDenied);
        verify(combatDenied).setCancelled(true);
        verify(this.player).sendMessage("PCOMBAT");
        verify(this.player, never()).teleport(any(Location.class));
    }

    @Test
    void noValidLocationSendsMessageWithoutTeleporting() {
        TestElevatorGrid grid = new TestElevatorGrid(10);
        grid.set(5, Material.FENCE_GATE);
        Minecart cart = this.minecartAt(grid.location(5));
        when(this.player.isSneaking()).thenReturn(true);
        VehicleEnterEvent event = this.enterEvent(cart, this.player);

        this.service.onVehicleEnter(event);

        verify(event).setCancelled(true);
        verify(this.player).sendMessage("PNOLOC");
        verify(this.player, never()).teleport(any(Location.class));
    }

    @Test
    void disabledCombatFlagAllowsTaggedPlayerTeleport() {
        TestElevatorGrid grid = new TestElevatorGrid(10);
        grid.set(5, Material.FENCE_GATE);
        grid.set(6, Material.STONE);
        grid.set(7, Material.AIR);
        grid.set(8, Material.AIR);
        Minecart cart = this.minecartAt(grid.location(5));
        when(this.player.isSneaking()).thenReturn(true);
        this.settings.disabledInCombat = false;
        this.timers.combatTagged = true;
        VehicleEnterEvent event = this.enterEvent(cart, this.player);

        this.service.onVehicleEnter(event);

        verify(this.player).teleport(any(Location.class));
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void exitSchedulesSyncTeleportAndIgnoresDisabledOrNonGate() {
        TestElevatorGrid grid = new TestElevatorGrid(10);
        grid.set(5, Material.FENCE_GATE);
        grid.set(6, Material.STONE);
        grid.set(7, Material.AIR);
        grid.set(8, Material.AIR);
        Minecart cart = this.minecartAt(grid.location(5));
        VehicleExitEvent event = mock(VehicleExitEvent.class);
        when(event.getVehicle()).thenReturn(cart);
        when(event.getExited()).thenReturn(this.player);

        this.service.onVehicleExit(event);

        assertEquals(1, this.scheduler.syncActions.size());
        verify(this.player, never()).teleport(any(Location.class));
        this.scheduler.runAllSync();
        ArgumentCaptor<Location> destination = ArgumentCaptor.forClass(Location.class);
        verify(this.player).teleport(destination.capture());
        assertEquals(7.0, destination.getValue().getY(), 0.0);

        this.scheduler.syncActions.clear();
        this.settings.enabled = false;
        this.service.onVehicleExit(event);
        assertTrue(this.scheduler.syncActions.isEmpty());

        this.settings.enabled = true;
        grid.set(5, Material.STONE);
        this.service.onVehicleExit(event);
        assertTrue(this.scheduler.syncActions.isEmpty());
        assertFalse(this.scheduler.syncActions.size() > 0);
    }
}
