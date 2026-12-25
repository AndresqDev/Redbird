package me.qiooip.lazarus.modules.logout.bukkit;

import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import me.qiooip.lazarus.modules.logout.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutMessages;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutTimers;
import me.qiooip.lazarus.modules.logout.support.TestLogoutPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class LogoutServiceTest {

    private FakeLogoutMessages messages;
    private FakeLogoutTimers timers;
    private FakeListenerRegistrar listeners;
    private LogoutService service;
    private TestLogoutPlayer player;
    private World world;

    @BeforeEach
    void setUp() {
        this.messages = new FakeLogoutMessages();
        this.timers = new FakeLogoutTimers();
        this.listeners = new FakeListenerRegistrar();
        this.service = new LogoutService(this.messages, this.timers, this.listeners);
        this.player = new TestLogoutPlayer("Player");
        this.world = mock(World.class);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        LogoutService failed = new LogoutService(this.messages, this.timers, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void apiDelegatesToTimers() {
        assertFalse(this.service.isActive(this.player.asPlayer()));
        this.service.activate(this.player.asPlayer());
        assertTrue(this.service.isActive(this.player.asPlayer()));
        this.service.cancel(this.player.asPlayer());
        assertFalse(this.service.isActive(this.player.asPlayer()));
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.activated);
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.cancelled);
    }

    @Test
    void moveInactiveOrSameBlockDoesNotCancelOrMessage() {
        Location from = new Location(this.world, 10.2, 64, 20.7);
        Location to = new Location(this.world, 11.9, 70, 21.1);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player.asPlayer(), from, to));
        assertTrue(this.timers.cancelled.isEmpty());
        assertTrue(this.player.messages().isEmpty());

        this.timers.active.add(this.player.asPlayer());
        Location sameFrom = new Location(this.world, 10.2, 64, 20.7);
        Location sameTo = new Location(this.world, 10.9, 90, 20.1);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player.asPlayer(), sameFrom, sameTo));
        assertTrue(this.timers.cancelled.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void moveAcrossBlockBoundaryCancelsWithMessage() {
        this.timers.active.add(this.player.asPlayer());
        Location from = new Location(this.world, 10.9, 64, 20.9);
        Location toX = new Location(this.world, 11.0, 64, 20.9);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player.asPlayer(), from, toX));
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.cancelled);
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_TELEPORT_CANCELLED_MOVED),
            this.player.messages());
        assertFalse(this.timers.active.contains(this.player.asPlayer()));

        this.timers.cancelled.clear();
        this.player.clearMessages();
        this.timers.active.add(this.player.asPlayer());
        Location toZ = new Location(this.world, 10.9, 64, 21.0);
        this.service.onPlayerMove(new PlayerMoveEvent(this.player.asPlayer(), from, toZ));
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.cancelled);
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_TELEPORT_CANCELLED_MOVED),
            this.player.messages());
    }

    @Test
    void teleportInactiveOrSameBlockDoesNotCancelAndDifferentBlockCancels() {
        Location from = new Location(this.world, 10.2, 64, 20.7);
        Location different = new Location(this.world, 50.0, 64, 20.7);
        this.service.onPlayerTeleport(new PlayerTeleportEvent(this.player.asPlayer(), from, different));
        assertTrue(this.timers.cancelled.isEmpty());
        assertTrue(this.player.messages().isEmpty());

        this.timers.active.add(this.player.asPlayer());
        Location same = new Location(this.world, 10.9, 70, 20.1);
        this.service.onPlayerTeleport(new PlayerTeleportEvent(this.player.asPlayer(), from, same));
        assertTrue(this.timers.cancelled.isEmpty());
        assertTrue(this.player.messages().isEmpty());

        this.service.onPlayerTeleport(new PlayerTeleportEvent(this.player.asPlayer(), from, different));
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.cancelled);
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_TELEPORT_CANCELLED_MOVED),
            this.player.messages());
    }

    @Test
    void damageOnlyCancelsActivePlayersAndDoesNotCancelEvent() {
        EntityDamageEvent nonPlayer = new EntityDamageEvent(mock(Entity.class),
            EntityDamageEvent.DamageCause.FALL, 1.0D);
        this.service.onPlayerDamage(nonPlayer);
        assertTrue(this.timers.cancelled.isEmpty());

        EntityDamageEvent inactive = new EntityDamageEvent(this.player.asPlayer(),
            EntityDamageEvent.DamageCause.FALL, 1.0D);
        this.service.onPlayerDamage(inactive);
        assertTrue(this.timers.cancelled.isEmpty());
        assertTrue(this.player.messages().isEmpty());

        this.timers.active.add(this.player.asPlayer());
        EntityDamageEvent active = new EntityDamageEvent(this.player.asPlayer(),
            EntityDamageEvent.DamageCause.FALL, 1.0D);
        this.service.onPlayerDamage(active);
        assertFalse(active.isCancelled());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.cancelled);
        assertEquals(Collections.singletonList("P" + LogoutMessage.LOGOUT_TELEPORT_CANCELLED_DAMAGED),
            this.player.messages());
    }

    @Test
    void quitCancelsOnlyActivePlayersWithoutMessage() {
        this.service.onPlayerQuit(new PlayerQuitEvent(this.player.asPlayer(), "quit"));
        assertTrue(this.timers.cancelled.isEmpty());
        assertTrue(this.player.messages().isEmpty());

        this.timers.active.add(this.player.asPlayer());
        this.service.onPlayerQuit(new PlayerQuitEvent(this.player.asPlayer(), "quit"));
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.timers.cancelled);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void eventHandlerAnnotationsMatchLegacy() throws Exception {
        Method move = LogoutService.class.getMethod("onPlayerMove", PlayerMoveEvent.class);
        Method teleport = LogoutService.class.getMethod("onPlayerTeleport", PlayerTeleportEvent.class);
        Method damage = LogoutService.class.getMethod("onPlayerDamage", EntityDamageEvent.class);
        Method quit = LogoutService.class.getMethod("onPlayerQuit", PlayerQuitEvent.class);

        assertEquals(true, move.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(true, teleport.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(true, damage.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(false, quit.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(EventPriority.NORMAL, move.getAnnotation(EventHandler.class).priority());
        assertEquals(EventPriority.NORMAL, quit.getAnnotation(EventHandler.class).priority());
    }
}
