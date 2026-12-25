package me.qiooip.lazarus.modules.portal.bukkit;

import me.qiooip.lazarus.modules.portal.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.portal.support.FakePortalClaims;
import me.qiooip.lazarus.modules.portal.support.FakePortalSettings;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.TravelAgent;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PortalServiceTest {

    private FakePortalSettings settings;
    private FakePortalClaims claims;
    private FakeListenerRegistrar listeners;
    private PortalService service;
    private Player player;
    private World normalWorld;
    private World netherWorld;
    private World endWorld;
    private World targetWorld;
    private Location targetSpawn;

    @BeforeEach
    void setUp() {
        this.settings = new FakePortalSettings();
        this.claims = new FakePortalClaims();
        this.listeners = new FakeListenerRegistrar();
        this.service = new PortalService(this.settings, this.claims, this.listeners);
        this.player = mock(Player.class);
        this.normalWorld = world(Environment.NORMAL);
        this.netherWorld = world(Environment.NETHER);
        this.endWorld = world(Environment.THE_END);
        this.targetWorld = world(Environment.NORMAL);
        this.targetSpawn = new Location(this.targetWorld, 7.0, 64.0, 8.0);
        when(this.targetWorld.getSpawnLocation()).thenReturn(this.targetSpawn);
    }

    private static World world(Environment environment) {
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(environment);
        return world;
    }

    private PlayerPortalEvent event(World fromWorld, World toWorld, Location from, Location to,
                                    TeleportCause cause) {
        if(from != null) {
            from.setWorld(fromWorld);
        }
        if(to == null) {
            to = new Location(toWorld, 1, 64, 1);
        } else {
            to.setWorld(toWorld);
        }
        return new PlayerPortalEvent(this.player, from == null
            ? new Location(fromWorld, 1, 64, 1) : from, to, mock(TravelAgent.class), cause);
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
        EventHandler nether = PortalService.class.getMethod("onNetherPortal",
            PlayerPortalEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(nether);
        assertTrue(nether.ignoreCancelled());
        assertEquals(EventPriority.LOWEST, nether.priority());
        EventHandler playerPortal = PortalService.class.getMethod("onPlayerPortal",
            PlayerPortalEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(playerPortal);
        assertTrue(playerPortal.ignoreCancelled());
        assertEquals(EventPriority.HIGHEST, playerPortal.priority());
    }

    @Test
    void translationDisabledOrNonNetherCauseLeavesEventUntouched() {
        Location from = new Location(this.normalWorld, 100, 64, 200);
        PlayerPortalEvent event = this.event(this.normalWorld, this.targetWorld, from, null,
            TeleportCause.NETHER_PORTAL);
        this.settings.translationEnabled = false;
        this.service.onNetherPortal(event);
        assertEquals(1.0, event.getTo().getX(), 0.0);
        assertEquals(1.0, event.getTo().getZ(), 0.0);

        this.settings.translationEnabled = true;
        PlayerPortalEvent endPortal = this.event(this.normalWorld, this.targetWorld, from, null,
            TeleportCause.END_PORTAL);
        this.service.onNetherPortal(endPortal);
        assertEquals(1.0, endPortal.getTo().getX(), 0.0);
        assertEquals(1.0, endPortal.getTo().getZ(), 0.0);
    }

    @Test
    void normalTranslationDividesXAndZAndCopiesFromKeepingYAndTargetWorld() {
        Location from = new Location(this.normalWorld, 100, 65, 200);
        PlayerPortalEvent event = this.event(this.normalWorld, this.targetWorld, from, null,
            TeleportCause.NETHER_PORTAL);

        this.service.onNetherPortal(event);

        assertEquals(50.0, event.getTo().getX(), 0.0);
        assertEquals(65.0, event.getTo().getY(), 0.0);
        assertEquals(100.0, event.getTo().getZ(), 0.0);
        assertSame(this.targetWorld, event.getTo().getWorld());
        assertEquals(100.0, from.getX(), 0.0);
        assertEquals(200.0, from.getZ(), 0.0);
    }

    @Test
    void netherTranslationMultipliesXAndZKeepingYAndTargetWorld() {
        Location from = new Location(this.netherWorld, 10, 64, 20);
        PlayerPortalEvent event = this.event(this.netherWorld, this.targetWorld, from, null,
            TeleportCause.NETHER_PORTAL);
        this.settings.translationValue = 3;

        this.service.onNetherPortal(event);

        assertEquals(30.0, event.getTo().getX(), 0.0);
        assertEquals(64.0, event.getTo().getY(), 0.0);
        assertEquals(60.0, event.getTo().getZ(), 0.0);
        assertSame(this.targetWorld, event.getTo().getWorld());
    }

    @Test
    void endPortalFromNormalUsesEndSpawnOrTargetWorldSpawn() {
        PlayerPortalEvent event = this.event(this.normalWorld, this.targetWorld,
            new Location(this.normalWorld, 1, 64, 1), null, TeleportCause.END_PORTAL);
        this.settings.endSpawn = new Location(this.targetWorld, 80.5, 70, 90.5);

        this.service.onPlayerPortal(event);
        assertSame(this.settings.endSpawn, event.getTo());

        this.settings.endSpawn = null;
        PlayerPortalEvent fallback = this.event(this.normalWorld, this.targetWorld,
            new Location(this.normalWorld, 1, 64, 1), null, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(fallback);
        assertSame(this.targetSpawn, fallback.getTo());
    }

    @Test
    void endPortalFromEndUsesEndExitOrTargetWorldSpawn() {
        PlayerPortalEvent event = this.event(this.endWorld, this.targetWorld,
            new Location(this.endWorld, 1, 64, 1), null, TeleportCause.END_PORTAL);
        this.settings.endExit = new Location(this.targetWorld, 18.5, 70, 19.5);

        this.service.onPlayerPortal(event);
        assertSame(this.settings.endExit, event.getTo());

        this.settings.endExit = null;
        PlayerPortalEvent fallback = this.event(this.endWorld, this.targetWorld,
            new Location(this.endWorld, 1, 64, 1), null, TeleportCause.END_PORTAL);
        this.service.onPlayerPortal(fallback);
        assertSame(this.targetSpawn, fallback.getTo());
    }

    @Test
    void netherPortalFromNormalClaimOnlyOverridesSpawnAndDisablesTravelAgent() {
        Location from = new Location(this.normalWorld, 10, 64, 10);
        PlayerPortalEvent outside = this.event(this.normalWorld, this.targetWorld, from, null,
            TeleportCause.NETHER_PORTAL);
        outside.useTravelAgent(true);
        this.claims.spawnClaim = false;

        this.service.onPlayerPortal(outside);

        assertTrue(outside.useTravelAgent());
        assertEquals(1.0, outside.getTo().getX(), 0.0);

        this.claims.spawnClaim = true;
        this.settings.netherSpawn = new Location(this.targetWorld, 12.5, 70, 13.5);
        PlayerPortalEvent inside = this.event(this.normalWorld, this.targetWorld,
            new Location(this.normalWorld, 10, 64, 10), null, TeleportCause.NETHER_PORTAL);
        inside.useTravelAgent(true);

        this.service.onPlayerPortal(inside);

        assertFalse(inside.useTravelAgent());
        assertSame(this.settings.netherSpawn, inside.getTo());

        this.settings.netherSpawn = null;
        PlayerPortalEvent fallback = this.event(this.normalWorld, this.targetWorld,
            new Location(this.normalWorld, 10, 64, 10), null, TeleportCause.NETHER_PORTAL);
        this.service.onPlayerPortal(fallback);
        assertFalse(fallback.useTravelAgent());
        assertSame(this.targetSpawn, fallback.getTo());
    }

    @Test
    void netherPortalFromNetherClaimOnlyOverridesExitAndDisablesTravelAgent() {
        Location from = new Location(this.netherWorld, 10, 64, 10);
        PlayerPortalEvent outside = this.event(this.netherWorld, this.targetWorld, from, null,
            TeleportCause.NETHER_PORTAL);
        outside.useTravelAgent(true);
        this.claims.spawnClaim = false;

        this.service.onPlayerPortal(outside);

        assertTrue(outside.useTravelAgent());
        assertEquals(1.0, outside.getTo().getX(), 0.0);

        this.claims.spawnClaim = true;
        this.settings.netherExit = new Location(this.targetWorld, 14.5, 70, 15.5);
        PlayerPortalEvent inside = this.event(this.netherWorld, this.targetWorld,
            new Location(this.netherWorld, 10, 64, 10), null,
            TeleportCause.NETHER_PORTAL);
        inside.useTravelAgent(true);

        this.service.onPlayerPortal(inside);

        assertFalse(inside.useTravelAgent());
        assertSame(this.settings.netherExit, inside.getTo());

        this.settings.netherExit = null;
        PlayerPortalEvent fallback = this.event(this.netherWorld, this.targetWorld,
            new Location(this.netherWorld, 10, 64, 10), null,
            TeleportCause.NETHER_PORTAL);
        this.service.onPlayerPortal(fallback);
        assertFalse(fallback.useTravelAgent());
        assertSame(this.targetSpawn, fallback.getTo());
    }
}
