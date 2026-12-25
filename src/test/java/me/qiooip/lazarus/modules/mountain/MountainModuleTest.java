package me.qiooip.lazarus.modules.mountain;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.bukkit.command.MountainCommandExecutor;
import me.qiooip.lazarus.modules.mountain.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.mountain.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainClaims;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainFormatter;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainMessages;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainRepository;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainScheduler;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainSelection;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainSettings;
import me.qiooip.lazarus.modules.mountain.support.MutableClock;
import me.qiooip.lazarus.modules.mountain.support.TestConsoleSender;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MountainModuleTest {

    private FakeMountainRepository repository;
    private FakeMountainSettings settings;
    private FakeMountainMessages messages;
    private FakeMountainBroadcasts broadcasts;
    private FakeMountainFormatter formatter;
    private FakeMountainSelection selection;
    private FakeMountainClaims claims;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private FakeMountainScheduler scheduler;
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        this.repository = new FakeMountainRepository();
        this.settings = new FakeMountainSettings();
        this.messages = new FakeMountainMessages();
        this.broadcasts = new FakeMountainBroadcasts();
        this.formatter = new FakeMountainFormatter();
        this.selection = new FakeMountainSelection();
        this.claims = new FakeMountainClaims();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
        this.scheduler = new FakeMountainScheduler();
        this.clock = MutableClock.fixed(1_000L);
    }

    private MountainData mountain(int id) {
        MountainData mountain = mock(MountainData.class);
        when(mountain.getId()).thenReturn(id);
        when(mountain.getType()).thenReturn(MountainType.GLOWSTONE);
        when(mountain.getFaction()).thenReturn(mock(Faction.class));
        return mountain;
    }

    private MountainModule newModule() {
        return new MountainModule(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.selection, this.claims, this.listeners, this.commands, this.scheduler,
            this.clock);
    }

    @Test
    void nameIsMountain() {
        assertEquals("mountain", this.newModule().name());
    }

    @Test
    void startLoadsRegistersCommandAndDelegatesApiThenStopSavesAndCancels() {
        MountainData valid = this.mountain(1);
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        MountainModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(Collections.singletonList(valid), module.getMountains());
        assertEquals(valid, module.getMountain(1));
        assertEquals(null, module.getMountain(2));
        assertEquals(Collections.singletonList(valid), this.listeners.registered);
        assertNotNull(this.scheduler.asyncTask);
        assertEquals("NEXT T-1", module.nextRespawnString());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("mountain", this.commands.registrations.get(0).name);
        assertTrue(this.commands.registrations.get(0).aliases.isEmpty());
        assertEquals(MountainCommandExecutor.class, this.commands.registrations.get(0).handler.getClass());

        TestConsoleSender sender = new TestConsoleSender();
        module.listMountains(sender);
        assertEquals(Arrays.asList("HEADER", "TITLE", "PLAYER M1", "FOOTER"), sender.getMessages());

        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(Collections.singletonList(valid), this.repository.lastSaved);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(Collections.singletonList(valid), this.listeners.unregistered);
        assertTrue(module.getMountains().isEmpty());

        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveCancelOrUnregisterTwice() {
        MountainModule module = this.newModule();

        module.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);
        assertTrue(this.listeners.registered.isEmpty());

        MountainData valid = this.mountain(1);
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutCommandOrSchedule() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        MountainModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void schedulerFailureRollsBackListenersAndCoreStopDoesNotSave() {
        this.scheduler.timerFailure = new IllegalStateException("timer failed");
        MountainData valid = this.mountain(1);
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        this.repository.loadFailure = null;
        MountainModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(Collections.singletonList(valid), this.listeners.registered);
        assertEquals(Collections.singletonList(valid), this.listeners.unregistered);
        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.scheduler.cancelCalls);
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackSavingCancellingAndUnregistering() {
        this.commands.failOnName = "mountain";
        MountainData valid = this.mountain(1);
        this.repository.data = new ArrayList<>(Collections.singletonList(valid));
        MountainModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.saveCalls);
        assertEquals(Collections.singletonList(valid), this.repository.lastSaved);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(Collections.singletonList(valid), this.listeners.unregistered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("mountain", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyMountainModule() {
        List<String> trace = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", trace);
        TraceModule schedule = new TraceModule("schedule", trace);
        MountainModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), trace);

        core.stop("mountain");

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.scheduler.cancelCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), trace);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), trace);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), trace);
    }

    @Test
    void bootstrapDeclaresMountainApiAndModuleAfterKothBeforeLootAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int koth = fieldNames.indexOf("kothManager");
        int mountainApi = fieldNames.indexOf("mountainManager");
        int mountainModule = fieldNames.indexOf("mountainModule");
        int loot = fieldNames.indexOf("lootManager");

        assertTrue(koth >= 0);
        assertTrue(mountainApi > koth);
        assertTrue(mountainModule > mountainApi);
        assertTrue(loot > mountainModule);
        assertFalse(fieldNames.contains("mountainCommandExecutor"));
        assertEquals(MountainApi.class, Lazarus.class.getDeclaredField("mountainManager").getType());
        assertEquals(MountainModule.class, Lazarus.class.getDeclaredField("mountainModule").getType());
        assertEquals(MountainApi.class, Lazarus.class.getMethod("getMountainManager").getReturnType());
        assertEquals(MountainModule.class, Lazarus.class.getMethod("getMountainModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.mountain.MountainManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.mountain.commands.MountainCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.mountain.commands.MountainCreateCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.mountain.task.MountainRespawnTask"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.mountain.MountainData"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.mountain.MountainType"));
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
