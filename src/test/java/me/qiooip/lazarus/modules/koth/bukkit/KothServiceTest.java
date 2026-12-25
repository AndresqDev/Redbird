package me.qiooip.lazarus.modules.koth.bukkit;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.games.Capzone;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.games.koth.event.KothStartEvent;
import me.qiooip.lazarus.games.koth.event.KothStopEvent;
import me.qiooip.lazarus.games.loot.LootData;

import me.qiooip.lazarus.modules.koth.support.FakeKothBroadcasts;
import me.qiooip.lazarus.modules.koth.support.FakeKothFactions;
import me.qiooip.lazarus.modules.koth.support.FakeKothFormatter;
import me.qiooip.lazarus.modules.koth.support.FakeKothMessages;
import me.qiooip.lazarus.modules.koth.support.FakeKothRepository;
import me.qiooip.lazarus.modules.koth.support.FakeKothScheduler;
import me.qiooip.lazarus.modules.koth.support.FakeKothSelection;
import me.qiooip.lazarus.modules.koth.support.FakeKothSettings;
import me.qiooip.lazarus.modules.koth.support.FakeKothSigns;
import me.qiooip.lazarus.modules.koth.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.koth.support.TestBukkitServer;
import me.qiooip.lazarus.modules.koth.support.TestConsoleSender;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KothServiceTest {

    private FakeKothRepository repository;
    private FakeKothSettings settings;
    private FakeKothMessages messages;
    private FakeKothBroadcasts broadcasts;
    private FakeKothFormatter formatter;
    private FakeKothFactions factions;
    private FakeKothSigns signs;
    private FakeKothSelection selection;
    private LootApi lootApi;
    private ScheduleApi scheduleApi;
    private FakeListenerRegistrar listeners;
    private FakeKothScheduler scheduler;
    private KothService service;

    @BeforeEach
    void setUp() {
        this.repository = new FakeKothRepository();
        this.settings = new FakeKothSettings();
        this.messages = new FakeKothMessages();
        this.broadcasts = new FakeKothBroadcasts();
        this.formatter = new FakeKothFormatter();
        this.factions = new FakeKothFactions();
        this.signs = new FakeKothSigns();
        this.selection = new FakeKothSelection();
        this.lootApi = mock(LootApi.class);
        this.scheduleApi = mock(ScheduleApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.scheduler = new FakeKothScheduler();
        this.service = new KothService(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.factions, this.signs, () -> this.lootApi, () -> this.scheduleApi,
            this.listeners, this.scheduler);
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private KothData koth(String name, int captime, int points, Faction faction, Cuboid cuboid) {
        KothData koth = mock(KothData.class);
        when(koth.getName()).thenReturn(name);
        when(koth.getCaptime()).thenReturn(captime);
        when(koth.getFactionPoints()).thenReturn(points);
        when(koth.getFaction()).thenReturn(faction);
        when(koth.getCuboid()).thenReturn(cuboid);
        return koth;
    }

    private Cuboid emptyCuboid() {
        Cuboid cuboid = mock(Cuboid.class);
        when(cuboid.getPlayers()).thenReturn(Stream.empty());
        return cuboid;
    }

    @Test
    void startFiltersLoadsInitializesPointsAndRemovesOrphanFactionsOnlyWithContent() {
        Faction faction = mock(Faction.class);
        KothData zeroPoints = this.koth("Zero", 300, 0, faction, this.emptyCuboid());
        KothData negativePoints = this.koth("Negative", 300, -4, faction, this.emptyCuboid());
        KothData positivePoints = this.koth("Positive", 300, 7, faction, this.emptyCuboid());
        KothData orphan = this.koth("Orphan", 300, 5, null, this.emptyCuboid());
        this.repository.koths = new ArrayList<>(Arrays.asList(zeroPoints, negativePoints, positivePoints, orphan));
        this.repository.contentPresent = true;

        this.service.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(Arrays.asList(zeroPoints, negativePoints, positivePoints), this.service.getKoths());
        verify(zeroPoints).setupKothColor();
        verify(zeroPoints).setFactionPoints(20);
        verify(negativePoints).setupKothColor();
        verify(negativePoints, never()).setFactionPoints(anyInt());
        verify(positivePoints).setupKothColor();
        verify(positivePoints, never()).setFactionPoints(anyInt());
        assertEquals(1, this.factions.removedLists.size());
        assertSame(this.service.getKoths(), this.factions.removedLists.get(0));
        assertNotNull(this.service.getRunningKoths());
        assertTrue(this.service.getRunningKoths().isEmpty());
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof KothEventListener);
        assertSame(zeroPoints, this.service.getKoth("zero"));
        assertNull(this.service.getKoth("Missing"));
    }

    @Test
    void startWithoutContentDoesNotRemoveOrphanFactions() {
        Faction faction = mock(Faction.class);
        KothData koth = this.koth("Koth", 300, 5, faction, this.emptyCuboid());
        this.repository.koths = new ArrayList<>(Collections.singletonList(koth));
        this.repository.contentPresent = false;

        this.service.start();

        assertTrue(this.factions.removedLists.isEmpty());
        assertEquals(Collections.singletonList(koth), this.service.getKoths());
    }

    @Test
    void startWithNullDecodedKothsThrowsWithoutRegisteringOrSaving() {
        this.repository.koths = null;
        this.repository.contentPresent = true;

        assertThrows(NullPointerException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.factions.removedLists.isEmpty());
    }

    @Test
    void loadFailurePreventsListenerRegistrationAndSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void eventListenerFailureLeavesServiceStoppedWithoutSaveOrUnregister() {
        this.listeners.failOnRegisterCall = 0;

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregister() {
        this.service.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        try(TestBukkitServer server = TestBukkitServer.install()) {
            Faction faction = mock(Faction.class);
            KothData koth = this.koth("Koth", 300, 5, faction, this.emptyCuboid());
            this.repository.koths = new ArrayList<>(Collections.singletonList(koth));
            this.service.start();
            this.service.startKoth(koth, 60);
            FakeKothScheduler.FakeTask task = this.scheduler.task;
            KothEventListener listener = (KothEventListener) this.listeners.registered.get(0);

            this.service.stop();

            assertEquals(1, this.repository.saved.size());
            assertEquals(Collections.singletonList(koth), this.repository.saved.get(0));
            assertTrue(this.service.getKoths().isEmpty());
            assertTrue(this.service.getRunningKoths().isEmpty());
            assertEquals(1, task.cancelCalls);
            assertEquals(2, this.listeners.unregistered.size());
            assertSame(this.service, this.listeners.unregistered.get(0));
            assertSame(listener, this.listeners.unregistered.get(1));

            this.service.stop();

            assertEquals(1, this.repository.saved.size());
            assertEquals(2, this.listeners.unregistered.size());
            assertEquals(1, server.events().size());
        }
    }

    @Test
    void stopPropagatesSaveFailureButStillClearsCancelsAndUnregisters() {
        Faction faction = mock(Faction.class);
        KothData koth = this.koth("Koth", 300, 5, faction, this.emptyCuboid());
        this.repository.koths = new ArrayList<>(Collections.singletonList(koth));
        this.service.start();
        this.repository.saveFailure = new IllegalStateException("save failed");

        assertThrows(IllegalStateException.class, () -> this.service.stop());

        assertTrue(this.service.getKoths().isEmpty());
        assertTrue(this.service.getRunningKoths().isEmpty());
        assertEquals(1, this.listeners.unregistered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void createKothCreatesFactionAndLootInOrderAndUsesDefaults() {
        Cuboid cuboid = mock(Cuboid.class);
        CommandSender sender = mock(CommandSender.class);
        LootData loot = mock(LootData.class);
        when(this.lootApi.createLoot("Alpha")).thenReturn(loot);
        this.service.start();

        this.service.createKoth(sender, "Alpha", 300, cuboid);

        assertEquals(Collections.singletonList("Alpha"), this.factions.createdNames);
        assertEquals(Collections.singletonList(sender), this.factions.createSenders);
        verify(this.lootApi).createLoot("Alpha");
        assertEquals(1, this.service.getKoths().size());
        KothData koth = this.service.getKoths().get(0);
        assertEquals("Alpha", koth.getName());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000101"), koth.getFactionId());
        assertEquals(300, koth.getCaptime());
        assertEquals(20, koth.getFactionPoints());
        assertSame(cuboid, koth.getCuboid());
        assertEquals("&6", koth.getColor());
        assertSame(loot, koth.getLoot());
        assertTrue(this.repository.saved.isEmpty());
    }

    @Test
    void createKothAbortsBeforeLootWhenFactionCreationFails() {
        this.factions.createFailure = new IllegalArgumentException("faction failed");
        this.service.start();

        assertThrows(IllegalArgumentException.class,
            () -> this.service.createKoth(mock(CommandSender.class), "Alpha", 300, mock(Cuboid.class)));

        verify(this.lootApi, never()).createLoot(any());
        assertTrue(this.service.getKoths().isEmpty());
    }

    @Test
    void deleteKothDisbandsRemovesLootScheduleAndStopsRunningKoth() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            KothData koth = this.koth("Alpha", 300, 5, mock(Faction.class), this.emptyCuboid());
            this.repository.koths = new ArrayList<>(Collections.singletonList(koth));
            this.service.start();
            this.service.startKoth(koth, 60);
            this.listeners.unregistered.clear();
            server.events().clear();
            FakeKothScheduler.FakeTask task = this.scheduler.task;
            CommandSender sender = mock(CommandSender.class);

            this.service.deleteKoth(sender, koth);

            assertEquals(Collections.singletonList(koth.getFactionId()), this.factions.disbandedIds);
            assertEquals(Collections.singletonList(sender), this.factions.disbandSenders);
            verify(this.lootApi).removeLoot("Alpha");
            verify(this.scheduleApi).removeScheduleByName("Alpha");
            assertTrue(this.service.getKoths().isEmpty());
            assertTrue(this.service.getRunningKoths().isEmpty());
            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof KothStopEvent);
            assertSame(koth, ((KothStopEvent) server.events().get(0)).getKoth());
            assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
            assertEquals(1, task.cancelCalls);
            assertTrue(this.repository.saved.isEmpty());
        }
    }

    @Test
    void deleteKothWithoutRunningInstanceOnlyRemovesState() {
        KothData koth = this.koth("Alpha", 300, 5, mock(Faction.class), this.emptyCuboid());
        this.repository.koths = new ArrayList<>(Collections.singletonList(koth));
        this.service.start();
        CommandSender sender = mock(CommandSender.class);

        this.service.deleteKoth(sender, koth);

        assertTrue(this.service.getKoths().isEmpty());
        assertTrue(this.service.getRunningKoths().isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.scheduler.timerCalls);
    }

    @Test
    void startKothRegistersDynamicListenerOnceSchedulesTaskFiresEventAndBroadcasts() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            KothData first = this.koth("Alpha", 300, 5, mock(Faction.class), this.emptyCuboid());
            KothData second = this.koth("Beta", 180, 5, mock(Faction.class), this.emptyCuboid());
            this.repository.koths = new ArrayList<>(Arrays.asList(first, second));
            this.service.start();
            this.messages.startedLines = new ArrayList<>(Arrays.asList("START <koth>", "SECOND"));
            KothEventListener eventListener = (KothEventListener) this.listeners.registered.get(0);

            this.service.startKoth(first);

            assertEquals(2, this.listeners.registered.size());
            assertSame(this.service, this.listeners.registered.get(1));
            assertSame(eventListener, this.listeners.registered.get(0));
            assertEquals(1, this.scheduler.timerCalls);
            assertEquals(0L, this.scheduler.delayTicks);
            assertEquals(20L, this.scheduler.periodTicks);
            assertEquals(1, this.service.getRunningKoths().size());
            RunningKoth running = this.service.getRunningKoths().get(0);
            assertSame(first, running.getKothData());
            assertSame(running, this.service.getRunningKoth("alpha"));
            assertSame(running, this.service.getFirstRunningKoth());
            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof KothStartEvent);
            assertSame(running, ((KothStartEvent) server.events().get(0)).getKoth());
            assertEquals(Collections.singletonList(running), this.formatter.runningCalls);
            assertEquals(Arrays.asList("START <koth>", "SECOND"), this.formatter.runningMessages);
            assertEquals(Arrays.asList("START Alpha", "SECOND"), this.broadcasts.messages);
            assertEquals(300, running.getCapzone().getTime());

            this.service.startKoth(second, 90);

            assertEquals(2, this.listeners.registered.size());
            assertEquals(1, this.scheduler.timerCalls);
            assertEquals(2, this.service.getRunningKoths().size());
            assertSame(running, this.service.getFirstRunningKoth());
            assertEquals(90, this.service.getRunningKoth("Beta").getCapzone().getTime());
            assertEquals(2, server.events().size());
            assertTrue(this.service.isMaxRunningKothsReached());
            this.settings.maxRunningKothsAtSameTime = 3;
            assertFalse(this.service.isMaxRunningKothsReached());
        }
    }

    @Test
    void startKothWithTimeoutDoesNotStartTimerOnSecondCallAndStopsCleanupOnlyWhenEmpty() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            KothData first = this.koth("Alpha", 300, 5, mock(Faction.class), this.emptyCuboid());
            KothData second = this.koth("Beta", 180, 5, mock(Faction.class), this.emptyCuboid());
            this.repository.koths = new ArrayList<>(Arrays.asList(first, second));
            this.service.start();
            this.service.startKoth(first, 60);
            this.service.startKoth(second, 60);
            FakeKothScheduler.FakeTask task = this.scheduler.task;
            server.events().clear();

            this.service.stopKoth(this.service.getRunningKoth("Alpha"));

            assertEquals(1, this.service.getRunningKoths().size());
            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof KothStopEvent);
            assertSame(first, ((KothStopEvent) server.events().get(0)).getKoth());
            assertTrue(this.listeners.unregistered.isEmpty());
            assertEquals(0, task.cancelCalls);

            RunningKoth secondRunning = this.service.getRunningKoth("Beta");
            this.service.stopKoth(secondRunning);

            assertTrue(this.service.getRunningKoths().isEmpty());
            assertEquals(2, server.events().size());
            assertTrue(server.events().get(1) instanceof KothStopEvent);
            assertSame(second, ((KothStopEvent) server.events().get(1)).getKoth());
            assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
            assertEquals(1, task.cancelCalls);
            assertEquals(1, this.scheduler.timerCalls);
        }
    }

    @Test
    void stopAllKothsClearsWithoutStopEventsUnregistersAndCancelsTimer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            KothData first = this.koth("Alpha", 300, 5, mock(Faction.class), this.emptyCuboid());
            KothData second = this.koth("Beta", 180, 5, mock(Faction.class), this.emptyCuboid());
            this.repository.koths = new ArrayList<>(Arrays.asList(first, second));
            this.service.start();
            this.service.startKoth(first, 60);
            this.service.startKoth(second, 60);
            FakeKothScheduler.FakeTask task = this.scheduler.task;
            server.events().clear();

            this.service.stopAllKoths();

            assertTrue(this.service.getRunningKoths().isEmpty());
            assertTrue(server.events().isEmpty());
            assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
            assertEquals(1, task.cancelCalls);
        }
    }

    @Test
    void listKothsUsesLiveMessagesHeaderFooterAndSortedFormatting() {
        KothData beta = this.koth("Beta", 300, 5, mock(Faction.class), this.emptyCuboid());
        KothData alpha = this.koth("Alpha", 300, 5, mock(Faction.class), this.emptyCuboid());
        this.repository.koths = new ArrayList<>(Arrays.asList(beta, alpha));
        this.service.start();
        TestConsoleSender sender = new TestConsoleSender();

        this.service.listKoths(sender);

        assertEquals(Arrays.asList("HEADER", "TITLE", "LIST Alpha", "LIST Beta", "FOOTER"), sender.getMessages());
        assertEquals(Arrays.asList(alpha, beta), this.formatter.kothCalls);

        TestConsoleSender emptySender = new TestConsoleSender();
        KothService emptyService = new KothService(new FakeKothRepository(), this.settings, this.messages,
            this.broadcasts, this.formatter, this.factions, this.signs, () -> this.lootApi,
            () -> this.scheduleApi, this.listeners, this.scheduler);
        emptyService.start();
        emptyService.listKoths(emptySender);

        assertEquals(Collections.singletonList("PNO_KOTHS"), emptySender.getMessages());
        this.messages.kothPrefix = "LIVE";
        this.messages.put(me.qiooip.lazarus.modules.koth.api.KothMessage.KOTH_LIST_NO_KOTHS, "LIVE_NO");
        emptySender.clearMessages();
        emptyService.listKoths(emptySender);
        assertEquals(Collections.singletonList("LIVELIVE_NO"), emptySender.getMessages());
        emptyService.stop();
    }

    @Test
    void togglePlayerCapzoneHandlesRunningZoomJoinDeadAndLeaveBranches() {
        this.service.start();
        RunningKoth running = mock(RunningKoth.class);
        KothData data = mock(KothData.class);
        Cuboid cuboid = mock(Cuboid.class);
        Capzone capzone = mock(Capzone.class);
        when(running.getKothData()).thenReturn(data);
        when(running.getCapzone()).thenReturn(capzone);
        when(data.getCuboid()).thenReturn(cuboid);
        when(capzone.getCuboid()).thenReturn(cuboid);
        Player player = mock(Player.class);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        when(cuboid.contains(location)).thenReturn(false);
        this.service.getRunningKoths().add(running);

        this.service.togglePlayerCapzone(player, true);

        verify(running, never()).onPlayerEnterCapzone(player);
        verify(running, never()).onPlayerLeaveCapzone(player);

        when(cuboid.contains(location)).thenReturn(true);
        when(player.isDead()).thenReturn(false);
        this.service.togglePlayerCapzone(player, true);
        verify(running).onPlayerEnterCapzone(player);

        this.service.togglePlayerCapzone(player, false);
        verify(running).onPlayerLeaveCapzone(player);

        when(player.isDead()).thenReturn(true);
        this.service.togglePlayerCapzone(player, true);
        verify(running, org.mockito.Mockito.times(2)).onPlayerLeaveCapzone(player);
    }

    @Test
    void togglePlayerCapzoneDoesNothingWithoutRunningKoths() {
        this.service.start();
        Player player = mock(Player.class);

        this.service.togglePlayerCapzone(player, true);

        assertTrue(this.service.getRunningKoths().isEmpty());
    }

    @Test
    void moveAndTeleportTransitionsCheckCapzoneAndIgnoreDeadOrSameBlockMoves() {
        this.service.start();
        RunningKoth running = mock(RunningKoth.class);
        KothData data = mock(KothData.class);
        Cuboid cuboid = mock(Cuboid.class);
        Capzone capzone = mock(Capzone.class);
        when(running.getKothData()).thenReturn(data);
        when(running.getCapzone()).thenReturn(capzone);
        when(data.getCuboid()).thenReturn(cuboid);
        when(capzone.getCuboid()).thenReturn(cuboid);
        this.service.getRunningKoths().add(running);
        Player player = mock(Player.class);
        when(player.isDead()).thenReturn(false);
        Location from = location(1, 64, 1);
        Location to = location(2, 64, 1);
        when(cuboid.contains(from)).thenReturn(false);
        when(cuboid.contains(to)).thenReturn(true);
        PlayerMoveEvent move = mock(PlayerMoveEvent.class);
        when(move.getFrom()).thenReturn(from);
        when(move.getTo()).thenReturn(to);
        when(move.getPlayer()).thenReturn(player);

        this.service.onPlayerMove(move);

        verify(running).onPlayerEnterCapzone(player);

        Location sameBlock = location(2, 64, 1);
        PlayerMoveEvent same = mock(PlayerMoveEvent.class);
        when(same.getFrom()).thenReturn(to);
        when(same.getTo()).thenReturn(sameBlock);
        when(same.getPlayer()).thenReturn(player);
        this.service.onPlayerMove(same);
        verify(running, org.mockito.Mockito.times(1)).onPlayerEnterCapzone(player);

        Location outside = location(5, 64, 5);
        when(cuboid.contains(outside)).thenReturn(false);
        PlayerTeleportEvent teleport = mock(PlayerTeleportEvent.class);
        when(teleport.getFrom()).thenReturn(to);
        when(teleport.getTo()).thenReturn(outside);
        when(teleport.getPlayer()).thenReturn(player);
        this.service.onPlayerTeleport(teleport);
        verify(running).onPlayerLeaveCapzone(player);

        when(player.isDead()).thenReturn(true);
        this.service.onPlayerTeleport(teleport);
        verify(running, org.mockito.Mockito.times(1)).onPlayerLeaveCapzone(player);
    }

    @Test
    void joinDeathQuitEventsTogglePlayerCapzone() {
        this.service.start();
        RunningKoth running = mock(RunningKoth.class);
        KothData data = mock(KothData.class);
        Cuboid cuboid = mock(Cuboid.class);
        Capzone capzone = mock(Capzone.class);
        Player player = mock(Player.class);
        Location location = mock(Location.class);
        when(running.getKothData()).thenReturn(data);
        when(running.getCapzone()).thenReturn(capzone);
        when(data.getCuboid()).thenReturn(cuboid);
        when(capzone.getCuboid()).thenReturn(cuboid);
        when(cuboid.contains(location)).thenReturn(true);
        when(player.getLocation()).thenReturn(location);
        when(player.isDead()).thenReturn(false);
        this.service.getRunningKoths().add(running);

        PlayerJoinEvent join = mock(PlayerJoinEvent.class);
        when(join.getPlayer()).thenReturn(player);
        this.service.onPlayerJoin(join);
        verify(running).onPlayerEnterCapzone(player);

        PlayerDeathEvent death = mock(PlayerDeathEvent.class);
        when(death.getEntity()).thenReturn(player);
        this.service.onPlayerDeath(death);
        verify(running).onPlayerLeaveCapzone(player);

        PlayerQuitEvent quit = mock(PlayerQuitEvent.class);
        when(quit.getPlayer()).thenReturn(player);
        this.service.onPlayerQuit(quit);
        verify(running, org.mockito.Mockito.times(2)).onPlayerLeaveCapzone(player);
    }

    private static Location location(int x, int y, int z) {
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        return new Location(world, x, y, z);
    }
}
