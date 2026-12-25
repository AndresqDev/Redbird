package me.qiooip.lazarus.modules.conquest.bukkit;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.games.conquest.event.ConquestStartEvent;
import me.qiooip.lazarus.games.conquest.event.ConquestStopEvent;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestEvents;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFactions;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFormatter;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestMessages;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestRepository;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSettings;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSigns;
import me.qiooip.lazarus.modules.conquest.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.conquest.support.TestBukkitServer;
import me.qiooip.lazarus.modules.conquest.support.TestConsoleSender;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConquestServiceTest {

    private TestBukkitServer server;
    private Field lazarusField;
    private Object oldLazarus;
    private FakeConquestRepository repository;
    private FakeConquestSettings settings;
    private FakeConquestMessages messages;
    private FakeConquestBroadcasts broadcasts;
    private FakeConquestFormatter formatter;
    private FakeConquestFactions factions;
    private FakeConquestEvents events;
    private FakeConquestSigns signs;
    private LootApi lootApi;
    private FakeListenerRegistrar listeners;
    private ConquestService service;

    @BeforeEach
    void setUp() throws Exception {
        this.server = TestBukkitServer.install();
        this.lazarusField = Lazarus.class.getDeclaredField("instance");
        this.lazarusField.setAccessible(true);
        this.oldLazarus = this.lazarusField.get(null);
        this.lazarusField.set(null, mock(Lazarus.class));
        BukkitTask task = mock(BukkitTask.class);
        when(task.getTaskId()).thenReturn(1);
        when(this.server.scheduler().runTaskTimerAsynchronously(any(Plugin.class), any(Runnable.class),
            anyLong(), anyLong())).thenReturn(task);
        this.repository = new FakeConquestRepository();
        this.settings = new FakeConquestSettings();
        this.messages = new FakeConquestMessages();
        this.broadcasts = new FakeConquestBroadcasts();
        this.formatter = new FakeConquestFormatter();
        this.factions = new FakeConquestFactions();
        this.events = new FakeConquestEvents();
        this.signs = new FakeConquestSigns();
        this.lootApi = mock(LootApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.service = new ConquestService(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.factions, this.events, this.signs, () -> this.lootApi, this.listeners);
    }

    @AfterEach
    void tearDown() throws Exception {
        try {
            this.service.stop();
        } finally {
            this.server.close();
            this.lazarusField.set(null, this.oldLazarus);
        }
    }

    private ConquestData dataWithEmptyCuboids() {
        Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
        for(ZoneType type : ZoneType.values()) {
            Cuboid cuboid = mock(Cuboid.class);
            when(cuboid.getPlayers()).thenReturn(Stream.empty());
            cuboids.put(type, cuboid);
        }
        return this.dataWithCuboids(cuboids);
    }

    private ConquestData dataWithCuboids(Map<ZoneType, Cuboid> cuboids) {
        ConquestData data = mock(ConquestData.class);
        when(data.getCuboids()).thenReturn(cuboids);
        return data;
    }

    private void injectRunning(RunningConquest running) throws Exception {
        Field field = ConquestService.class.getDeclaredField("runningConquest");
        field.setAccessible(true);
        field.set(this.service, running);
    }

    private RunningConquest mockRunning() {
        RunningConquest running = mock(RunningConquest.class);
        when(running.getCapzones()).thenReturn(new EnumMap<>(ZoneType.class));
        return running;
    }

    private RunningConquest startConquestWithRunning() {
        ConquestData data = this.dataWithEmptyCuboids();
        this.repository.conquest = data;
        this.repository.contentPresent = false;
        when(this.lootApi.getLootByName("Conquest")).thenReturn(mock(LootData.class));
        this.service.start();
        this.service.startConquest(mock(CommandSender.class));
        return this.service.getRunningConquest();
    }

    @Test
    void startLoadsRegistersSignListenerAndSetsDeathbanOnlyWithContent() {
        ConquestData data = mock(ConquestData.class);
        this.repository.conquest = data;
        this.repository.contentPresent = true;

        this.service.start();

        assertEquals(1, this.repository.loadCalls);
        assertSame(data, this.service.getConquest());
        assertEquals(Collections.singletonList(data), this.factions.deathbanConquests);
        assertEquals(Collections.singletonList(true), this.factions.deathbanValues);
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof ConquestEventListener);

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(data, this.repository.lastSaved);
        assertEquals(Collections.singletonList(this.listeners.registered.get(0)), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void startWithoutContentDoesNotTouchFactionDeathban() {
        ConquestData data = mock(ConquestData.class);
        this.repository.conquest = data;
        this.repository.contentPresent = false;

        this.service.start();

        assertSame(data, this.service.getConquest());
        assertTrue(this.factions.deathbanValues.isEmpty());
        assertEquals(1, this.listeners.registered.size());
    }

    @Test
    void stopBeforeStartDoesNothingAndLoadFailurePreventsListenerAndSave() {
        this.service.stop();
        assertEquals(0, this.repository.saveCalls);
        assertTrue(this.listeners.registered.isEmpty());

        this.repository.loadFailure = new IllegalStateException("load failed");
        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.repository.saveCalls);
    }

    @Test
    void listenerFailurePreventsStartedFlagSaveAndUnregister() {
        this.listeners.failOnRegisterCall = 0;

        assertThrows(IllegalStateException.class, () -> this.service.start());
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.repository.saveCalls);
    }

    @Test
    void stopSavesPropagatesFailureAndStillUnregistersAndStopsActive() throws Exception {
        this.repository.conquest = this.dataWithEmptyCuboids();
        this.repository.contentPresent = false;
        this.service.start();
        RunningConquest running = this.mockRunning();
        this.injectRunning(running);
        this.repository.saveFailure = new IllegalStateException("save failed");

        assertThrows(IllegalStateException.class, () -> this.service.stop());

        verify(running).cancel();
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.service.getRunningConquest());
        assertFalse(this.service.isActive());
        assertEquals(1, this.listeners.unregistered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void startConquestNotSetupSendsMessageAndDoesNotBindOrCreateRunning() {
        ConquestData data = new ConquestData();
        this.repository.conquest = data;
        this.service.start();
        TestConsoleSender sender = new TestConsoleSender();

        this.service.startConquest(sender);

        assertEquals(Collections.singletonList("PNOT_SETUP"), sender.getMessages());
        assertEquals(0, this.events.bindCalls);
        assertEquals(1, this.listeners.registered.size());
        assertFalse(this.service.isActive());
    }

    @Test
    void startConquestBindsRegistersDeathbanFalseRunsStartEventAndBroadcastsStartedLines() {
        ConquestData data = this.dataWithEmptyCuboids();
        this.repository.conquest = data;
        this.repository.contentPresent = false;
        LootData loot = mock(LootData.class);
        when(this.lootApi.getLootByName("Conquest")).thenReturn(loot);
        this.service.start();

        this.service.startConquest(mock(CommandSender.class));

        assertTrue(this.service.isActive());
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.bound);
        assertEquals(2, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(1));
        assertEquals(Collections.singletonList(false), this.factions.deathbanValues);
        assertSame(data, this.factions.deathbanConquests.get(0));
        verify(this.lootApi).getLootByName("Conquest");
        RunningConquest running = this.service.getRunningConquest();
        assertSame(data, running.getConquest());
        assertSame(loot, running.getLoot());
        assertEquals(Collections.singletonList("F:STARTED <points> <red_location>"), this.broadcasts.messages);
        assertEquals(Collections.singletonList(data), this.formatter.formattedData);
        assertEquals(Collections.singletonList("STARTED <points> <red_location>"),
            this.formatter.formattedMessages);
        assertEquals(1, this.server.events().size());
        assertTrue(this.server.events().get(0) instanceof ConquestStartEvent);
        assertSame(running, ((ConquestStartEvent) this.server.events().get(0)).getConquest());
    }

    @Test
    void stopConquestFalseSetsDeathbanBackTrueUnbindsUnregistersCancelsAndFiresStopEvent() {
        this.startConquestWithRunning();
        this.server.events().clear();

        this.service.stopConquest(false);

        assertFalse(this.service.isActive());
        assertNull(this.service.getRunningConquest());
        assertEquals(Arrays.asList(false, true), this.factions.deathbanValues);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(1, this.server.events().size());
        assertTrue(this.server.events().get(0) instanceof ConquestStopEvent);
    }

    @Test
    void stopConquestTrueSkipsDeathbanResetAndInactiveStopThrowsAfterUnbinding() {
        this.startConquestWithRunning();

        this.service.stopConquest(true);

        assertEquals(Collections.singletonList(false), this.factions.deathbanValues);
        assertEquals(1, this.events.unbindCalls);
        assertFalse(this.service.isActive());

        assertThrows(NullPointerException.class, () -> this.service.stopConquest(false));
        assertEquals(Arrays.asList(false, true), this.factions.deathbanValues);
        assertEquals(2, this.events.unbindCalls);
    }

    @Test
    void togglePlayerCapzoneChecksActiveCuboidDeadAndJoinBranches() throws Exception {
        Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
        for(ZoneType type : ZoneType.values()) {
            cuboids.put(type, mock(Cuboid.class));
        }
        this.repository.conquest = this.dataWithCuboids(cuboids);
        this.service.start();
        Player player = mock(Player.class);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        when(cuboids.get(ZoneType.RED).contains(location)).thenReturn(true);

        this.service.togglePlayerCapzone(player, true);
        assertNull(this.service.getRunningConquest());

        RunningConquest running = this.mockRunning();
        this.injectRunning(running);
        when(player.isDead()).thenReturn(false);

        this.service.togglePlayerCapzone(player, true);
        verify(running).onPlayerEnterCapzone(player, ZoneType.RED);

        this.service.togglePlayerCapzone(player, false);
        verify(running).onPlayerLeaveCapzone(player, ZoneType.RED);

        when(player.isDead()).thenReturn(true);
        this.service.togglePlayerCapzone(player, true);
        verify(running, org.mockito.Mockito.times(2)).onPlayerLeaveCapzone(player, ZoneType.RED);
    }

    @Test
    void checkCapzoneTransitionsHandleMoveTeleportAndDeadState() throws Exception {
        Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
        Cuboid red = mock(Cuboid.class);
        for(ZoneType type : ZoneType.values()) {
            cuboids.put(type, type == ZoneType.RED ? red : mock(Cuboid.class));
        }
        this.repository.conquest = this.dataWithCuboids(cuboids);
        this.service.start();
        RunningConquest running = this.mockRunning();
        this.injectRunning(running);
        Player player = mock(Player.class);
        when(player.isDead()).thenReturn(false);
        Location from = location(1, 64, 1);
        Location to = location(2, 64, 1);
        when(red.contains(from)).thenReturn(false);
        when(red.contains(to)).thenReturn(true);

        this.service.onPlayerMove(new PlayerMoveEvent(player, from, to));
        verify(running).onPlayerEnterCapzone(player, ZoneType.RED);

        Location sameBlock = location(2, 64, 1);
        this.service.onPlayerMove(new PlayerMoveEvent(player, to, sameBlock));
        verify(running, org.mockito.Mockito.times(1)).onPlayerEnterCapzone(player, ZoneType.RED);

        Location outside = location(5, 64, 5);
        when(red.contains(outside)).thenReturn(false);
        this.service.onPlayerTeleport(new PlayerTeleportEvent(player, to, outside));
        verify(running).onPlayerLeaveCapzone(player, ZoneType.RED);

        when(player.isDead()).thenReturn(true);
        this.service.onPlayerTeleport(new PlayerTeleportEvent(player, to, outside));
        verify(running, org.mockito.Mockito.times(1)).onPlayerLeaveCapzone(player, ZoneType.RED);
    }

    @Test
    void joinDeathAndQuitEventsToggleCapzoneAndPenalizeDeath() throws Exception {
        Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
        Cuboid red = mock(Cuboid.class);
        for(ZoneType type : ZoneType.values()) {
            cuboids.put(type, type == ZoneType.RED ? red : mock(Cuboid.class));
        }
        this.repository.conquest = this.dataWithCuboids(cuboids);
        this.service.start();
        RunningConquest running = this.mockRunning();
        this.injectRunning(running);
        Player player = mock(Player.class);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        when(player.isDead()).thenReturn(false);
        when(red.contains(location)).thenReturn(true);

        this.service.onPlayerJoin(new PlayerJoinEvent(player, "joined"));
        verify(running).onPlayerEnterCapzone(player, ZoneType.RED);

        this.service.onPlayerDeath(new PlayerDeathEvent(player, Collections.emptyList(), 0, "death"));
        verify(running).onPlayerLeaveCapzone(player, ZoneType.RED);
        assertEquals(Collections.singletonList(player), this.factions.penaltyPlayers);
        assertEquals(Collections.singletonList(running), this.factions.penaltyRunnings);
        assertEquals(Collections.singletonList(20), this.factions.penalties);

        this.service.onPlayerQuit(new PlayerQuitEvent(player, "quit"));
        verify(running, org.mockito.Mockito.times(2)).onPlayerLeaveCapzone(player, ZoneType.RED);
    }

    @Test
    void onDeathDelegatesPenaltyToFactionsPort() throws Exception {
        this.repository.conquest = this.dataWithEmptyCuboids();
        this.service.start();
        RunningConquest running = this.mockRunning();
        this.injectRunning(running);
        Player player = mock(Player.class);

        this.service.onDeath(player);

        assertEquals(Collections.singletonList(player), this.factions.penaltyPlayers);
        assertEquals(Collections.singletonList(running), this.factions.penaltyRunnings);
        assertEquals(Collections.singletonList(20), this.factions.penalties);
    }

    private static Location location(int x, int y, int z) {
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        return new Location(world, x, y, z);
    }
}
