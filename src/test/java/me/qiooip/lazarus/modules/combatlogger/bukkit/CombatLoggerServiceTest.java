package me.qiooip.lazarus.modules.combatlogger.bukkit;

import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerEvents;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerMetadata;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggers;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerEvents;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerMetadata;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerProtections;
import me.qiooip.lazarus.modules.combatlogger.support.FakeListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Method;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CombatLoggerServiceTest {

    private static final String BYPASS = "lazarus.combatlogger.bypass";

    private CombatLoggers loggers;
    private FakeCombatLoggerEvents events;
    private FakeCombatLoggerProtections protections;
    private FakeCombatLoggerMetadata metadata;
    private FakeListenerRegistrar listeners;
    private CombatLoggerService service;
    private Player player;
    private World world;
    private UUID uuid;

    @BeforeEach
    void setUp() {
        this.loggers = mock(CombatLoggers.class);
        this.events = new FakeCombatLoggerEvents();
        this.protections = new FakeCombatLoggerProtections();
        this.metadata = new FakeCombatLoggerMetadata();
        this.listeners = new FakeListenerRegistrar();
        this.service = new CombatLoggerService(this.loggers, this.events, this.protections,
            this.metadata, this.listeners);
        this.player = mock(Player.class);
        this.world = mock(World.class);
        this.uuid = UUID.randomUUID();
    }

    private void configureHealthyQuit(Player target) {
        when(target.getUniqueId()).thenReturn(this.uuid);
        when(target.getHealth()).thenReturn(20.0D);
        when(target.hasPermission(BYPASS)).thenReturn(false);
        when(target.getWorld()).thenReturn(this.world);
    }

    private void spawnLoggerFor(Player target, CombatLoggerHandle handle) {
        this.configureHealthyQuit(target);
        when(this.loggers.spawn(this.world, target)).thenReturn(handle);
        this.service.onPlayerQuit(new PlayerQuitEvent(target, "quit"));
    }

    @Test
    void startRegistersTypeThenListenerOnceAndStopRemovesLoggersClearsMapAndUnregisters() {
        this.service.start();
        this.service.start();
        verify(this.loggers, times(1)).registerType();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof CombatLoggerService);

        FakeCombatLoggerHandle first = new FakeCombatLoggerHandle();
        FakeCombatLoggerHandle second = new FakeCombatLoggerHandle();
        Player firstPlayer = mock(Player.class);
        Player secondPlayer = mock(Player.class);
        when(firstPlayer.getUniqueId()).thenReturn(UUID.randomUUID());
        when(secondPlayer.getUniqueId()).thenReturn(UUID.randomUUID());
        this.spawnLoggerFor(firstPlayer, first);
        when(this.loggers.spawn(this.world, secondPlayer)).thenReturn(second);
        this.configureHealthyQuit(secondPlayer);
        this.service.onPlayerQuit(new PlayerQuitEvent(secondPlayer, "quit"));

        this.service.stop();

        assertEquals(1, first.removeCalls);
        assertEquals(1, second.removeCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.service, this.listeners.unregistered.get(0));
        assertEquals(null, this.service.removeCombatLogger(firstPlayer.getUniqueId()));
        assertEquals(null, this.service.removeCombatLogger(secondPlayer.getUniqueId()));

        this.service.stop();
        assertEquals(1, first.removeCalls);
        assertEquals(1, second.removeCalls);
        assertEquals(1, this.listeners.unregistered.size());

        this.service.start();
        verify(this.loggers, times(2)).registerType();
        assertEquals(2, this.listeners.registered.size());
    }

    @Test
    void stopWhenNeverStartedDoesNotUnregisterOrRemoveAnything() {
        this.service.stop();

        assertTrue(this.listeners.unregistered.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void joinWithoutLoggerRemovesLoginMetadataOnly() {
        this.service.onPlayerJoin(new PlayerJoinEvent(this.player, ""));

        assertEquals(1, this.metadata.loginRemovals.size());
        assertSame(this.player, this.metadata.loginRemovals.get(0));
        assertTrue(this.metadata.hasChecks.isEmpty());
        verify(this.player, never()).setHealth(org.mockito.ArgumentMatchers.anyFloat());
        verify(this.player, never()).teleport(org.mockito.ArgumentMatchers.any(Location.class));
        verifyNoInteractions(this.loggers);
    }

    @Test
    void joinRestoresHealthLocationEffectsAndRemovesLoggerInLegacyOrder() {
        CombatLoggerMetadata mockMetadata = mock(CombatLoggerMetadata.class);
        CombatLoggerHandle handle = mock(CombatLoggerHandle.class);
        Player target = mock(Player.class);
        Location location = mock(Location.class);
        when(target.getUniqueId()).thenReturn(this.uuid);
        when(target.getHealth()).thenReturn(20.0D);
        when(target.hasPermission(BYPASS)).thenReturn(false);
        when(target.getWorld()).thenReturn(this.world);
        when(this.loggers.spawn(this.world, target)).thenReturn(handle);
        when(handle.getCombatLoggerHealth()).thenReturn(7.5F);
        when(handle.getCombatLoggerLocation()).thenReturn(location);
        when(target.teleport(location)).thenReturn(true);
        CombatLoggerService local = new CombatLoggerService(this.loggers, this.events,
            this.protections, mockMetadata, this.listeners);
        local.onPlayerQuit(new PlayerQuitEvent(target, "quit"));
        clearInvocations(mockMetadata, handle, target);

        local.onPlayerJoin(new PlayerJoinEvent(target, ""));

        InOrder order = inOrder(mockMetadata, handle, target);
        order.verify(mockMetadata).removeLoginLogoutMetadata(target);
        order.verify(handle).getCombatLoggerHealth();
        order.verify(target).setHealth(7.5F);
        order.verify(handle).getCombatLoggerLocation();
        order.verify(target).teleport(location);
        order.verify(handle).handleEffectChanges(target);
        order.verify(handle).removeCombatLogger();
        assertEquals(null, local.removeCombatLogger(this.uuid));

        clearInvocations(mockMetadata, handle, target);
        local.onPlayerJoin(new PlayerJoinEvent(target, ""));
        verify(mockMetadata).removeLoginLogoutMetadata(target);
        verifyNoInteractions(handle);
    }

    @Test
    void joinAfterExternalRemovalStillClearsLoginMetadataButSkipsRestore() {
        FakeCombatLoggerHandle handle = new FakeCombatLoggerHandle();
        this.spawnLoggerFor(this.player, handle);
        assertSame(handle, this.service.removeCombatLogger(this.uuid));
        assertEquals(null, this.service.removeCombatLogger(this.uuid));
        this.metadata.loginRemovals.clear();

        this.service.onPlayerJoin(new PlayerJoinEvent(this.player, ""));

        assertEquals(1, this.metadata.loginRemovals.size());
        assertEquals(0, handle.removeCalls);
        verify(this.player, never()).setHealth(org.mockito.ArgumentMatchers.anyFloat());
        verify(this.player, never()).teleport(org.mockito.ArgumentMatchers.any(Location.class));
    }

    @Test
    void quitSkipsEverythingWhenKickAllIsSet() {
        this.service.setKickAll(true);

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        verify(this.player, never()).getHealth();
        verify(this.player, never()).hasPermission(anyString());
        assertTrue(this.metadata.hasChecks.isEmpty());
        assertTrue(this.protections.calls.isEmpty());
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitSkipsWhenHealthIsZero() {
        when(this.player.getHealth()).thenReturn(0.0D);

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        verify(this.player).getHealth();
        verify(this.player, never()).hasPermission(anyString());
        assertTrue(this.metadata.hasChecks.isEmpty());
        assertTrue(this.protections.calls.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitSkipsWhenPlayerHasBypassPermission() {
        when(this.player.getHealth()).thenReturn(20.0D);
        when(this.player.hasPermission(BYPASS)).thenReturn(true);

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        verify(this.player).hasPermission(BYPASS);
        assertTrue(this.metadata.hasChecks.isEmpty());
        assertTrue(this.protections.calls.isEmpty());
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitConsumesLogoutMetadataAndSkipsLoggerAndAllLaterGuards() {
        when(this.player.getHealth()).thenReturn(20.0D);
        when(this.player.hasPermission(BYPASS)).thenReturn(false);
        this.metadata.logoutMetadata = true;

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        assertEquals(1, this.metadata.hasChecks.size());
        assertEquals(1, this.metadata.logoutRemovals.size());
        assertFalse(this.metadata.logoutMetadata);
        assertTrue(this.protections.calls.isEmpty());
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitShortCircuitsAtPvpProtection() {
        when(this.player.getHealth()).thenReturn(20.0D);
        when(this.player.hasPermission(BYPASS)).thenReturn(false);
        this.protections.pvpProtectionActive = true;

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        assertEquals(java.util.Collections.singletonList("pvp"), this.protections.calls);
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitShortCircuitsAtSotwProtectionAfterPvpCheck() {
        when(this.player.getHealth()).thenReturn(20.0D);
        when(this.player.hasPermission(BYPASS)).thenReturn(false);
        this.protections.underSotwProtection = true;

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        assertEquals(java.util.Arrays.asList("pvp", "sotw"), this.protections.calls);
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitShortCircuitsAtStaffModeOrVanishAfterSotwCheck() {
        when(this.player.getHealth()).thenReturn(20.0D);
        when(this.player.hasPermission(BYPASS)).thenReturn(false);
        this.protections.inStaffModeOrVanished = true;

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        assertEquals(java.util.Arrays.asList("pvp", "sotw", "staff"), this.protections.calls);
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitShortCircuitsAtSafezoneAfterAllOtherProtectionChecks() {
        when(this.player.getHealth()).thenReturn(20.0D);
        when(this.player.hasPermission(BYPASS)).thenReturn(false);
        this.protections.safezone = true;

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        assertEquals(java.util.Arrays.asList("pvp", "sotw", "staff", "safezone"),
            this.protections.calls);
        assertTrue(this.events.players.isEmpty());
        verifyNoInteractions(this.loggers);
    }

    @Test
    void quitDoesNotSpawnOrStoreWhenSpawnEventIsCancelled() {
        this.configureHealthyQuit(this.player);
        this.events.cancelled = true;

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        assertEquals(java.util.Collections.singletonList(this.player), this.events.players);
        verify(this.loggers, never()).spawn(this.world, this.player);
        assertEquals(null, this.service.removeCombatLogger(this.uuid));
    }

    @Test
    void quitSpawnsStoresAndReturnsHandleFromMap() {
        FakeCombatLoggerHandle handle = new FakeCombatLoggerHandle();
        this.configureHealthyQuit(this.player);
        when(this.loggers.spawn(this.world, this.player)).thenReturn(handle);

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player, "quit"));

        verify(this.loggers, times(1)).spawn(this.world, this.player);
        assertEquals(java.util.Collections.singletonList(this.player), this.events.players);
        assertSame(handle, this.service.removeCombatLogger(this.uuid));
        assertEquals(null, this.service.removeCombatLogger(this.uuid));
    }

    @Test
    void listenerAnnotationsMatchLegacyPrioritiesAndFlags() throws Exception {
        assertTrue(Listener.class.isAssignableFrom(CombatLoggerService.class));
        Method join = CombatLoggerService.class.getMethod("onPlayerJoin",
            PlayerJoinEvent.class);
        EventHandler joinAnnotation = join.getAnnotation(EventHandler.class);
        assertEquals(EventPriority.NORMAL, joinAnnotation.priority());
        assertFalse(joinAnnotation.ignoreCancelled());

        Method quit = CombatLoggerService.class.getMethod("onPlayerQuit",
            PlayerQuitEvent.class);
        EventHandler quitAnnotation = quit.getAnnotation(EventHandler.class);
        assertEquals(EventPriority.LOWEST, quitAnnotation.priority());
        assertFalse(quitAnnotation.ignoreCancelled());
    }
}
