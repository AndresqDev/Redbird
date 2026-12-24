package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.support.FakeHologramPackets;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramScheduler;
import me.qiooip.lazarus.modules.hologram.support.TestBukkitServer;
import me.qiooip.lazarus.modules.hologram.support.TestPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HologramTest {

    private TestBukkitServer server;
    private World world;
    private World otherWorld;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        this.otherWorld = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        when(this.otherWorld.getName()).thenReturn("world");
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private StaticHologram newHologram() {
        return new StaticHologram(7, new Location(this.world, 1.5D, 70.62D, 2.5D));
    }

    @Test
    void baseStateAndEntityIdsMatchLegacyShape() {
        StaticHologram hologram = new StaticHologram();
        int first = hologram.getEntityId();
        int second = hologram.getEntityId();

        assertTrue(first >= 100_000_000 && first < 200_000_000);
        assertTrue(second >= 100_000_000 && second < 200_000_000);

        hologram = this.newHologram();
        assertEquals(7, hologram.getId());
        assertEquals(1, hologram.getEntries().size());
        hologram.decrementId();
        assertEquals(6, hologram.getId());
        hologram.addEntry(0, "first", new Location(this.world, 1.0D, 2.0D, 3.0D));
        assertEquals("first", hologram.getEntry(0).getMessage());
        hologram.updateMessage(0, "updated");
        assertEquals("updated", hologram.getEntry(0).getMessage());
        hologram.removeEntry(0);
        assertEquals(1, hologram.getEntries().size());
        assertTrue(hologram.getEntityId() < 200_000_000);
    }

    @Test
    void lineLocationClonesParentAndSubtractsQuarterBlock() {
        Location parent = new Location(this.world, 1.5D, 70.62D, 2.5D, 10.0F, 20.0F);
        StaticHologram hologram = this.newHologram();

        Location line = hologram.getLineLocation(parent);

        assertNotSame(parent, line);
        assertEquals(1.5D, parent.getX(), 0.0D);
        assertEquals(70.62D, parent.getY(), 0.0D);
        assertEquals(1.5D, line.getX(), 0.0D);
        assertEquals(70.37D, line.getY(), 1e-9D);
        assertEquals(2.5D, line.getZ(), 0.0D);
        assertEquals(10.0F, line.getYaw(), 0.0F);
        assertEquals(20.0F, line.getPitch(), 0.0F);
    }

    @Test
    void sendHologramSkipsEmptyEntriesAndDestroyRemovesEveryEntry() {
        TestPlayer player = new TestPlayer("Viewer", this.world);
        FakeHologramPackets packets = new FakeHologramPackets();
        StaticHologram hologram = this.newHologram();
        hologram.addLine("second");
        hologram.addLine("");
        hologram.addLine("fourth");

        hologram.sendHologram(player.asPlayer(), packets);

        assertEquals(3, packets.spawns.size());
        assertEquals("Hologram 7 (edit me)", packets.spawns.get(0).message);
        assertEquals("second", packets.spawns.get(1).message);
        assertEquals("fourth", packets.spawns.get(2).message);
        assertEquals(hologram.getEntry(0).getEntityId(), packets.spawns.get(0).entityId);
        assertEquals(hologram.getEntry(0).getLocation(), packets.spawns.get(0).location);
        assertEquals(player.asPlayer(), packets.spawns.get(0).player);

        packets.clear();
        hologram.removeHologram(player.asPlayer(), packets);

        assertEquals(4, packets.destroys.size());
        for(int index = 0; index < 4; index++) {
            assertEquals(hologram.getEntry(index).getEntityId(), packets.destroys.get(index).entityId);
            assertEquals(player.asPlayer(), packets.destroys.get(index).player);
        }
    }

    @Test
    void teleportHologramUpdatesLocationAndEntriesAndSkipsEmptyMessages() {
        TestPlayer player = new TestPlayer("Viewer", this.world);
        player.eyeLocation(5.5D, 80.62D, 6.5D);
        FakeHologramPackets packets = new FakeHologramPackets();
        StaticHologram hologram = this.newHologram();
        hologram.addLine("");
        hologram.addLine("last");

        hologram.teleportHologram(player.asPlayer(), packets);

        assertEquals(5.5D, hologram.getLocation().getX(), 0.0D);
        assertEquals(80.62D, hologram.getLocation().getY(), 0.0D);
        assertEquals(6.5D, hologram.getLocation().getZ(), 0.0D);
        assertEquals(80.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(80.12D, hologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertEquals(79.87D, hologram.getEntry(2).getLocation().getY(), 1e-9D);
        assertEquals(2, packets.teleports.size());
        assertEquals(hologram.getEntry(0).getEntityId(), packets.teleports.get(0).entityId);
        assertEquals(hologram.getEntry(0).getLocation(), packets.teleports.get(0).location);
        assertEquals(hologram.getEntry(2).getEntityId(), packets.teleports.get(1).entityId);
        assertEquals(hologram.getEntry(2).getLocation(), packets.teleports.get(1).location);
    }

    @Test
    void viewerIterationAndRefreshUseOnlinePlayersOnly() {
        TestPlayer online = new TestPlayer("Online", this.world);
        TestPlayer offline = new TestPlayer("Offline", this.world);
        this.server.addOnline(online);
        FakeHologramPackets packets = new FakeHologramPackets();
        FakeHologramScheduler scheduler = new FakeHologramScheduler();
        StaticHologram hologram = this.newHologram();
        hologram.getViewers().add(online.getUniqueId());
        hologram.getViewers().add(offline.getUniqueId());
        AtomicInteger visited = new AtomicInteger();

        hologram.forEachViewer(viewer -> visited.incrementAndGet());

        assertEquals(1, visited.get());
        hologram.refreshForViewers(packets);
        assertEquals(1, packets.destroys.size());
        assertEquals(1, packets.spawns.size());
        packets.clear();
        hologram.refreshForViewersAsync(scheduler, packets);
        assertTrue(packets.spawns.isEmpty());
        assertEquals(1, scheduler.asyncTasks.size());
        scheduler.runAllAsync();
        assertEquals(1, packets.destroys.size());
        assertEquals(1, packets.spawns.size());
        packets.clear();
        AtomicInteger asyncVisited = new AtomicInteger();
        hologram.forEachViewerAsync(viewer -> asyncVisited.incrementAndGet(), scheduler);
        assertEquals(0, asyncVisited.get());
        scheduler.runAllAsync();
        assertEquals(1, asyncVisited.get());
    }

    @Test
    void sameWorldComparesWorldNames() {
        TestPlayer sameName = new TestPlayer("Same", this.otherWorld);
        TestPlayer different = new TestPlayer("Other", mock(World.class));
        when(different.getWorld().getName()).thenReturn("other");
        StaticHologram hologram = this.newHologram();

        assertTrue(hologram.isInSameWorld(sameName.asPlayer()));
        assertFalse(hologram.isInSameWorld(different.asPlayer()));
    }

    @Test
    void viewerSetIsMutableHashSetSeededFromNoArgConstructor() {
        StaticHologram hologram = new StaticHologram();
        UUID uuid = UUID.randomUUID();

        assertTrue(hologram.getViewers().add(uuid));
        assertFalse(hologram.getViewers().add(uuid));
        assertTrue(hologram.getEntries().isEmpty());
    }
}
