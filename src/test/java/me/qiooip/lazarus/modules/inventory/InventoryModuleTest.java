package me.qiooip.lazarus.modules.inventory;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import me.qiooip.lazarus.modules.inventory.bukkit.InventoryService;
import me.qiooip.lazarus.modules.inventory.bukkit.command.InvseeCommandHandler;
import me.qiooip.lazarus.modules.inventory.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryItems;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryMessages;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryServer;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryStatistics;
import me.qiooip.lazarus.modules.inventory.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.inventory.support.TestInventoryPlayer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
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
import static org.mockito.Mockito.mock;

class InventoryModuleTest {

    private ProfilesApi profiles;
    private FakeInventoryMessages messages;
    private FakeInventoryItems items;
    private FakeInventoryStatistics statistics;
    private FakeInventoryServer server;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.messages = new FakeInventoryMessages();
        this.items = new FakeInventoryItems();
        this.statistics = new FakeInventoryStatistics();
        this.server = new FakeInventoryServer();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private InventoryModule newModule() {
        return new InventoryModule(this.profiles, this.messages, this.items, this.statistics,
            this.server, this.listeners, this.commands);
    }

    @Test
    void nameIsInventory() {
        assertEquals("inventory", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndDelegatesApi() {
        InventoryModule module = this.newModule();
        TestInventoryPlayer viewer = new TestInventoryPlayer("Viewer");
        TestInventoryPlayer target = new TestInventoryPlayer("Target");
        TestInventoryPlayer filler = new TestInventoryPlayer("Filler");

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("invsee", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(InvseeCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        module.openInvseeInventory(viewer.asPlayer(), target.asPlayer());
        assertEquals(Collections.singletonList(target.getPlayerInventory()), viewer.opened());
        module.fillWaterBottles(filler.asPlayer());
        assertEquals(Collections.singletonList("PFILL_BOTTLE_NO_GLASS_BOTTLE"), filler.messages());
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(InventoryModule module) {
        try {
            Field field = InventoryModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        InventoryModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        module.start();
        module.stop();
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void listenerFailureRollsBackWithoutCommands() {
        this.listeners.failOnRegisterCall = 0;
        InventoryModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "invsee";
        InventoryModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("invsee", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyInventoryModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        InventoryModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("inventory");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresInventoryApiAndModuleAfterFreezeAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int freezeModule = fieldNames.indexOf("freezeModule");
        int inventoryApi = fieldNames.indexOf("inventoryHandler");
        int inventoryModule = fieldNames.indexOf("inventoryModule");

        assertTrue(freezeModule >= 0);
        assertTrue(inventoryApi > freezeModule);
        assertTrue(inventoryModule > inventoryApi);
        assertEquals(InventoryApi.class, Lazarus.class.getDeclaredField("inventoryHandler").getType());
        assertEquals(InventoryModule.class, Lazarus.class.getDeclaredField("inventoryModule").getType());
        assertEquals(InventoryApi.class, Lazarus.class.getMethod("getInventoryHandler").getReturnType());
        assertEquals(InventoryModule.class, Lazarus.class.getMethod("getInventoryModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.InventoryHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.base.InvseeCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.inventory.api.InventoryApi", false, loader));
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
