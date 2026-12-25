package me.qiooip.lazarus.modules.conquest;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.bukkit.ConquestEventListener;
import me.qiooip.lazarus.modules.conquest.bukkit.command.ConquestCommandExecutor;
import me.qiooip.lazarus.modules.conquest.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestEvents;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFactions;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFormatter;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestMessages;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestRepository;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSelection;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSettings;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSigns;
import me.qiooip.lazarus.modules.conquest.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.loot.api.LootApi;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class ConquestModuleTest {

    private FakeConquestRepository repository;
    private FakeConquestSettings settings;
    private FakeConquestMessages messages;
    private FakeConquestBroadcasts broadcasts;
    private FakeConquestFormatter formatter;
    private FakeConquestFactions factions;
    private FakeConquestEvents events;
    private FakeConquestSelection selection;
    private FakeConquestSigns signs;
    private LootApi lootApi;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.repository = new FakeConquestRepository();
        this.settings = new FakeConquestSettings();
        this.messages = new FakeConquestMessages();
        this.broadcasts = new FakeConquestBroadcasts();
        this.formatter = new FakeConquestFormatter();
        this.factions = new FakeConquestFactions();
        this.events = new FakeConquestEvents();
        this.selection = new FakeConquestSelection();
        this.signs = new FakeConquestSigns();
        this.lootApi = mock(LootApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private ConquestModule newModule() {
        return new ConquestModule(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.factions, this.events, this.selection, this.signs,
            () -> this.lootApi, this.listeners, this.commands);
    }

    @Test
    void nameIsConquest() {
        assertEquals("conquest", this.newModule().name());
    }

    @Test
    void startLoadsRegistersListenerAndCommandAndDelegatesApiThenStopSavesAndUnregisters() {
        ConquestData data = mock(ConquestData.class);
        this.repository.conquest = data;
        ConquestModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertSame(data, module.getConquest());
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof ConquestEventListener);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("conquest", this.commands.registrations.get(0).name);
        assertTrue(this.commands.registrations.get(0).aliases.isEmpty());
        assertEquals(ConquestCommandExecutor.class, this.commands.registrations.get(0).handler.getClass());
        assertNull(module.getRunningConquest());
        assertFalse(module.isActive());
        Player player = mock(Player.class);
        module.togglePlayerCapzone(player, true);
        module.onDeath(player);
        assertEquals(Arrays.asList(player), this.factions.penaltyPlayers);

        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(data, this.repository.lastSaved);
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregister() {
        ConquestModule module = this.newModule();

        module.stop();

        assertEquals(0, this.repository.saveCalls);
        assertTrue(this.listeners.registered.isEmpty());

        this.repository.conquest = mock(ConquestData.class);
        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutCommandOrListener() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        ConquestModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.repository.saveCalls);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void listenerFailureRollsBackWithoutCommandsOrSave() {
        this.repository.conquest = mock(ConquestData.class);
        this.listeners.failOnRegisterCall = 0;
        ConquestModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.repository.saveCalls);
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.repository.conquest = mock(ConquestData.class);
        this.commands.failOnName = "conquest";
        ConquestModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("conquest", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyConquestModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        this.repository.conquest = mock(ConquestData.class);
        ConquestModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("conquest");

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresConquestApiAndModuleBeforeEnderDragonAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int conquestApi = fieldNames.indexOf("conquestManager");
        int conquestModule = fieldNames.indexOf("conquestModule");
        int enderDragon = fieldNames.indexOf("enderDragonManager");

        assertTrue(conquestApi >= 0);
        assertTrue(conquestModule > conquestApi);
        assertTrue(enderDragon > conquestModule);
        assertFalse(fieldNames.contains("conquestCommandExecutor"));
        assertEquals(ConquestApi.class, Lazarus.class.getDeclaredField("conquestManager").getType());
        assertEquals(ConquestModule.class, Lazarus.class.getDeclaredField("conquestModule").getType());
        assertEquals(ConquestApi.class, Lazarus.class.getMethod("getConquestManager").getReturnType());
        assertEquals(ConquestModule.class, Lazarus.class.getMethod("getConquestModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.conquest.ConquestManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.conquest.commands.ConquestCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.conquest.commands.ConquestAreaCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.conquest.listener.ConquestEventListener"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.conquest.ConquestData"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.conquest.RunningConquest"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.conquest.ZoneType"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.Capzone"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.conquest.event.ConquestStartEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.conquest.event.ConquestStopEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.conquest.event.ConquestCappedEvent"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.conquest.api.ConquestApi"));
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
