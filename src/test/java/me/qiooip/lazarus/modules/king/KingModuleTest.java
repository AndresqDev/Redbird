package me.qiooip.lazarus.modules.king;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.king.api.KingApi;
import me.qiooip.lazarus.modules.king.bukkit.command.KillTheKingCommandExecutor;
import me.qiooip.lazarus.modules.king.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.king.support.FakeKingBroadcasts;
import me.qiooip.lazarus.modules.king.support.FakeKingEvents;
import me.qiooip.lazarus.modules.king.support.FakeKingFormatter;
import me.qiooip.lazarus.modules.king.support.FakeKingMessages;
import me.qiooip.lazarus.modules.king.support.FakeKingPlayers;
import me.qiooip.lazarus.modules.king.support.FakeKingRewards;
import me.qiooip.lazarus.modules.king.support.FakeKingSettings;
import me.qiooip.lazarus.modules.king.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.king.support.MutableClock;
import me.qiooip.lazarus.modules.king.support.TestKingLocation;
import me.qiooip.lazarus.modules.king.support.TestKingPlayer;
import me.qiooip.lazarus.modules.kits.api.KitsApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class KingModuleTest {

    private KitsApi kits;
    private FakeKingSettings settings;
    private FakeKingMessages messages;
    private FakeKingBroadcasts broadcasts;
    private FakeKingFormatter formatter;
    private FakeKingRewards rewards;
    private FakeKingEvents events;
    private FakeKingPlayers players;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        this.kits = mock(KitsApi.class);
        this.settings = new FakeKingSettings();
        this.messages = new FakeKingMessages();
        this.broadcasts = new FakeKingBroadcasts();
        this.formatter = new FakeKingFormatter();
        this.rewards = new FakeKingRewards();
        this.events = new FakeKingEvents();
        this.players = new FakeKingPlayers();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
        this.clock = MutableClock.fixed(1_000L);
    }

    private KingModule newModule() {
        return new KingModule(this.kits, this.settings, this.messages, this.broadcasts, this.formatter,
            this.rewards, this.events, this.players, this.listeners, this.commands, this.clock);
    }

    @Test
    void nameIsKing() {
        assertEquals("king", this.newModule().name());
    }

    @Test
    void startRegistersListenerCommandAndDelegatesApiThenStopUnbinds() {
        KingModule module = this.newModule();

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("killtheking", this.commands.registrations.get(0).name);
        assertEquals(Arrays.asList("ktk", "king"), this.commands.registrations.get(0).aliases);
        assertEquals(KillTheKingCommandExecutor.class, this.commands.registrations.get(0).handler.getClass());
        assertFalse(module.isActive());
        assertEquals("PEXCEPTION_NOT_RUNNING", module.getKingLocationString());

        TestKingPlayer king = new TestKingPlayer("King");
        king.setLocation(TestKingLocation.create(10, 70, 20));
        module.startKillTheKing(king.asPlayer());

        assertTrue(module.isActive());
        assertEquals("King", module.getKingName());
        assertEquals("world", module.getKingWorld());
        assertEquals("10,20", module.getKingLocation());
        assertEquals("PKING_LOCATION world:10,70,20", module.getKingLocationString());
        assertEquals("D0", module.getTimeLasted());

        module.stopKillTheKing(false);

        assertFalse(module.isActive());
        assertEquals(Arrays.asList("clear", "armor:null"), king.inventoryEvents());

        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.listeners.registered.size());

        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void stopWhileActiveClearsStateWithoutClearingInventory() {
        KingModule module = this.newModule();
        module.start();
        TestKingPlayer king = new TestKingPlayer("King");
        king.setLocation(TestKingLocation.create(5, 6, 7));
        module.startKillTheKing(king.asPlayer());

        module.stop();

        assertFalse(module.isActive());
        assertTrue(king.inventoryEvents().isEmpty());
        assertEquals("PEXCEPTION_NOT_RUNNING", module.getKingLocationString());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnbindOrUnregisterTwice() {
        KingModule module = this.newModule();

        module.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);

        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void killedListenerBindFailureRollsBackThroughCoreWithoutCommand() {
        this.events.bindFailure = new IllegalStateException("bind failed");
        KingModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void commandRegistrationFailureRollsBackListenerAndDestroyedBinding() {
        this.commands.failOnName = "killtheking";
        KingModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("killtheking", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyKingModule() {
        List<String> trace = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", trace);
        TraceModule schedule = new TraceModule("schedule", trace);
        KingModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), trace);

        core.stop("king");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.events.unbindCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), trace);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), trace);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), trace);
    }

    @Test
    void bootstrapDeclaresKingApiAndModuleAfterDtcBeforeKothAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int dtcModule = fieldNames.indexOf("dtcModule");
        int kingApi = fieldNames.indexOf("killTheKingManager");
        int kingModule = fieldNames.indexOf("killTheKingModule");
        int koth = fieldNames.indexOf("kothManager");

        assertTrue(dtcModule >= 0);
        assertTrue(kingApi > dtcModule);
        assertTrue(kingModule > kingApi);
        assertTrue(koth > kingModule);
        assertFalse(fieldNames.contains("killTheKingCommandExecutor"));
        assertEquals(KingApi.class, Lazarus.class.getDeclaredField("killTheKingManager").getType());
        assertEquals(KingModule.class, Lazarus.class.getDeclaredField("killTheKingModule").getType());
        assertEquals(KingApi.class, Lazarus.class.getMethod("getKillTheKingManager").getReturnType());
        assertEquals(KingModule.class, Lazarus.class.getMethod("getKillTheKingModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.king.KillTheKingManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.king.commands.KillTheKingCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.king.commands.KillTheKingStartCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.king.commands.KillTheKingStopCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.king.event.KingKilledEvent"));
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> trace;

        private TraceModule(String name, List<String> trace) {
            this.name = name;
            this.trace = trace;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.trace.add("start:" + this.name);
        }

        @Override
        public void stop() {
            this.trace.add("stop:" + this.name);
        }
    }
}
