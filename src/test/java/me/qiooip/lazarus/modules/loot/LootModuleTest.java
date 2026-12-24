package me.qiooip.lazarus.modules.loot;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import me.qiooip.lazarus.modules.loot.bukkit.command.LootCommandExecutor;
import me.qiooip.lazarus.modules.loot.support.FakeLootMessages;
import me.qiooip.lazarus.modules.loot.support.FakeLootRepository;
import me.qiooip.lazarus.modules.loot.support.FakeLootSettings;
import me.qiooip.lazarus.modules.loot.support.LootTestSupport;
import me.qiooip.lazarus.modules.loot.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.loot.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.loot.support.TestBukkitServer;
import me.qiooip.lazarus.modules.loot.support.TestConsoleSender;
import me.qiooip.lazarus.platform.bukkit.commands.CommandHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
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

class LootModuleTest {

    private TestBukkitServer server;
    private FakeLootRepository repository;
    private FakeLootSettings settings;
    private FakeLootMessages messages;
    private RecordingListenerRegistrar listeners;
    private RecordingCommandRegistrar commands;
    private List<Runnable> asyncTasks;

    @BeforeEach
    void setUp() {
        this.server = TestBukkitServer.install();
        this.repository = new FakeLootRepository();
        this.settings = new FakeLootSettings();
        this.messages = LootTestSupport.messages();
        this.listeners = new RecordingListenerRegistrar();
        this.commands = new RecordingCommandRegistrar();
        this.asyncTasks = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        this.server.close();
    }

    private LootModule newModule() {
        return new LootModule(this.repository, this.settings, this.messages, this.listeners,
            this.commands, task -> this.asyncTasks.add(task));
    }

    @Test
    void nameIsLoot() {
        assertEquals("loot", this.newModule().name());
    }

    @Test
    void startLoadsDefaultsRegistersListenerAndCommandDelegatesApiAndStopSaves() {
        LootModule module = this.newModule();
        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertTrue(this.repository.saved.isEmpty());
        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.commands.registrations.size());

        RecordingCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("loot", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof LootCommandExecutor);

        TestConsoleSender admin = new TestConsoleSender("lazarus.loot.admin");
        assertTrue(registration.handler.execute(admin, "loot", new String[0]));
        assertEquals(java.util.Arrays.asList("a1", "a2", "a3"), admin.getMessages());

        LootData conquest = module.getLootByName("conquest");
        assertNotNull(conquest);
        assertSame(conquest, module.getLootByName("Conquest"));

        LootData custom = module.createLoot("Custom");
        assertNotNull(custom);
        assertSame(custom, module.getLootByName("custom"));
        assertTrue(this.repository.saved.isEmpty());

        module.removeLoot("custom");
        assertEquals(1, this.repository.saved.size());
        assertEquals(3, this.repository.saved.get(0).size());
        assertNull(module.getLootByName("Custom"));

        module.stop();

        assertEquals(2, this.repository.saved.size());
        List<LootData> saved = this.repository.saved.get(1);
        assertEquals(3, saved.size());
        assertEquals("Conquest", saved.get(0).getName());
        assertEquals("EnderDragon", saved.get(1).getName());
        assertEquals("DTC", saved.get(2).getName());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertNull(module.getLootByName("Conquest"));
        assertTrue(registration.handler.tabComplete(admin, "loot", new String[] {""}).isEmpty());

        TestConsoleSender sender = new TestConsoleSender("lazarus.loot.clear");
        assertTrue(registration.handler.execute(sender, "loot", new String[] {"clear", "Conquest"}));
        assertEquals(Collections.singletonList("PNOTFOUND clear"), sender.getMessages());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregisterTwice() {
        LootModule module = this.newModule();

        module.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void commandRegistrationFailureRollsBackThroughCoreWithoutSaving() {
        this.commands.failOnName = "loot";
        LootModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.loadCalls);
        assertTrue(this.repository.saved.isEmpty());
        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertEquals(1, this.commands.registrations.size());

        CommandHandler handler = this.commands.registrations.get(0).handler;
        assertTrue(handler instanceof LootCommandExecutor);
        assertTrue(handler.tabComplete(new TestConsoleSender(), "loot", new String[] {""}).isEmpty());
        assertNull(module.getLootByName("Conquest"));
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void loadFailureRollsBackWithoutListenerCommandOrSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        LootModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.loadCalls);
        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void defaultCreationFailureRollsBackAndClearsLoadedStateWithoutSaving() {
        this.server.failCreateInventory(new IllegalStateException("inventory failed"));
        LootModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertNull(module.getLootByName("Conquest"));
    }

    @Test
    void listenerRegistrationFailureRollsBackAndClearsStateWithoutSaving() {
        this.listeners.failOnRegister = true;
        LootModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertNull(module.getLootByName("Conquest"));
    }

    @Test
    void namedCoreStopStopsLootWithoutStoppingScheduleModuleUntilItsStop() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        LootModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertNotNull(module.getLootByName("Conquest"));
        assertEquals(java.util.Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("loot");

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(java.util.Arrays.asList("start:profiles", "start:schedule"), stops);
        assertNull(module.getLootByName("Conquest"));
        CommandHandler handler = this.commands.registrations.get(0).handler;
        assertTrue(handler.tabComplete(new TestConsoleSender(), "loot", new String[] {""}).isEmpty());

        core.stop("schedule");
        assertEquals(java.util.Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(java.util.Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresLootApiAndModuleBetweenMountainAndSchedule() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int mountain = fieldNames.indexOf("mountainManager");
        int lootApi = fieldNames.indexOf("lootManager");
        int lootModule = fieldNames.indexOf("lootModule");
        int schedule = fieldNames.indexOf("scheduleModule");

        assertTrue(mountain >= 0);
        assertTrue(lootApi > mountain);
        assertTrue(lootModule > lootApi);
        assertTrue(schedule > lootModule);
        assertEquals(LootApi.class, Lazarus.class.getDeclaredField("lootManager").getType());
        assertEquals(LootModule.class, Lazarus.class.getDeclaredField("lootModule").getType());
        assertEquals(LootApi.class, Lazarus.class.getMethod("getLootManager").getReturnType());
        assertFalse(fieldNames.contains("lootCommandExecutor"));
        assertThrows(NoSuchFieldException.class, () -> Lazarus.class.getDeclaredField("lootCommandExecutor"));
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
