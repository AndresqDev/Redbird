package me.qiooip.lazarus.modules.hologram;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.hologram.api.HologramApi;
import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.bukkit.LeaderboardHologram;
import me.qiooip.lazarus.modules.hologram.bukkit.StaticHologram;
import me.qiooip.lazarus.modules.hologram.bukkit.command.HologramCommandExecutor;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramEvents;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramLocationFormatter;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramMessages;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramPackets;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramRepository;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramScheduler;
import me.qiooip.lazarus.modules.hologram.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.hologram.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.hologram.support.TestBukkitServer;
import me.qiooip.lazarus.modules.hologram.support.TestConsoleSender;
import me.qiooip.lazarus.modules.hologram.support.TestPlayer;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HologramModuleTest {

    private TestBukkitServer server;
    private World world;
    private FakeHologramRepository repository;
    private FakeHologramMessages messages;
    private FakeHologramLeaderboards leaderboards;
    private FakeHologramPackets packets;
    private FakeHologramScheduler scheduler;
    private FakeHologramEvents events;
    private RecordingListenerRegistrar listeners;
    private RecordingCommandRegistrar commands;
    private TestPlayer admin;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.repository = new FakeHologramRepository();
        this.messages = new FakeHologramMessages();
        this.leaderboards = new FakeHologramLeaderboards()
            .put(LeaderboardKind.PLAYER_KILLS, Collections.singletonList("H"),
                "#<number> <player>: <value>", Collections.singletonList("F"),
                new LeaderboardEntry("Alice", 10))
            .parameter("playerKills", LeaderboardKind.PLAYER_KILLS);
        this.packets = new FakeHologramPackets();
        this.scheduler = new FakeHologramScheduler();
        this.events = new FakeHologramEvents();
        this.listeners = new RecordingListenerRegistrar();
        this.commands = new RecordingCommandRegistrar();
        this.admin = new TestPlayer("Admin", this.world).permission("lazarus.holograms");
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private HologramModule newModule() {
        return new HologramModule(this.repository, this.messages, this.leaderboards, this.packets,
            this.scheduler, this.events, new FakeHologramLocationFormatter(), this.listeners, this.commands);
    }

    @Test
    void nameIsHologram() {
        assertEquals("hologram", this.newModule().name());
    }

    @Test
    void startSchedulesEnableRegistersCommandAndStopTearsDown() {
        HologramModule module = this.newModule();

        module.start();

        assertEquals(Arrays.asList(20L), this.scheduler.syncLaterDelays);
        assertEquals(1, this.commands.registrations.size());
        RecordingCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("hologram", registration.name);
        assertEquals(Collections.singletonList("holo"), registration.aliases);
        assertTrue(registration.handler instanceof HologramCommandExecutor);
        assertNull(module.getHolograms());
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.events.bindCalls);

        this.scheduler.runAllSyncLater();

        assertEquals(1, this.repository.loadCalls);
        assertNotNull(module.getHolograms());
        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.scheduler.timerSchedules);

        this.server.addOnline(this.admin);
        assertTrue(registration.handler.execute(this.admin.asPlayer(), "hologram",
            new String[] {"create", "normal"}));
        assertEquals(1, module.getHolograms().size());
        Hologram created = module.getHologramById(1);
        assertTrue(created instanceof StaticHologram);
        assertEquals(Collections.singletonList("PCREATE_CREATED"), this.admin.messages());

        this.messages.put(HologramMessage.LIST_FORMAT, "F:<id>:<location>");
        TestConsoleSender console = new TestConsoleSender("lazarus.holograms");
        assertTrue(registration.handler.execute(console, "hologram", new String[] {"list"}));
        assertEquals(Arrays.asList("COMMAND_HEADER", "LIST_TITLE", "", "F:1:0, 65, 0 (world)",
            "COMMAND_FOOTER"), console.getMessages());

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.repository.saved.get(0).size());
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertEquals(1, this.events.unbindCalls);
        assertTrue(registration.handler.tabComplete(this.admin.asPlayer(), "hologram", new String[] {""}).isEmpty());
    }

    @Test
    void apiMethodsDelegateToService() {
        HologramModule module = this.newModule();
        module.start();
        this.scheduler.runAllSyncLater();
        this.server.addOnline(this.admin);
        this.admin.location(0.5D, 64.0D, 0.5D);

        module.createHologram(this.admin.asPlayer(), "playerKills");
        assertEquals(1, module.getHolograms().size());
        Hologram created = module.getHologramById(1);
        assertTrue(created instanceof LeaderboardHologram);
        assertEquals(LeaderboardKind.PLAYER_KILLS, ((LeaderboardHologram) created).getLeaderboardType());

        module.createHologram(this.admin.asPlayer(), "normal");
        assertEquals(2, module.getHolograms().size());
        module.addHologramLine(this.admin.asPlayer(), 2, "line");
        assertEquals(2, ((StaticHologram) module.getHologramById(2)).getLines().size());
        module.insertHologramLine(this.admin.asPlayer(), 2, 2, "inserted");
        module.updateHologramLine(this.admin.asPlayer(), 2, 1, "changed");
        module.removeHologramLine(this.admin.asPlayer(), 2, 2);
        assertEquals(Arrays.asList("changed", "line"), ((StaticHologram) module.getHologramById(2)).getLines());
        module.teleportHologram(this.admin.asPlayer(), 2);
        module.teleportToTheHologram(this.admin.asPlayer(), 2);
        module.listAllHolograms(this.admin.asPlayer());

        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS, new LeaderboardEntry("Solo", 7));
        module.updateLeaderboardHologram(LeaderboardKind.PLAYER_KILLS);
        this.events.fire(LeaderboardKind.PLAYER_KILLS);

        module.removeHologramById(2);
        assertEquals(1, module.getHolograms().size());
        module.addHologram(new StaticHologram(5, new Location(this.world, 0.5D, 64.0D, 0.5D)));
        assertEquals(2, module.getHolograms().size());
        module.deleteHologram(this.admin.asPlayer(), 5);
        assertEquals(1, module.getHolograms().size());

        module.stop();
        assertEquals(1, this.repository.saved.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotDoubleSaveOrUnbind() {
        HologramModule module = this.newModule();

        module.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.events.unbindCalls);

        module.start();
        this.scheduler.runAllSyncLater();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.scheduler.cancelCalls);
    }

    @Test
    void commandRegistrationFailureRollsBackThroughCoreWithoutLoadingOrSaving() {
        this.commands.failOnName = "hologram";
        HologramModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.repository.loadCalls);
        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertEquals(1, this.commands.registrations.size());
        assertNull(module.getHolograms());
        CommandHandler handler = this.commands.registrations.get(0).handler;
        assertTrue(handler.tabComplete(this.admin.asPlayer(), "hologram", new String[] {""}).isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void listenerRegistrationFailurePropagatesWithRenderTaskCreatedLikeLegacyEnable() {
        HologramModule module = this.newModule();
        module.start();
        this.listeners.failOnRegister = true;

        assertThrows(IllegalStateException.class, this.scheduler::runAllSyncLater);

        assertEquals(1, this.repository.loadCalls);
        assertNotNull(module.getHolograms());
        assertEquals(1, this.scheduler.timerSchedules);
        assertNotNull(this.scheduler.timerTask);
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.events.bindCalls);

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.scheduler.cancelCalls);
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.events.unbindCalls);
    }

    @Test
    void namedCoreStopStopsOnlyHologramModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        HologramModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        this.scheduler.runAllSyncLater();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("hologram");

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresHologramApiAndModuleAtLegacyPosition() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handler = fieldNames.indexOf("handlerManager");
        int hologramApi = fieldNames.indexOf("hologramManager");
        int hologramModule = fieldNames.indexOf("hologramModule");
        int conquest = fieldNames.indexOf("conquestManager");

        assertTrue(handler >= 0);
        assertTrue(hologramApi > handler);
        assertTrue(hologramModule > hologramApi);
        assertTrue(conquest > hologramModule);
        assertEquals(HologramApi.class, Lazarus.class.getDeclaredField("hologramManager").getType());
        assertEquals(HologramModule.class, Lazarus.class.getDeclaredField("hologramModule").getType());
        assertEquals(HologramApi.class, Lazarus.class.getMethod("getHologramManager").getReturnType());
        assertEquals(HologramModule.class, Lazarus.class.getMethod("getHologramModule").getReturnType());
        assertFalse(fieldNames.contains("hologramCommandExecutor"));
        assertThrows(NoSuchFieldException.class, () -> Lazarus.class.getDeclaredField("hologramCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.hologram.HologramManager"));
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> stops;

        private TraceModule(String name, List<String> stops) {
            this.name = name;
            this.stops = stops;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.stops.add("start:" + this.name);
        }

        @Override
        public void stop() {
            this.stops.add("stop:" + this.name);
        }
    }
}
