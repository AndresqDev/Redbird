package me.qiooip.lazarus.modules.koth;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.bukkit.KothEventListener;
import me.qiooip.lazarus.modules.koth.bukkit.command.KothCommandExecutor;
import me.qiooip.lazarus.modules.koth.support.FakeCommandRegistrar;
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
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.schedule.api.ScheduleApi;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KothModuleTest {

    private FakeKothRepository repository;
    private FakeKothSettings settings;
    private FakeKothMessages messages;
    private FakeKothBroadcasts broadcasts;
    private FakeKothFormatter formatter;
    private FakeKothFactions factions;
    private FakeKothSelection selection;
    private FakeKothSigns signs;
    private LootApi lootApi;
    private ScheduleApi scheduleApi;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private FakeKothScheduler scheduler;

    @BeforeEach
    void setUp() {
        this.repository = new FakeKothRepository();
        this.settings = new FakeKothSettings();
        this.messages = new FakeKothMessages();
        this.broadcasts = new FakeKothBroadcasts();
        this.formatter = new FakeKothFormatter();
        this.factions = new FakeKothFactions();
        this.selection = new FakeKothSelection();
        this.signs = new FakeKothSigns();
        this.lootApi = mock(LootApi.class);
        this.scheduleApi = mock(ScheduleApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
        this.scheduler = new FakeKothScheduler();
    }

    private KothModule newModule() {
        return new KothModule(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.factions, this.selection, this.signs, () -> this.lootApi,
            () -> this.scheduleApi, this.listeners, this.commands, this.scheduler);
    }

    @Test
    void nameIsKoth() {
        assertEquals("koth", this.newModule().name());
    }

    @Test
    void startLoadsRegistersListenerAndCommandAndDelegatesApiThenStopSavesAndUnregisters() {
        KothModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof KothEventListener);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("koth", this.commands.registrations.get(0).name);
        assertTrue(this.commands.registrations.get(0).aliases.isEmpty());
        assertEquals(KothCommandExecutor.class, this.commands.registrations.get(0).handler.getClass());
        assertTrue(module.getKoths().isEmpty());
        assertNull(module.getKoth("Missing"));
        assertTrue(module.getRunningKoths().isEmpty());
        assertNull(module.getRunningKoth("Missing"));
        assertNull(module.getFirstRunningKoth());

        Cuboid cuboid = mock(Cuboid.class);
        LootData loot = mock(LootData.class);
        CommandSender sender = mock(CommandSender.class);
        when(this.lootApi.createLoot("Alpha")).thenReturn(loot);
        module.createKoth(sender, "Alpha", 120, cuboid);
        assertNotNull(module.getKoth("Alpha"));
        assertEquals(1, module.getKoths().size());

        module.deleteKoth(sender, module.getKoth("Alpha"));
        verify(this.lootApi).removeLoot("Alpha");
        verify(this.scheduleApi).removeScheduleByName("Alpha");
        assertTrue(module.getKoths().isEmpty());
        assertEquals(1, this.factions.disbandedIds.size());

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertTrue(module.getKoths().isEmpty());
        module.stop();
        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregister() {
        KothModule module = this.newModule();

        module.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());

        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutCommandOrListener() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        KothModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void listenerFailureRollsBackWithoutCommandsOrSave() {
        this.listeners.failOnRegisterCall = 0;
        KothModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "koth";
        KothModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("koth", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyKothModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        KothModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("koth");

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresKothApiAndModuleBetweenKingAndMountainAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int king = fieldNames.indexOf("killTheKingModule");
        int kothApi = fieldNames.indexOf("kothManager");
        int kothModule = fieldNames.indexOf("kothModule");
        int mountain = fieldNames.indexOf("mountainManager");

        assertTrue(king >= 0);
        assertTrue(kothApi > king);
        assertTrue(kothModule > kothApi);
        assertTrue(mountain > kothModule);
        assertTrue(!fieldNames.contains("kothCommandExecutor"));
        assertEquals(KothApi.class, Lazarus.class.getDeclaredField("kothManager").getType());
        assertEquals(KothModule.class, Lazarus.class.getDeclaredField("kothModule").getType());
        assertEquals(KothApi.class, Lazarus.class.getMethod("getKothManager").getReturnType());
        assertEquals(KothModule.class, Lazarus.class.getMethod("getKothModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.koth.KothManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.koth.commands.KothCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.koth.commands.KothAreaCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.koth.listener.KothEventListeners"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.KothData"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.RunningKoth"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.Capzone"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.event.KothStartEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.event.KothStopEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.event.KothCappedEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.event.KothKnockedEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.koth.event.KothStartedCappingEvent"));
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
