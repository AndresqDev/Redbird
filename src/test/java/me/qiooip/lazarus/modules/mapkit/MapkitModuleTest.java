package me.qiooip.lazarus.modules.mapkit;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.mapkit.api.MapkitApi;
import me.qiooip.lazarus.modules.mapkit.bukkit.MapkitService;
import me.qiooip.lazarus.modules.mapkit.bukkit.command.MapkitCommandHandler;
import me.qiooip.lazarus.modules.mapkit.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.mapkit.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitCodec;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitInventoryFactory;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitMessages;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitServer;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitSettings;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitStorage;
import me.qiooip.lazarus.modules.mapkit.support.TestMapkitPlayer;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MapkitModuleTest {

    private FakeMapkitSettings settings;
    private FakeMapkitStorage storage;
    private FakeMapkitCodec codec;
    private FakeMapkitInventoryFactory factory;
    private FakeMapkitMessages messages;
    private FakeMapkitServer server;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;
    private Inventory inventory;

    @BeforeEach
    void setUp() {
        this.settings = new FakeMapkitSettings();
        this.storage = new FakeMapkitStorage();
        this.codec = new FakeMapkitCodec();
        this.factory = new FakeMapkitInventoryFactory();
        this.messages = new FakeMapkitMessages();
        this.server = new FakeMapkitServer();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
        this.inventory = mock(Inventory.class);
        when(this.inventory.getName()).thenReturn("§4§lMapKit");
        when(this.inventory.getContents()).thenReturn(new org.bukkit.inventory.ItemStack[0]);
        this.factory.inventory = this.inventory;
    }

    private MapkitModule newModule() {
        return new MapkitModule(this.settings, this.storage, this.codec, this.factory,
            this.messages, this.server, this.listeners, this.commands);
    }

    @Test
    void nameStartRegistersInventoryListenerAndCommand() {
        MapkitModule module = this.newModule();
        assertEquals("mapkit", module.name());
        module.start();

        assertEquals(1, this.factory.calls);
        assertSame(this.inventory, module.getMapkitInventory());
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof MapkitService);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("mapkit", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(MapkitCommandHandler.class,
            this.commands.registrations.get(0).handler.getClass());

        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.storage.saveCalls);
    }

    @Test
    void apiEditingDelegatesToService() {
        MapkitModule module = this.newModule();
        module.start();
        TestMapkitPlayer admin = new TestMapkitPlayer("Admin").permission("lazarus.mapkit.edit");
        module.setEditingMapkit(admin.asPlayer());

        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(this.inventory);
        when(view.getPlayer()).thenReturn(admin.asPlayer());
        MapkitService service = (MapkitService) this.listeners.registered.get(0);
        service.onInventoryClose(new InventoryCloseEvent(view));

        assertEquals(1, this.storage.saveCalls);
        assertEquals(Collections.singletonList("PMAPKIT_EDIT_MESSAGE"), admin.messages());
        module.stop();
    }

    @Test
    void namedCoreStopStopsOnlyMapkitModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        MapkitModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("mapkit");

        assertEquals(1, this.storage.saveCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresMapkitBetweenSalvageAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int salvage = fieldNames.indexOf("salvageModule");
        int mapkit = fieldNames.indexOf("mapkitModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(salvage >= 0);
        assertTrue(mapkit > salvage);
        assertTrue(handlerManager > mapkit);
        assertEquals(MapkitModule.class, Lazarus.class.getDeclaredField("mapkitModule").getType());
        assertEquals(MapkitApi.class, Lazarus.class.getDeclaredField("mapkitHandler").getType());
        assertEquals(MapkitApi.class, Lazarus.class.getMethod("getMapkitHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.MapkitHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.MapkitCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.mapkit.MapkitModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.mapkit.api.MapkitStorage", false, loader));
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
