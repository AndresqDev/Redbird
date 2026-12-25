package me.qiooip.lazarus.modules.bottle;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.bottle.api.BottleApi;
import me.qiooip.lazarus.modules.bottle.bukkit.BottleService;
import me.qiooip.lazarus.modules.bottle.bukkit.command.BottleCommandHandler;
import me.qiooip.lazarus.modules.bottle.bukkit.command.FillBottleCommandHandler;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleFilling;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleFormatter;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleItems;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleMessages;
import me.qiooip.lazarus.modules.bottle.support.FakeBottleSettings;
import me.qiooip.lazarus.modules.bottle.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.bottle.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.bottle.support.TestBottlePlayer;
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

class BottleModuleTest {

    private FakeBottleSettings settings;
    private FakeBottleMessages messages;
    private FakeBottleItems items;
    private FakeBottleFormatter formatter;
    private FakeBottleFilling filling;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeBottleSettings();
        this.messages = new FakeBottleMessages();
        this.items = new FakeBottleItems();
        this.formatter = new FakeBottleFormatter();
        this.filling = new FakeBottleFilling();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private BottleModule newModule() {
        return new BottleModule(this.settings, this.messages, this.items, this.formatter, this.filling,
            this.listeners, this.commands);
    }

    @Test
    void nameIsBottle() {
        assertEquals("bottle", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandsAndDelegatesApi() {
        BottleModule module = this.newModule();
        TestBottlePlayer player = new TestBottlePlayer("Player").level(5);

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(2, this.commands.registrations.size());
        assertEquals("bottle", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(BottleCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        assertEquals("fillbottle", this.commands.registrations.get(1).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(1).aliases);
        assertEquals(FillBottleCommandHandler.class, this.commands.registrations.get(1).handler.getClass());

        assertNotNull(module.getBottle(player.asPlayer(), 3));
        module.fillWaterBottles(player.asPlayer());
        assertEquals(Collections.singletonList(player.asPlayer()), this.filling.filled);
        module.stop();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(BottleModule module) {
        try {
            Field field = BottleModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        BottleModule module = this.newModule();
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
        BottleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "fillbottle";
        BottleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(2, this.commands.registrations.size());
        assertEquals("fillbottle", this.commands.registrations.get(1).name);
    }

    @Test
    void namedCoreStopStopsOnlyBottleModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        BottleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("bottle");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresBottleApiAndModuleBeforeFilterAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int bottleApi = fieldNames.indexOf("bottleHandler");
        int bottleModule = fieldNames.indexOf("bottleModule");
        int filterModule = fieldNames.indexOf("filterModule");

        assertTrue(handlerManager >= 0);
        assertTrue(bottleApi > handlerManager);
        assertTrue(bottleModule > bottleApi);
        assertTrue(filterModule > bottleModule);
        assertEquals(BottleApi.class, Lazarus.class.getDeclaredField("bottleHandler").getType());
        assertEquals(BottleModule.class, Lazarus.class.getDeclaredField("bottleModule").getType());
        assertEquals(BottleApi.class, Lazarus.class.getMethod("getBottleHandler").getReturnType());
        assertEquals(BottleModule.class, Lazarus.class.getMethod("getBottleModule").getReturnType());
        String[] removed = {"me.qiooip.lazarus.handlers.BottleHandler",
            "me.qiooip.lazarus.commands.BottleCommand",
            "me.qiooip.lazarus.commands.FillBottleCommand"};
        for(String name : removed) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(name));
        }
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.bottle.api.BottleApi", false, loader));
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
