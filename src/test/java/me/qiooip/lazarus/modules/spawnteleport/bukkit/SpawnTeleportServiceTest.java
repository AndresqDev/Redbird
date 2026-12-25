package me.qiooip.lazarus.modules.spawnteleport.bukkit;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportProfiles;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportMessages;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportProfiles;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportSettings;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportTimers;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpawnTeleportServiceTest {

    private FakeSpawnTeleportSettings settings;
    private FakeSpawnTeleportProfiles profiles;
    private FakeSpawnTeleportTimers timers;
    private FakeSpawnTeleportMessages messages;
    private FakeListenerRegistrar listeners;
    private SpawnTeleportService service;
    private Player player;
    private World world;
    private Location spawn;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSpawnTeleportSettings();
        this.profiles = new FakeSpawnTeleportProfiles();
        this.timers = new FakeSpawnTeleportTimers();
        this.messages = new FakeSpawnTeleportMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new SpawnTeleportService(this.settings, this.profiles, this.timers,
            this.messages, this.listeners);
        this.player = mock(Player.class);
        this.world = mock(World.class);
        this.spawn = new Location(this.world, 10.5, 64.0, 20.5);
        this.settings.spawns.put(World.Environment.NORMAL, this.spawn);
        when(this.player.getWorld()).thenReturn(this.world);
        when(this.world.getName()).thenReturn("world");
        doAnswer(invocation -> null).when(this.player).sendMessage(anyString());
    }

    @Test
    void startStopRegistersAndUnregistersListenerOnlyOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void eventAnnotationsMatchLegacyContract() throws Exception {
        this.assertIgnoredCancelled("onPlayerMove", PlayerMoveEvent.class);
        this.assertIgnoredCancelled("onPlayerTeleport", PlayerTeleportEvent.class);
        this.assertIgnoredCancelled("onEntityDamage", EntityDamageEvent.class);
    }

    private void assertIgnoredCancelled(String name, Class<?> parameter) throws Exception {
        EventHandler handler = SpawnTeleportService.class.getMethod(name, parameter)
            .getAnnotation(EventHandler.class);
        assertNotNull(handler);
        assertTrue(handler.ignoreCancelled());
        assertEquals(org.bukkit.event.EventPriority.NORMAL, handler.priority());
    }

    @Test
    void creditsWithoutCreditsSendsMessageBeforeSpawnOrActiveChecks() {
        this.profiles.setCredits(this.player, 0);
        this.settings.spawns.clear();
        this.timers.active.add(this.player);
        this.service.startSpawnCreditsTeleport(this.player);
        verify(this.player).sendMessage("PSPAWN_CREDITS_NOT_ENOUGH_CREDITS");
        assertTrue(this.timers.activations.isEmpty());
        assertEquals(1, this.profiles.profileRequests);
    }

    @Test
    void creditsTeleportActivatesAndCallbackDecrementsAndReportsRemaining() {
        this.profiles.setCredits(this.player, 2);
        this.settings.spawnCreditsDelay = 10;
        this.service.startSpawnCreditsTeleport(this.player);
        assertEquals(1, this.timers.activations.size());
        FakeSpawnTeleportTimers.Activation activation = this.timers.activations.get(0);
        assertSame(this.player, activation.player);
        assertEquals(10, activation.delay);
        assertSame(this.spawn, activation.location);
        assertNotNull(activation.callable);
        verify(this.player).sendMessage("Pstarted:10");
        assertTrue(this.timers.active.contains(this.player));

        this.timers.fire(activation);

        assertEquals(1, this.profiles.credits(this.player));
        assertEquals(1, this.profiles.decrementCount(this.player));
        verify(this.player).sendMessage("Pcredits:1");
        assertEquals(1, this.profiles.profileRequests);
    }

    @Test
    void creditsCallbackKeepsProfileCapturedAtStart() {
        SpawnTeleportProfiles mockProfiles = mock(SpawnTeleportProfiles.class);
        SpawnTeleportProfiles.Profile profile = mock(SpawnTeleportProfiles.Profile.class);
        when(mockProfiles.profile(this.player)).thenReturn(profile);
        when(profile.spawnCredits()).thenReturn(3, 2);
        SpawnTeleportService custom = new SpawnTeleportService(this.settings, mockProfiles,
            this.timers, this.messages, this.listeners);
        this.settings.spawnCreditsDelay = 7;

        custom.startSpawnCreditsTeleport(this.player);
        this.timers.fire(this.timers.activations.get(0));

        verify(mockProfiles, times(1)).profile(this.player);
        verify(profile, times(2)).spawnCredits();
        verify(profile).decrementSpawnCredits();
        verify(this.player).sendMessage("Pcredits:2");
    }

    @Test
    void kitmapTeleportUsesKitmapDelayAndNoCallback() {
        this.settings.kitmapDelay = 5;
        this.service.startKitmapSpawnTeleport(this.player);
        assertEquals(1, this.timers.activations.size());
        FakeSpawnTeleportTimers.Activation activation = this.timers.activations.get(0);
        assertEquals(5, activation.delay);
        assertSame(this.spawn, activation.location);
        assertEquals(null, activation.callable);
        verify(this.player).sendMessage("Pstarted:5");
        assertEquals(0, this.profiles.profileRequests);
    }

    @Test
    void missingNormalSpawnSendsWorldMessageBeforeActiveCheckAndDoesNotActivate() {
        this.settings.spawns.clear();
        this.timers.active.add(this.player);
        this.profiles.setCredits(this.player, 2);
        this.service.startSpawnCreditsTeleport(this.player);
        verify(this.player).sendMessage("Pmissing:world");
        assertTrue(this.timers.activations.isEmpty());
        this.service.startKitmapSpawnTeleport(this.player);
        assertTrue(this.timers.activations.isEmpty());
        verify(this.player, times(2)).sendMessage("Pmissing:world");
    }

    @Test
    void alreadyTeleportingSendsMessageAndDoesNotActivateAgain() {
        this.profiles.setCredits(this.player, 2);
        this.timers.active.add(this.player);
        this.service.startSpawnCreditsTeleport(this.player);
        verify(this.player).sendMessage("PSPAWN_ALREADY_TELEPORTING");
        assertTrue(this.timers.activations.isEmpty());
        this.service.startKitmapSpawnTeleport(this.player);
        assertTrue(this.timers.activations.isEmpty());
        verify(this.player, times(2)).sendMessage("PSPAWN_ALREADY_TELEPORTING");
    }

    @Test
    void moveCancelsOnlyWhenBlockCoordinatesChangeAndTimerActive() {
        Location same = new Location(this.world, 1.2, 64.0, 2.8);
        Location sameBlockOtherY = new Location(this.world, 1.9, 70.0, 2.1);
        Location movedX = new Location(this.world, 2.0, 64.0, 2.8);
        Location movedZ = new Location(this.world, 1.2, 64.0, 3.0);

        this.timers.active.add(this.player);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player, same, sameBlockOtherY));
        assertTrue(this.timers.cancelled.isEmpty());
        verify(this.player, never()).sendMessage(anyString());

        this.service.onPlayerMove(new PlayerMoveEvent(this.player, same, movedX));
        assertEquals(Collections.singletonList(this.player), this.timers.cancelled);
        verify(this.player).sendMessage("PSPAWN_TELEPORT_CANCELLED_MOVED");

        this.timers.cancelled.clear();
        this.timers.active.add(this.player);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player, same, movedZ));
        assertEquals(Collections.singletonList(this.player), this.timers.cancelled);

        this.timers.cancelled.clear();
        this.timers.active.remove(this.player);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player, same, movedX));
        assertTrue(this.timers.cancelled.isEmpty());
    }

    @Test
    void teleportEventUsesSameMovementCancellation() {
        Location from = new Location(this.world, 1.2, 64.0, 2.8);
        Location sameBlock = new Location(this.world, 1.9, 65.0, 2.1);
        Location moved = new Location(this.world, 2.0, 64.0, 2.8);
        this.timers.active.add(this.player);

        this.service.onPlayerTeleport(new PlayerTeleportEvent(this.player, from, sameBlock));
        assertTrue(this.timers.cancelled.isEmpty());

        this.service.onPlayerTeleport(new PlayerTeleportEvent(this.player, from, moved));
        assertEquals(Collections.singletonList(this.player), this.timers.cancelled);
        verify(this.player).sendMessage("PSPAWN_TELEPORT_CANCELLED_MOVED");
    }

    @Test
    void damageCancelsForActivePlayersAndIgnoresOthers() {
        Entity nonPlayer = mock(Entity.class);
        this.service.onEntityDamage(new EntityDamageEvent(nonPlayer, DamageCause.FALL, 1));
        assertTrue(this.timers.cancelled.isEmpty());

        this.service.onEntityDamage(new EntityDamageEvent(this.player, DamageCause.FALL, 1));
        assertTrue(this.timers.cancelled.isEmpty());
        verify(this.player, never()).sendMessage(anyString());

        this.timers.active.add(this.player);
        this.service.onEntityDamage(new EntityDamageEvent(this.player, DamageCause.FALL, 1));
        assertEquals(Collections.singletonList(this.player), this.timers.cancelled);
        assertFalse(this.timers.active.contains(this.player));
        verify(this.player).sendMessage("PSPAWN_TELEPORT_CANCELLED_DAMAGE");
    }
}
