package me.qiooip.lazarus.modules.filter;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.filter.api.FilterApi;
import me.qiooip.lazarus.modules.filter.bukkit.FilterService;
import me.qiooip.lazarus.modules.filter.bukkit.command.FilterCommandHandler;
import me.qiooip.lazarus.modules.filter.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.filter.support.FakeFilterFormatter;
import me.qiooip.lazarus.modules.filter.support.FakeFilterMessages;
import me.qiooip.lazarus.modules.filter.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.filter.support.TestFilterPlayer;
import org.bukkit.Material;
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

class FilterModuleTest {

    private FakeFilterMessages messages;
    private FakeFilterFormatter formatter;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakeFilterMessages();
        this.formatter = new FakeFilterFormatter();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private FilterModule newModule() {
        return new FilterModule(this.messages, this.formatter, this.listeners, this.commands);
    }

    @Test
    void nameIsFilter() {
        assertEquals("filter", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndDelegatesApi() {
        FilterModule module = this.newModule();
        TestFilterPlayer player = new TestFilterPlayer("Player");
        this.formatter.parseResult = Material.IRON_ORE;

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("filter", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(FilterCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        module.addItem(player.asPlayer(), "IRON_ORE");
        module.listFilter(player.asPlayer());
        module.removeItem(player.asPlayer(), "IRON_ORE");
        module.toggleFilter(player.asPlayer());
        module.clearFilter(player.asPlayer());
        assertEquals(5, player.messages().size());
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(FilterModule module) {
        try {
            Field field = FilterModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        FilterModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        module.start();
        module.stop();
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void listenerFailureRollsBackWithoutCommand() {
        this.listeners.failOnRegisterCall = 0;
        FilterModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "filter";
        FilterModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("filter", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyFilterModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        FilterModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("filter");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresFilterApiAndModuleAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int filterApi = fieldNames.indexOf("filterHandler");
        int filterModule = fieldNames.indexOf("filterModule");

        assertTrue(handlerManager >= 0);
        assertTrue(filterApi > handlerManager);
        assertTrue(filterModule > filterApi);
        assertEquals(FilterApi.class, Lazarus.class.getDeclaredField("filterHandler").getType());
        assertEquals(FilterModule.class, Lazarus.class.getDeclaredField("filterModule").getType());
        assertEquals(FilterApi.class, Lazarus.class.getMethod("getFilterHandler").getReturnType());
        assertEquals(FilterModule.class, Lazarus.class.getMethod("getFilterModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.block.FilterHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.FilterCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.filter.api.FilterApi", false, loader));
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
