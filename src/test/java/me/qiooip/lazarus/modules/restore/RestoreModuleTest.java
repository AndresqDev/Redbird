package me.qiooip.lazarus.modules.restore;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.api.RestoreApi;
import me.qiooip.lazarus.modules.restore.bukkit.command.InventoryRestoreCommand;
import me.qiooip.lazarus.modules.restore.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.restore.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreBroadcasts;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreMessages;
import me.qiooip.lazarus.modules.restore.support.FakeRestorePlayers;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreRepository;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreScheduler;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreSettings;
import me.qiooip.lazarus.modules.restore.support.TestBukkitServer;
import me.qiooip.lazarus.modules.restore.support.TestRestorePlayer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RestoreModuleTest {

    private FakeRestoreRepository repository;
    private FakeRestoreSettings settings;
    private FakeRestoreMessages messages;
    private FakeRestoreBroadcasts broadcasts;
    private FakeRestorePlayers players;
    private FakeRestoreScheduler scheduler;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.repository = new FakeRestoreRepository();
        this.settings = new FakeRestoreSettings();
        this.messages = new FakeRestoreMessages();
        this.broadcasts = new FakeRestoreBroadcasts();
        this.players = new FakeRestorePlayers();
        this.scheduler = new FakeRestoreScheduler();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private RestoreModule newModule() {
        return new RestoreModule(this.repository, this.settings, this.messages, this.broadcasts,
            this.players, this.scheduler, this.listeners, this.commands);
    }

    @Test
    void nameIsRestore() {
        assertEquals("restore", this.newModule().name());
    }

    @Test
    void startLoadsRegistersListenerAndCommandAndDelegatesApi() {
        TestRestorePlayer player = new TestRestorePlayer("Player");
        player.contents(new ItemStack(Material.DIAMOND));
        RestoreModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(Collections.singletonList(module), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("inventoryrestore", this.commands.registrations.get(0).name);
        assertEquals(Arrays.asList("invrestore", "lastinv", "invrollback"),
            this.commands.registrations.get(0).aliases);
        assertEquals(InventoryRestoreCommand.class, this.commands.registrations.get(0).handler.getClass());

        module.saveInventoryUponDeath(player.asPlayer());
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestRestorePlayer admin = new TestRestorePlayer("Admin");
            module.openRestoreInventory(admin.asPlayer(), player.asPlayer());
            assertEquals(1, admin.openedInventories().size());
            assertEquals("Player's Inventory", admin.openedInventories().get(0).getName());
        }

        module.stop();

        assertEquals(1, this.repository.saved.size());
        InventoryData saved = this.repository.saved.get(0).get(player.getUniqueId());
        assertNotNull(saved);
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Collections.singletonList(module), this.listeners.unregistered);
        assertTrue(this.repository.deleted.isEmpty());

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregister() {
        RestoreModule module = this.newModule();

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
        RestoreModule module = this.newModule();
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
        this.listeners.failOnRegister = true;
        RestoreModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "inventoryrestore";
        RestoreModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("inventoryrestore", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyRestoreModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        RestoreModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("restore");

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
    void bootstrapDeclaresRestoreApiAndModuleAfterGlassBeforeKitsAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int glass = fieldNames.indexOf("glassManager");
        int restoreApi = fieldNames.indexOf("inventoryRestoreManager");
        int restoreModule = fieldNames.indexOf("restoreModule");
        int kits = fieldNames.indexOf("kitsModule");

        assertTrue(glass >= 0);
        assertTrue(restoreApi > glass);
        assertTrue(restoreModule > restoreApi);
        assertTrue(kits > restoreModule);
        assertEquals(RestoreApi.class, Lazarus.class.getDeclaredField("inventoryRestoreManager").getType());
        assertEquals(RestoreModule.class, Lazarus.class.getDeclaredField("restoreModule").getType());
        assertEquals(RestoreApi.class, Lazarus.class.getMethod("getInventoryRestoreManager").getReturnType());
        assertEquals(RestoreModule.class, Lazarus.class.getMethod("getRestoreModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.restore.InventoryRestoreManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.restore.InventoryData"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.InventoryRestoreCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.utils.gson.RestoreTypeAdapter"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.restore.api.InventoryData"));
        assertNotNull(Class.forName("me.qiooip.lazarus.compat.lazarus.LegacyRestoreTypeAdapter"));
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
