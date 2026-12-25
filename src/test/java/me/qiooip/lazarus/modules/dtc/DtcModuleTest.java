package me.qiooip.lazarus.modules.dtc;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.bukkit.command.DtcCommandExecutor;
import me.qiooip.lazarus.modules.dtc.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcEvents;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcLoot;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcMessages;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcRepository;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcRewards;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcSelection;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcSettings;
import me.qiooip.lazarus.modules.dtc.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.dtc.support.MutableClock;
import me.qiooip.lazarus.modules.dtc.support.TestConsoleSender;
import me.qiooip.lazarus.modules.dtc.support.TestDtcLocation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DtcModuleTest {

    private FakeDtcRepository repository;
    private FakeDtcSettings settings;
    private FakeDtcMessages messages;
    private FakeDtcBroadcasts broadcasts;
    private FakeDtcLocationFormatter formatter;
    private FakeDtcEvents events;
    private FakeDtcRewards rewards;
    private FakeDtcSelection selection;
    private FakeDtcLoot loot;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private MutableClock clock;
    private Block block;
    private Location location;
    private World world;

    @BeforeEach
    void setUp() {
        this.block = mock(Block.class);
        this.location = TestDtcLocation.create(1100, 4, 1100, this.block);
        when(this.block.getLocation()).thenReturn(this.location);
        this.world = this.location.getWorld();
        this.repository = new FakeDtcRepository();
        this.repository.data.setLocation(this.location);
        this.settings = new FakeDtcSettings();
        this.messages = new FakeDtcMessages();
        this.broadcasts = new FakeDtcBroadcasts();
        this.formatter = new FakeDtcLocationFormatter();
        this.events = new FakeDtcEvents();
        this.rewards = new FakeDtcRewards();
        this.selection = new FakeDtcSelection();
        this.loot = new FakeDtcLoot();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
        this.clock = MutableClock.fixed(1_000L);
    }

    private DtcModule newModule() {
        return new DtcModule(this.repository, this.settings, this.messages, this.broadcasts, this.formatter,
            this.events, this.rewards, this.selection, this.loot, this.listeners, this.commands, this.clock);
    }

    @Test
    void nameIsDtc() {
        assertEquals("dtc", this.newModule().name());
    }

    @Test
    void startLoadsRegistersCommandAndDelegatesApiThenStopSavesUnbindsAndDisables() {
        DtcModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("dtc", this.commands.registrations.get(0).name);
        assertEquals(Arrays.asList("destroythecore"), this.commands.registrations.get(0).aliases);
        assertEquals(DtcCommandExecutor.class, this.commands.registrations.get(0).handler.getClass());
        assertSame(this.repository.data, module.getDtcData());
        assertFalse(module.isActive());

        TestConsoleSender sender = new TestConsoleSender();
        module.startDtc(sender, 4);

        assertTrue(module.isActive());
        assertEquals(4, module.getBreaksLeft());
        verify(this.block).setType(Material.OBSIDIAN);

        Player winner = mock(Player.class);
        when(winner.getName()).thenReturn("Winner");
        when(winner.getWorld()).thenReturn(this.world);
        module.stopDtc(winner);

        assertFalse(module.isActive());
        assertEquals(1, this.events.destroyedEvents.size());
        assertSame(winner, this.rewards.winners.get(0));
        verify(this.block).setType(Material.AIR);
        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());

        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(this.repository.data, this.repository.lastSaved);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.repository.loadCalls);

        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void stopWhileActiveSavesStopsAndFiresStopEvent() {
        DtcModule module = this.newModule();
        module.start();
        module.startDtc(new TestConsoleSender(), 9);

        module.stop();

        assertFalse(module.isActive());
        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.events.stopEvents.size());
        assertTrue(this.events.destroyedEvents.isEmpty());
        assertTrue(this.rewards.winners.isEmpty());
        verify(this.block).setType(Material.AIR);
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnbindTwice() {
        DtcModule module = this.newModule();

        module.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);

        module.start();
        module.startDtc(new TestConsoleSender(), 2);
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.events.stopEvents.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutBindCommandOrSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        DtcModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertEquals(0, this.repository.saveCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void commandRegistrationFailureRollsBackSavingAndUnbinding() {
        this.commands.failOnName = "dtc";
        DtcModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.bindCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("dtc", this.commands.registrations.get(0).name);
        assertTrue(this.listeners.registered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyDtcModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        DtcModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("dtc");

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDtcApiAndModuleBeforeKillTheKingAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int dragon = fieldNames.indexOf("enderDragonManager");
        int dtcApi = fieldNames.indexOf("dtcManager");
        int dtcModule = fieldNames.indexOf("dtcModule");
        int killTheKing = fieldNames.indexOf("killTheKingManager");

        assertTrue(dragon >= 0);
        assertTrue(dtcApi > dragon);
        assertTrue(dtcModule > dtcApi);
        assertTrue(killTheKing > dtcModule);
        assertFalse(fieldNames.contains("dtcCommandExecutor"));
        assertEquals(DtcApi.class, Lazarus.class.getDeclaredField("dtcManager").getType());
        assertEquals(DtcModule.class, Lazarus.class.getDeclaredField("dtcModule").getType());
        assertEquals(DtcApi.class, Lazarus.class.getMethod("getDtcManager").getReturnType());
        assertEquals(DtcModule.class, Lazarus.class.getMethod("getDtcModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dtc.DtcManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dtc.listener.DtcEventListener"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dtc.commands.DtcCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dtc.commands.DtcAreaCommand"));
        assertEquals("me.qiooip.lazarus.games.dtc.DtcData",
            Class.forName("me.qiooip.lazarus.games.dtc.DtcData").getName());
        assertEquals("me.qiooip.lazarus.games.dtc.event.DtcStartEvent",
            Class.forName("me.qiooip.lazarus.games.dtc.event.DtcStartEvent").getName());
        assertEquals("me.qiooip.lazarus.games.dtc.event.DtcStopEvent",
            Class.forName("me.qiooip.lazarus.games.dtc.event.DtcStopEvent").getName());
        assertEquals("me.qiooip.lazarus.games.dtc.event.DtcDestroyedEvent",
            Class.forName("me.qiooip.lazarus.games.dtc.event.DtcDestroyedEvent").getName());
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
