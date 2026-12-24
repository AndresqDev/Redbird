package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramEvents;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramLocationFormatter;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramMessages;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramPackets;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramRepository;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramScheduler;
import me.qiooip.lazarus.modules.hologram.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.hologram.support.TestBukkitServer;
import me.qiooip.lazarus.modules.hologram.support.TestPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HologramRenderTaskTest {

    private TestBukkitServer server;
    private World world;
    private FakeHologramRepository repository;
    private FakeHologramPackets packets;
    private FakeHologramScheduler scheduler;
    private FakeHologramLeaderboards leaderboards;
    private HologramService service;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.repository = new FakeHologramRepository();
        this.packets = new FakeHologramPackets();
        this.scheduler = new FakeHologramScheduler();
        this.leaderboards = new FakeHologramLeaderboards()
            .put(LeaderboardKind.PLAYER_KILLS, Arrays.asList("H"), "#<number> <player>: <value>",
                Arrays.asList("F"), new LeaderboardEntry("Alice", 10), new LeaderboardEntry("Bob", 5))
            .parameter("playerKills", LeaderboardKind.PLAYER_KILLS);
        this.service = new HologramService(this.repository, new FakeHologramMessages(), this.leaderboards,
            this.packets, this.scheduler, new FakeHologramEvents(), new FakeHologramLocationFormatter(),
            new RecordingListenerRegistrar());
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private void enable() {
        this.service.start();
        this.scheduler.runAllSyncLater();
    }

    private StaticHologram staticHologram(int id, double x, double y, double z) {
        return new StaticHologram(id, new Location(this.world, x, y, z));
    }

    @Test
    void renderAddsNearbySameWorldViewerAndSendsSpawnOnlyOnce() {
        this.repository.loaded.add(this.staticHologram(1, 10.0D, 64.0D, 10.0D));
        this.enable();
        TestPlayer player = new TestPlayer("Viewer", this.world).location(12.0D, 64.0D, 10.0D);
        this.server.addOnline(player);

        this.service.getRenderTask().renderOrRemoveHolograms(player.asPlayer());

        Hologram hologram = this.service.getHolograms().get(0);
        assertTrue(hologram.getViewers().contains(player.getUniqueId()));
        assertEquals(1, this.packets.spawns.size());
        assertEquals(player.asPlayer(), this.packets.spawns.get(0).player);
        assertEquals("Hologram 1 (edit me)", this.packets.spawns.get(0).message);
        assertEquals(hologram.getEntry(0).getEntityId(), this.packets.spawns.get(0).entityId);
        assertEquals(hologram.getEntry(0).getLocation(), this.packets.spawns.get(0).location);

        this.packets.clear();
        this.service.getRenderTask().renderOrRemoveHolograms(player.asPlayer());

        assertTrue(this.packets.spawns.isEmpty());
        assertEquals(1, hologram.getViewers().size());
    }

    @Test
    void renderIgnoresPlayersInOtherWorlds() {
        this.repository.loaded.add(this.staticHologram(1, 10.0D, 64.0D, 10.0D));
        this.enable();
        World otherWorld = mock(World.class);
        when(otherWorld.getName()).thenReturn("other");
        TestPlayer player = new TestPlayer("Other", otherWorld).location(10.0D, 64.0D, 10.0D);
        this.server.addOnline(player);

        this.service.getRenderTask().renderOrRemoveHolograms(player.asPlayer());

        Hologram hologram = this.service.getHolograms().get(0);
        assertTrue(hologram.getViewers().isEmpty());
        assertTrue(this.packets.spawns.isEmpty());
        assertTrue(this.packets.destroys.isEmpty());
    }

    @Test
    void farUnseenPlayerIsStillAddedAndSentThenRemovedOnFollowingPass() {
        this.repository.loaded.add(this.staticHologram(1, 10.0D, 64.0D, 10.0D));
        this.enable();
        TestPlayer player = new TestPlayer("Far", this.world).location(100.0D, 64.0D, 10.0D);
        this.server.addOnline(player);

        this.service.getRenderTask().renderOrRemoveHolograms(player.asPlayer());

        Hologram hologram = this.service.getHolograms().get(0);
        assertTrue(hologram.getViewers().contains(player.getUniqueId()));
        assertEquals(1, this.packets.spawns.size());

        this.packets.clear();
        this.service.getRenderTask().renderOrRemoveHolograms(player.asPlayer());

        assertFalse(hologram.getViewers().contains(player.getUniqueId()));
        assertTrue(this.packets.spawns.isEmpty());
        assertEquals(1, this.packets.destroys.size());
        assertEquals(hologram.getEntry(0).getEntityId(), this.packets.destroys.get(0).entityId);
    }

    @Test
    void runRendersOnlinePlayersAndFlushesLeaderboardMessagesToViewers() {
        LeaderboardHologram hologram = new LeaderboardHologram(1,
            new Location(this.world, 10.0D, 64.0D, 10.0D), LeaderboardKind.PLAYER_KILLS, this.leaderboards);
        this.repository.loaded.add(hologram);
        this.enable();
        TestPlayer viewer = new TestPlayer("Viewer", this.world).location(10.0D, 64.0D, 10.0D);
        this.server.addOnline(viewer);
        hologram.getViewers().add(viewer.getUniqueId());
        hologram.getUpdate().set(true);
        this.packets.clear();

        this.service.getRenderTask().run();

        assertFalse(hologram.getUpdate().get());
        assertEquals(hologram.getEntries().size(), this.packets.messages.size());
        for(int index = 0; index < hologram.getEntries().size(); index++) {
            HologramEntry entry = hologram.getEntry(index);
            assertEquals(viewer.asPlayer(), this.packets.messages.get(index).player);
            assertEquals(entry.getEntityId(), this.packets.messages.get(index).entityId);
            assertEquals(entry.getMessage(), this.packets.messages.get(index).message);
        }
        assertTrue(this.packets.spawns.isEmpty());
    }

    @Test
    void leaderboardMessagesAreNotSentWithoutUpdateFlag() {
        LeaderboardHologram hologram = new LeaderboardHologram(1,
            new Location(this.world, 10.0D, 64.0D, 10.0D), LeaderboardKind.PLAYER_KILLS, this.leaderboards);
        this.repository.loaded.add(hologram);
        this.repository.loaded.add(this.staticHologram(2, 10.0D, 64.0D, 10.0D));
        this.enable();
        TestPlayer viewer = new TestPlayer("Viewer", this.world).location(10.0D, 64.0D, 10.0D);
        this.server.addOnline(viewer);
        hologram.getViewers().add(viewer.getUniqueId());
        this.service.getHolograms().get(1).getViewers().add(viewer.getUniqueId());
        this.packets.clear();

        this.service.getRenderTask().run();

        assertTrue(this.packets.messages.isEmpty());
        assertTrue(this.packets.spawns.isEmpty());
        assertEquals(12, hologram.getEntries().size());
        assertEquals(1, this.service.getHolograms().get(1).getEntries().size());
    }

    @Test
    void runWithNoHologramsReturnsImmediatelyAndTimerConfigurationIsPreserved() {
        this.enable();
        this.service.getRenderTask().run();

        assertNotNull(this.scheduler.timerTask);
        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(0L, this.scheduler.timerDelay);
        assertEquals(40L, this.scheduler.timerPeriod);
        assertTrue(this.packets.spawns.isEmpty());
        assertTrue(this.packets.destroys.isEmpty());
        assertTrue(this.packets.messages.isEmpty());
    }

    @Test
    void runWithViewerFarAwayRemovesAndDestroysIt() {
        this.repository.loaded.add(this.staticHologram(1, 10.0D, 64.0D, 10.0D));
        this.enable();
        TestPlayer viewer = new TestPlayer("Far", this.world).location(200.0D, 64.0D, 10.0D);
        this.server.addOnline(viewer);
        Hologram hologram = this.service.getHolograms().get(0);
        hologram.getViewers().add(viewer.getUniqueId());

        this.service.getRenderTask().run();

        assertFalse(hologram.getViewers().contains(viewer.getUniqueId()));
        assertEquals(1, this.packets.destroys.size());
        assertTrue(this.packets.spawns.isEmpty());
    }
}
