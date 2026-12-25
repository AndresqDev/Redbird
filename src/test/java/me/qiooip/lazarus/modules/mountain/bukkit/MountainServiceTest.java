package me.qiooip.lazarus.modules.mountain.bukkit;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainClaims;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainFormatter;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainMessages;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainRepository;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainScheduler;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainSettings;
import me.qiooip.lazarus.modules.mountain.support.MutableClock;
import me.qiooip.lazarus.modules.mountain.support.TestBukkitServer;
import me.qiooip.lazarus.modules.mountain.support.TestConsoleSender;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MountainServiceTest {

    private FakeMountainRepository repository;
    private FakeMountainSettings settings;
    private FakeMountainMessages messages;
    private FakeMountainBroadcasts broadcasts;
    private FakeMountainFormatter formatter;
    private FakeMountainClaims claims;
    private FakeListenerRegistrar listeners;
    private FakeMountainScheduler scheduler;
    private MutableClock clock;
    private MountainService service;

    @BeforeEach
    void setUp() {
        this.repository = new FakeMountainRepository();
        this.settings = new FakeMountainSettings();
        this.messages = new FakeMountainMessages();
        this.broadcasts = new FakeMountainBroadcasts();
        this.formatter = new FakeMountainFormatter();
        this.claims = new FakeMountainClaims();
        this.listeners = new FakeListenerRegistrar();
        this.scheduler = new FakeMountainScheduler();
        this.clock = MutableClock.fixed(1_000L);
        this.service = new MountainService(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.claims, this.listeners, this.scheduler, this.clock);
    }

    private MountainData mountain(int id, MountainType type, Faction faction) {
        MountainData mountain = mock(MountainData.class);
        when(mountain.getId()).thenReturn(id);
        when(mountain.getType()).thenReturn(type);
        when(mountain.getFaction()).thenReturn(faction);
        return mountain;
    }

    @Test
    void startLoadsFiltersRegistersAndSchedulesTask() {
        MountainData valid = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        MountainData invalid = this.mountain(2, MountainType.ORE, null);
        this.repository.data = new ArrayList<>(Arrays.asList(valid, invalid));

        this.service.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(Collections.singletonList(valid), this.service.getMountains());
        assertSame(valid, this.service.getMountain(1));
        assertEquals(null, this.service.getMountain(2));
        assertEquals(Collections.singletonList(valid), this.listeners.registered);
        assertNotNull(this.scheduler.asyncTask);
        assertEquals(0L, this.scheduler.delayTicks);
        assertEquals(20L, this.scheduler.periodTicks);
        assertEquals("NEXT T-1", this.service.nextRespawnString());
    }

    @Test
    void stopBeforeStartDoesNothingAndStopSavesCancelsUnregistersAndClears() {
        this.service.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);
        assertTrue(this.listeners.registered.isEmpty());

        MountainData valid = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        this.service.start();

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(Collections.singletonList(valid), this.repository.lastSaved);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(Collections.singletonList(valid), this.listeners.unregistered);
        assertTrue(this.service.getMountains().isEmpty());
        assertEquals("P" + "LIST_NO_MOUNTAINS", this.service.nextRespawnString());

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailureAndNullListDoNotScheduleOrSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);

        MountainService nullService = new MountainService(this.repository, this.settings, this.messages,
            this.broadcasts, this.formatter, this.claims, this.listeners, this.scheduler, this.clock);
        this.repository.loadFailure = null;
        this.repository.data = null;

        assertThrows(NullPointerException.class, nullService::start);
        nullService.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);
    }

    @Test
    void schedulerFailureRollsBackRegisteredMountainsWithoutSaving() {
        MountainData valid = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        this.scheduler.timerFailure = new IllegalStateException("timer failed");

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertEquals(Collections.singletonList(valid), this.listeners.registered);
        assertEquals(Collections.singletonList(valid), this.listeners.unregistered);
        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);
    }

    @Test
    void respawnTaskBroadcastsFirstRunSyncRespawnsAndAnnouncesAtInterval() {
        MountainData valid = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        this.service.start();

        this.scheduler.runAsync();

        assertEquals(Arrays.asList("RESPAWN 30", "RESPAWN2"), this.broadcasts.messages);
        assertEquals(1, this.scheduler.syncTasks.size());
        verify(valid, never()).respawn();
        this.scheduler.runAllSync();
        verify(valid).respawn();
        assertEquals("NEXT T1800", this.service.nextRespawnString());

        this.clock.setMillis(301_000L);
        this.scheduler.runAsync();

        assertEquals(Arrays.asList("RESPAWN 30", "RESPAWN2", "NEXT T1500"), this.broadcasts.messages);
        assertEquals(0, this.scheduler.syncTasks.size());

        this.clock.setMillis(601_000L);
        this.scheduler.runAsync();

        assertEquals(4, this.broadcasts.messages.size());
        assertEquals("NEXT T1200", this.broadcasts.messages.get(3));
    }

    @Test
    void respawnTaskDoesNothingWithNoMountainsOrZeroMessageInterval() {
        this.service.start();
        this.scheduler.runAsync();

        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.scheduler.syncTasks.isEmpty());

        MountainData valid = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        this.service.start();
        this.scheduler.runAsync();
        this.broadcasts.messages.clear();
        this.settings.messageIntervalSeconds = 0;
        this.clock.setMillis(301_000L);

        this.scheduler.runAsync();

        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void createMountainUsesNextIdCachesCuboidAndRegistersListener() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            when(server.server().getWorld("world")).thenReturn(world);
            Block block = mock(Block.class);
            when(block.getType()).thenReturn(Material.AIR);
            when(world.getBlockAt(anyInt(), anyInt(), anyInt())).thenReturn(block);
            Location first = new Location(world, 1100.0D, 4.0D, 1100.0D);
            Location second = new Location(world, 1102.0D, 5.0D, 1103.0D);
            Cuboid cuboid = new Cuboid(first, second);
            UUID factionId = UUID.randomUUID();
            this.service.start();

            int id = this.service.createMountain(MountainType.GLOWSTONE, factionId, cuboid);

            assertEquals(1, id);
            MountainData created = this.service.getMountain(1);
            assertNotNull(created);
            assertEquals(1, created.getId());
            assertEquals(MountainType.GLOWSTONE, created.getType());
            assertEquals(factionId, created.getFactionId());
            assertSame(cuboid, created.getCuboid());
            assertTrue(created.getMaterials().isEmpty());
            assertEquals(Collections.singletonList(created), this.listeners.registered);
        }
    }

    @Test
    void deleteMountainHonorsClaimFailureRenumbersAndUnregisters() {
        Faction faction = mock(Faction.class);
        MountainData first = this.mountain(1, MountainType.GLOWSTONE, faction);
        MountainData second = this.mountain(2, MountainType.GLOWSTONE, faction);
        MountainData third = this.mountain(3, MountainType.ORE, faction);
        Cuboid secondCuboid = mock(Cuboid.class);
        Location secondCenter = mock(Location.class);
        when(second.getCuboid()).thenReturn(secondCuboid);
        when(secondCuboid.getCenter()).thenReturn(secondCenter);
        this.repository.data = new ArrayList<>(Arrays.asList(first, second, third));
        this.service.start();
        this.claims.removeResult = false;

        this.service.deleteMountain(second);

        assertEquals(3, this.service.getMountains().size());
        verify(third, never()).setId(anyInt());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.claims.removeResult = true;

        this.service.deleteMountain(second);

        assertEquals(Arrays.asList(first, third), this.service.getMountains());
        verify(third).setId(2);
        assertEquals(Collections.singletonList(second), this.listeners.unregistered);
        assertEquals(Arrays.asList(secondCenter, secondCenter), this.claims.locations);
    }

    @Test
    void listMountainsHandlesEmptyAdminPlayerAndSortsByType() {
        TestConsoleSender player = new TestConsoleSender();
        this.service.start();

        this.service.listMountains(player);

        assertEquals(Collections.singletonList("PLIST_NO_MOUNTAINS"), player.getMessages());

        MountainData ore = this.mountain(2, MountainType.ORE, mock(Faction.class));
        MountainData glowstone = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        this.repository.data = new ArrayList<>(Arrays.asList(ore, glowstone));
        this.service.start();
        player.clearMessages();

        this.service.listMountains(player);

        assertEquals(Arrays.asList("HEADER", "TITLE", "PLAYER M1", "PLAYER M2", "FOOTER"), player.getMessages());

        TestConsoleSender admin = new TestConsoleSender("lazarus.mountain.admin");
        this.service.listMountains(admin);

        assertEquals(Arrays.asList("HEADER", "TITLE", "ADMIN 1 M1", "ADMIN 2 M2", "FOOTER"), admin.getMessages());
    }

    @Test
    void nextRespawnStringChangesWithClockAndTaskState() {
        MountainData valid = this.mountain(1, MountainType.GLOWSTONE, mock(Faction.class));
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        this.service.start();
        this.clock.setMillis(1_000L);
        this.scheduler.runAsync();

        assertEquals("NEXT T1800", this.service.nextRespawnString());

        this.clock.advance(5_000L);

        assertEquals("NEXT T1795", this.service.nextRespawnString());
        assertFalse(this.broadcasts.messages.isEmpty());
    }
}
