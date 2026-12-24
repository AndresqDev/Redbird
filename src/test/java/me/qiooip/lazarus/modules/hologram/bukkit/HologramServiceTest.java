package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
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
import me.qiooip.lazarus.modules.hologram.support.TestConsoleSender;
import me.qiooip.lazarus.modules.hologram.support.TestPlayer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HologramServiceTest {

    private TestBukkitServer server;
    private World world;
    private FakeHologramRepository repository;
    private FakeHologramMessages messages;
    private FakeHologramLeaderboards leaderboards;
    private FakeHologramPackets packets;
    private FakeHologramScheduler scheduler;
    private FakeHologramEvents events;
    private RecordingListenerRegistrar listeners;
    private HologramService service;
    private TestPlayer admin;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.repository = new FakeHologramRepository();
        this.messages = new FakeHologramMessages();
        this.leaderboards = new FakeHologramLeaderboards();
        this.packets = new FakeHologramPackets();
        this.scheduler = new FakeHologramScheduler();
        this.events = new FakeHologramEvents();
        this.listeners = new RecordingListenerRegistrar();
        this.admin = new TestPlayer("Admin", this.world).location(1.5D, 70.0D, 2.5D);
        this.service = new HologramService(this.repository, this.messages, this.leaderboards,
            this.packets, this.scheduler, this.events, new FakeHologramLocationFormatter(), this.listeners);
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private void enable() {
        this.service.start();
        this.scheduler.runAllSyncLater();
    }

    private void putLeaderboardLayout() {
        this.leaderboards
            .put(LeaderboardKind.PLAYER_KILLS,
                Collections.singletonList("H"),
                "#<number> <player>: <value>",
                Collections.singletonList("F"),
                new LeaderboardEntry("Alice", 10),
                new LeaderboardEntry("Bob", 5))
            .parameter("playerKills", LeaderboardKind.PLAYER_KILLS);
        this.leaderboards
            .put(LeaderboardKind.PLAYER_DEATHS,
                Arrays.asList("DH1", "DH2"),
                "D<number> <player> <value>",
                Collections.emptyList(),
                new LeaderboardEntry("Dead", 3))
            .parameter("playerDeaths", LeaderboardKind.PLAYER_DEATHS);
    }

    private StaticHologram staticHologram(int id, double x, double y, double z) {
        return new StaticHologram(id, new Location(this.world, x, y, z));
    }

    private LeaderboardHologram leaderboardHologram(int id, LeaderboardKind kind) {
        return new LeaderboardHologram(id, new Location(this.world, 0.5D, 65.62D, 0.5D), kind, this.leaderboards);
    }

    @Test
    void startSchedulesEnableAfterTwentyTicksAndDoesNothingBefore() {
        this.service.start();

        assertEquals(1, this.scheduler.syncLaterDelays.size());
        assertEquals(20L, this.scheduler.syncLaterDelays.get(0));
        assertEquals(0, this.repository.loadCalls);
        assertNull(this.service.getHolograms());
        assertNull(this.service.getRenderTask());
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.scheduler.timerSchedules);

        this.service.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.events.unbindCalls);
        assertEquals(0, this.scheduler.cancelCalls);
    }

    @Test
    void enableLoadsRebuildsLinesStartsRenderTaskAndBindsListeners() {
        StaticHologram staticHologram = this.staticHologram(2, 0.5D, 65.62D, 0.5D);
        staticHologram.getEntries().clear();
        staticHologram.getLines().add("extra");
        this.repository.loaded.add(staticHologram);
        this.putLeaderboardLayout();
        LeaderboardHologram leaderboardHologram = this.leaderboardHologram(3, LeaderboardKind.PLAYER_KILLS);
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS, new LeaderboardEntry("Carol", 99));
        leaderboardHologram.getEntries().clear();
        this.repository.loaded.add(leaderboardHologram);

        this.enable();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(2, this.service.getHolograms().size());
        assertEquals(2, staticHologram.getEntries().size());
        assertEquals("Hologram 2 (edit me)", staticHologram.getEntry(0).getMessage());
        assertEquals("extra", staticHologram.getEntry(1).getMessage());
        assertEquals(65.37D, staticHologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(65.12D, staticHologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertEquals(12, leaderboardHologram.getEntries().size());
        assertEquals("#1 Carol: 99", leaderboardHologram.getEntry(1).getMessage());
        assertNotNull(this.service.getRenderTask());
        assertEquals(1, this.scheduler.timerSchedules);
        assertEquals(0L, this.scheduler.timerDelay);
        assertEquals(40L, this.scheduler.timerPeriod);
        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.isBound());
    }

    @Test
    void loadFailureLeavesNullStateWithoutRenderTaskOrListeners() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        this.service.start();

        assertThrows(IllegalStateException.class, this.scheduler::runAllSyncLater);

        assertNull(this.service.getHolograms());
        assertNull(this.service.getRenderTask());
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.scheduler.timerSchedules);

        this.service.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.events.unbindCalls);
        assertEquals(0, this.scheduler.cancelCalls);
    }

    @Test
    void nullDeserializedListFailsDuringLineRebuildWithSameNullState() {
        this.repository.returnNull = true;
        this.service.start();

        assertThrows(NullPointerException.class, this.scheduler::runAllSyncLater);

        assertNull(this.service.getHolograms());
        assertNull(this.service.getRenderTask());
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.scheduler.timerSchedules);

        this.service.stop();

        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void createNormalHologramSendsSpawnToOnlinePlayersAndRejectsUnknownTypes() {
        this.enable();
        TestPlayer other = new TestPlayer("Other", this.world);
        this.server.addOnline(this.admin);
        this.server.addOnline(other);
        this.admin.eyeLocation(1.5D, 70.62D, 2.5D);
        this.packets.clear();

        this.service.createHologram(this.admin.asPlayer(), "normal");

        assertEquals(1, this.service.getHolograms().size());
        Hologram created = this.service.getHologramById(1);
        assertTrue(created instanceof StaticHologram);
        assertEquals(1, created.getId());
        assertEquals(Collections.singletonList("Hologram 1 (edit me)"), ((StaticHologram) created).getLines());
        assertEquals(1, created.getEntries().size());
        assertEquals(70.37D, created.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(2, this.packets.spawns.size());
        TestPlayer[] viewers = {this.admin, other};
        for(TestPlayer viewer : viewers) {
            assertTrue(this.packets.spawns.stream().anyMatch(spawn -> spawn.player == viewer.asPlayer()
                && spawn.message.equals("Hologram 1 (edit me)") && spawn.location.equals(created.getEntry(0).getLocation())));
        }
        assertEquals(Collections.singletonList("PCREATE_CREATED"), this.admin.messages());
        assertTrue(other.messages().isEmpty());
        assertTrue(this.repository.saved.isEmpty());

        this.admin.clearMessages();
        this.packets.clear();
        this.service.createHologram(this.admin.asPlayer(), "bogus");

        assertEquals("bogus", this.leaderboards.resolveQueries.get(0));
        assertEquals(1, this.service.getHolograms().size());
        assertTrue(this.packets.spawns.isEmpty());
        assertEquals(Collections.singletonList("PEXCEPTIONS_TYPE_NOT_FOUND bogus"), this.admin.messages());

        this.admin.clearMessages();
        this.service.createHologram(this.admin.asPlayer(), "NORMAL");

        assertEquals(2, this.service.getHolograms().size());
        assertEquals(2, this.service.getHologramById(2).getId());
        assertEquals(Collections.singletonList("PCREATE_CREATED"), this.admin.messages());
    }

    @Test
    void createLeaderboardHologramUsesResolvedKindAndBuildsLayout() {
        this.putLeaderboardLayout();
        this.enable();
        this.server.addOnline(this.admin);
        this.admin.eyeLocation(3.5D, 80.62D, 4.5D);
        this.packets.clear();

        this.service.createHologram(this.admin.asPlayer(), "PLAYERKILLS");

        Hologram created = this.service.getHologramById(1);
        assertTrue(created instanceof LeaderboardHologram);
        LeaderboardHologram leaderboard = (LeaderboardHologram) created;
        assertEquals(LeaderboardKind.PLAYER_KILLS, leaderboard.getLeaderboardType());
        assertEquals(12, leaderboard.getEntries().size());
        assertEquals("H", leaderboard.getEntry(0).getMessage());
        assertEquals("#1 Alice: 10", leaderboard.getEntry(1).getMessage());
        assertEquals("#2 Bob: 5", leaderboard.getEntry(2).getMessage());
        assertEquals("<empty><number>".replace("<number>", "3"), leaderboard.getEntry(3).getMessage());
        assertEquals("F", leaderboard.getEntry(11).getMessage());
        assertEquals(12, this.packets.spawns.size());
        assertEquals(Collections.singletonList("PCREATE_CREATED"), this.admin.messages());
    }

    @Test
    void deleteRemovesEveryMatchingIdRenumbersHigherIdsAndDestroysViewersAsync() {
        this.enable();
        StaticHologram first = this.staticHologram(1, 1.0D, 65.0D, 1.0D);
        StaticHologram second = this.staticHologram(2, 2.0D, 65.0D, 2.0D);
        StaticHologram third = this.staticHologram(3, 3.0D, 65.0D, 3.0D);
        this.service.addHologram(first);
        this.service.addHologram(second);
        this.service.addHologram(third);
        second.getViewers().add(this.admin.getUniqueId());
        this.server.addOnline(this.admin);
        this.packets.clear();

        this.service.deleteHologram(this.admin.asPlayer(), 2);

        assertEquals(2, this.service.getHolograms().size());
        assertSame(first, this.service.getHologramById(1));
        assertSame(third, this.service.getHologramById(2));
        assertEquals(2, third.getId());
        assertEquals(Collections.singletonList("PDELETE_DELETED 2"), this.admin.messages());
        assertTrue(this.packets.destroys.isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());

        this.scheduler.runAllAsync();

        assertEquals(second.getEntries().size(), this.packets.destroys.size());
        for(FakeHologramPackets.Destroy destroy : this.packets.destroys) {
            assertEquals(this.admin.asPlayer(), destroy.player);
        }

        this.admin.clearMessages();
        this.service.deleteHologram(this.admin.asPlayer(), 99);

        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());
        assertEquals(2, this.service.getHolograms().size());
    }

    @Test
    void addLineValidatesHologramTypeAndRefreshesViewersAsynchronously() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        hologram.getViewers().add(this.admin.getUniqueId());
        this.service.addHologram(hologram);
        this.server.addOnline(this.admin);
        this.packets.clear();

        this.service.addHologramLine(this.admin.asPlayer(), 1, "&cHello");

        assertEquals(Arrays.asList("Hologram 1 (edit me)", "\u00a7cHello"), hologram.getLines());
        assertEquals("\u00a7cHello", hologram.getEntry(1).getMessage());
        assertEquals(Collections.singletonList("PADD_LINE_LINE_ADDED 1"), this.admin.messages());
        assertTrue(this.packets.destroys.isEmpty());
        assertTrue(this.packets.spawns.isEmpty());
        assertEquals(1, this.scheduler.asyncTasks.size());

        this.scheduler.runAllAsync();

        assertEquals(2, this.packets.destroys.size());
        assertEquals(2, this.packets.spawns.size());
        assertEquals("\u00a7cHello", this.packets.spawns.get(1).message);
        this.packets.clear();
        this.admin.clearMessages();

        this.service.addHologramLine(this.admin.asPlayer(), 1, "EMPTY");

        assertEquals("", hologram.getLines().get(2));
        assertEquals("", hologram.getEntry(2).getMessage());
        this.scheduler.runAllAsync();
        assertEquals(3, this.packets.destroys.size());
        assertEquals(2, this.packets.spawns.size());

        this.admin.clearMessages();
        this.service.addHologramLine(this.admin.asPlayer(), 1, "empty");
        assertEquals("", hologram.getLines().get(3));

        this.admin.clearMessages();
        this.service.addHologramLine(this.admin.asPlayer(), 99, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());

        LeaderboardHologram leaderboard = this.leaderboardHologram(2, LeaderboardKind.PLAYER_KILLS);
        this.service.addHologram(leaderboard);
        this.admin.clearMessages();
        this.service.addHologramLine(this.admin.asPlayer(), 2, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_TYPE_MUST_BE_NORMAL"), this.admin.messages());
    }

    @Test
    void insertLineValidatesBoundsAndRefreshesViewers() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        hologram.addLine("second");
        hologram.getViewers().add(this.admin.getUniqueId());
        this.service.addHologram(hologram);
        this.server.addOnline(this.admin);
        this.packets.clear();

        this.service.insertHologramLine(this.admin.asPlayer(), 1, 2, "&bInserted");

        assertEquals(Arrays.asList("Hologram 1 (edit me)", "\u00a7bInserted", "second"), hologram.getLines());
        assertEquals("\u00a7bInserted", hologram.getEntry(1).getMessage());
        assertEquals("second", hologram.getEntry(2).getMessage());
        assertEquals(Collections.singletonList("PINSERT_LINE_INSERTED 1"), this.admin.messages());
        this.scheduler.runAllAsync();
        assertEquals(3, this.packets.destroys.size());
        assertEquals(3, this.packets.spawns.size());

        this.admin.clearMessages();
        this.service.insertHologramLine(this.admin.asPlayer(), 1, 99, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_CANT_INSERT_LINE 99"), this.admin.messages());

        this.admin.clearMessages();
        this.service.insertHologramLine(this.admin.asPlayer(), 1, 0, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_CANT_INSERT_LINE 0"), this.admin.messages());

        this.admin.clearMessages();
        this.service.insertHologramLine(this.admin.asPlayer(), 1, 2, "EMPTY");
        assertEquals("", hologram.getLines().get(1));
        assertEquals(Collections.singletonList("PINSERT_LINE_INSERTED 1"), this.admin.messages());

        this.admin.clearMessages();
        this.service.insertHologramLine(this.admin.asPlayer(), 99, 1, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());

        LeaderboardHologram leaderboard = this.leaderboardHologram(2, LeaderboardKind.PLAYER_KILLS);
        this.service.addHologram(leaderboard);
        this.admin.clearMessages();
        this.service.insertHologramLine(this.admin.asPlayer(), 2, 1, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_TYPE_MUST_BE_NORMAL"), this.admin.messages());
    }

    @Test
    void updateLineValidatesBoundsAndRefreshesViewers() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        hologram.getViewers().add(this.admin.getUniqueId());
        this.service.addHologram(hologram);
        this.server.addOnline(this.admin);
        this.packets.clear();

        this.service.updateHologramLine(this.admin.asPlayer(), 1, 1, "&aUpdated");

        assertEquals(Collections.singletonList("\u00a7aUpdated"), hologram.getLines());
        assertEquals("\u00a7aUpdated", hologram.getEntry(0).getMessage());
        assertEquals(Collections.singletonList("PUPDATE_LINE_UPDATED 1"), this.admin.messages());
        this.scheduler.runAllAsync();
        assertEquals(1, this.packets.destroys.size());
        assertEquals(1, this.packets.spawns.size());
        assertEquals("\u00a7aUpdated", this.packets.spawns.get(0).message);

        this.admin.clearMessages();
        this.service.updateHologramLine(this.admin.asPlayer(), 1, 0, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_LINE_DOESNT_EXIST 0"), this.admin.messages());

        this.admin.clearMessages();
        this.service.updateHologramLine(this.admin.asPlayer(), 1, 2, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_LINE_DOESNT_EXIST 2"), this.admin.messages());

        this.admin.clearMessages();
        this.service.updateHologramLine(this.admin.asPlayer(), 1, 1, "EMPTY");
        assertEquals("", hologram.getLines().get(0));
        assertEquals("", hologram.getEntry(0).getMessage());
        assertEquals(Collections.singletonList("PUPDATE_LINE_UPDATED 1"), this.admin.messages());

        this.admin.clearMessages();
        this.service.updateHologramLine(this.admin.asPlayer(), 99, 1, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());

        LeaderboardHologram leaderboard = this.leaderboardHologram(2, LeaderboardKind.PLAYER_KILLS);
        this.service.addHologram(leaderboard);
        this.admin.clearMessages();
        this.service.updateHologramLine(this.admin.asPlayer(), 2, 1, "x");
        assertEquals(Collections.singletonList("PEXCEPTIONS_TYPE_MUST_BE_NORMAL"), this.admin.messages());
    }

    @Test
    void removeLineDestroysOldEntityIdsRebuildsAndSendsRemainingLines() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        hologram.addLine("second");
        hologram.getViewers().add(this.admin.getUniqueId());
        this.service.addHologram(hologram);
        this.server.addOnline(this.admin);
        List<Integer> oldEntityIds = Arrays.asList(hologram.getEntry(0).getEntityId(),
            hologram.getEntry(1).getEntityId());
        this.packets.clear();

        this.service.removeHologramLine(this.admin.asPlayer(), 1, 1);

        assertEquals(Collections.singletonList("second"), hologram.getLines());
        assertEquals(1, hologram.getEntries().size());
        assertEquals("second", hologram.getEntry(0).getMessage());
        assertEquals(Collections.singletonList("PREMOVE_LINE_REMOVED 1"), this.admin.messages());
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAllAsync();
        assertEquals(2, this.packets.destroys.size());
        assertEquals(oldEntityIds.get(0), this.packets.destroys.get(0).entityId);
        assertEquals(oldEntityIds.get(1), this.packets.destroys.get(1).entityId);
        assertEquals(1, this.packets.spawns.size());
        assertEquals("second", this.packets.spawns.get(0).message);

        this.admin.clearMessages();
        this.service.removeHologramLine(this.admin.asPlayer(), 1, 0);
        assertEquals(Collections.singletonList("PEXCEPTIONS_LINE_DOESNT_EXIST 0"), this.admin.messages());

        this.admin.clearMessages();
        this.service.removeHologramLine(this.admin.asPlayer(), 1, 99);
        assertEquals(Collections.singletonList("PEXCEPTIONS_LINE_DOESNT_EXIST 99"), this.admin.messages());

        this.admin.clearMessages();
        this.service.removeHologramLine(this.admin.asPlayer(), 99, 1);
        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());

        LeaderboardHologram leaderboard = this.leaderboardHologram(2, LeaderboardKind.PLAYER_KILLS);
        this.service.addHologram(leaderboard);
        this.admin.clearMessages();
        this.service.removeHologramLine(this.admin.asPlayer(), 2, 1);
        assertEquals(Collections.singletonList("PEXCEPTIONS_TYPE_MUST_BE_NORMAL"), this.admin.messages());
    }

    @Test
    void teleportCommandsRespectTeleportResultAndSendPacketPerNonEmptyLine() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        hologram.addLine("");
        this.service.addHologram(hologram);
        this.packets.clear();

        this.service.teleportToTheHologram(this.admin.asPlayer(), 1);

        assertEquals(1, this.admin.teleports().size());
        assertEquals(hologram.getLocation(), this.admin.teleports().get(0));
        assertEquals(Collections.singletonList("PTELEPORT_TELEPORTED 1"), this.admin.messages());

        this.admin.clearMessages();
        this.admin.teleportResult(false);
        this.service.teleportToTheHologram(this.admin.asPlayer(), 1);
        assertTrue(this.admin.messages().isEmpty());
        assertEquals(1, this.admin.teleports().size());

        this.admin.clearMessages();
        this.service.teleportToTheHologram(this.admin.asPlayer(), 99);
        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());

        this.admin.clearMessages();
        this.packets.clear();
        this.admin.eyeLocation(5.5D, 80.62D, 6.5D);
        this.service.teleportHologram(this.admin.asPlayer(), 1);

        assertEquals(5.5D, hologram.getLocation().getX(), 0.0D);
        assertEquals(80.62D, hologram.getLocation().getY(), 0.0D);
        assertEquals(6.5D, hologram.getLocation().getZ(), 0.0D);
        assertEquals(80.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(80.12D, hologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertEquals(1, this.packets.teleports.size());
        assertEquals(hologram.getEntry(0).getEntityId(), this.packets.teleports.get(0).entityId);
        assertEquals(hologram.getEntry(0).getLocation(), this.packets.teleports.get(0).location);
        assertEquals(this.admin.asPlayer(), this.packets.teleports.get(0).player);
        assertEquals(Collections.singletonList("PTELEPORT_HERE_TELEPORTED"), this.admin.messages());
        assertTrue(this.packets.spawns.isEmpty());
        assertTrue(this.packets.destroys.isEmpty());

        this.admin.clearMessages();
        this.service.teleportHologram(this.admin.asPlayer(), 99);
        assertEquals(Collections.singletonList("PEXCEPTIONS_DOESNT_EXIST 99"), this.admin.messages());
    }

    @Test
    void listingSortsByIdAndUsesLocationFormatter() {
        this.messages.put(HologramMessage.COMMAND_HEADER, "H");
        this.messages.put(HologramMessage.LIST_TITLE, "T");
        this.messages.put(HologramMessage.LIST_FORMAT, "F:<id>:<location>");
        this.messages.put(HologramMessage.COMMAND_FOOTER, "FOOT");
        this.messages.put(HologramMessage.LIST_NO_HOLOGRAMS, "NONE");
        this.enable();
        TestConsoleSender sender = new TestConsoleSender();

        this.service.listAllHolograms(sender);
        assertEquals(Collections.singletonList("PNONE"), sender.getMessages());

        sender.clearMessages();
        this.service.addHologram(this.staticHologram(3, 3.5D, 64.0D, 3.5D));
        this.service.addHologram(this.staticHologram(1, 1.5D, 64.0D, -2.2D));
        this.service.addHologram(this.staticHologram(2, 2.5D, 64.0D, 2.5D));

        this.service.listAllHolograms(sender);

        assertEquals(Arrays.asList("H", "T", "", "F:1:1, 64, -3 (world)", "F:2:2, 64, 2 (world)",
            "F:3:3, 64, 3 (world)", "FOOT"), sender.getMessages());
    }

    @Test
    void updateLeaderboardHologramUpdatesOnlyMatchingKind() {
        this.putLeaderboardLayout();
        this.enable();
        LeaderboardHologram kills = this.leaderboardHologram(1, LeaderboardKind.PLAYER_KILLS);
        LeaderboardHologram deaths = this.leaderboardHologram(2, LeaderboardKind.PLAYER_DEATHS);
        StaticHologram staticHologram = this.staticHologram(3, 0.5D, 65.62D, 0.5D);
        this.service.addHologram(kills);
        this.service.addHologram(deaths);
        this.service.addHologram(staticHologram);
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS,
            new LeaderboardEntry("NewOne", 77), new LeaderboardEntry("NewTwo", 33));

        this.events.fire(LeaderboardKind.PLAYER_KILLS);

        assertTrue(kills.getUpdate().get());
        assertFalse(deaths.getUpdate().get());
        assertEquals("#1 NewOne: 77", kills.getEntry(1).getMessage());
        assertEquals("#2 NewTwo: 33", kills.getEntry(2).getMessage());
        assertEquals("Hologram 3 (edit me)", staticHologram.getEntry(0).getMessage());

        this.events.fire(LeaderboardKind.FACTION_KOTHS_CAPPED);

        assertFalse(deaths.getUpdate().get());
        assertEquals("D1 Dead 3", deaths.getEntry(2).getMessage());
    }

    @Test
    void playerJoinRendersAsyncAndQuitRemovesViewerFromEveryHologram() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        this.service.addHologram(hologram);
        this.server.addOnline(this.admin);
        this.packets.clear();

        this.service.onPlayerJoin(new PlayerJoinEvent(this.admin.asPlayer(), ""));

        assertEquals(1, this.scheduler.asyncTasks.size());
        assertTrue(this.packets.spawns.isEmpty());
        this.scheduler.runAllAsync();
        assertTrue(hologram.getViewers().contains(this.admin.getUniqueId()));
        assertEquals(1, this.packets.spawns.size());

        this.service.onPlayerQuit(new PlayerQuitEvent(this.admin.asPlayer(), ""));

        assertFalse(hologram.getViewers().contains(this.admin.getUniqueId()));
    }

    @Test
    void stopSavesCancelsTaskDestroysViewersAndUnregistersBindings() {
        this.enable();
        StaticHologram hologram = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        hologram.getViewers().add(this.admin.getUniqueId());
        this.service.addHologram(hologram);
        this.server.addOnline(this.admin);
        this.packets.clear();

        this.service.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.repository.saved.get(0).size());
        assertSame(hologram, this.repository.saved.get(0).get(0));
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(hologram.getEntries().size(), this.packets.destroys.size());
        assertEquals(this.admin.asPlayer(), this.packets.destroys.get(0).player);
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.service, this.listeners.unregistered.get(0));
        assertEquals(1, this.events.unbindCalls);
        assertFalse(this.events.isBound());
        assertNotNull(this.service.getHolograms());
    }

    @Test
    void stopOnEmptyEnabledServiceSavesEmptyList() {
        this.enable();

        this.service.stop();

        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
    }

    @Test
    void getAddAndRemoveByIdOperateOnLiveList() {
        this.enable();
        StaticHologram first = this.staticHologram(1, 0.5D, 65.62D, 0.5D);
        StaticHologram duplicate = this.staticHologram(1, 1.5D, 65.62D, 1.5D);
        StaticHologram second = this.staticHologram(2, 2.5D, 65.62D, 2.5D);
        this.service.addHologram(first);
        this.service.addHologram(duplicate);
        this.service.addHologram(second);

        assertSame(first, this.service.getHologramById(1));
        assertSame(second, this.service.getHologramById(2));
        assertNull(this.service.getHologramById(9));

        this.service.removeHologramById(1);

        assertEquals(1, this.service.getHolograms().size());
        assertSame(second, this.service.getHologramById(2));
    }
}
