package me.qiooip.lazarus.modules.goldenapple;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.goldenapple.bukkit.GoldenAppleService;
import me.qiooip.lazarus.modules.goldenapple.bukkit.command.GoldenAppleCommandHandler;
import me.qiooip.lazarus.modules.goldenapple.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleFormatter;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleMessages;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleServer;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleSettings;
import me.qiooip.lazarus.modules.goldenapple.support.FakeGoldenAppleTimers;
import me.qiooip.lazarus.modules.goldenapple.support.FakeListenerRegistrar;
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

class GoldenAppleModuleTest {

    private FakeGoldenAppleSettings settings;
    private FakeGoldenAppleMessages messages;
    private FakeGoldenAppleFormatter formatter;
    private FakeGoldenAppleTimers timers;
    private FakeGoldenAppleServer server;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeGoldenAppleSettings();
        this.messages = new FakeGoldenAppleMessages();
        this.formatter = new FakeGoldenAppleFormatter();
        this.timers = new FakeGoldenAppleTimers();
        this.server = new FakeGoldenAppleServer();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private GoldenAppleModule newModule() {
        return new GoldenAppleModule(this.settings, this.messages, this.formatter, this.timers,
            this.server, this.listeners, this.commands);
    }

    @Test
    void nameIsGoldenApple() {
        assertEquals("goldenapple", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndStopUnregistersOnce() {
        GoldenAppleModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof GoldenAppleService);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("goldenapple", this.commands.registrations.get(0).name);
        assertEquals(Collections.singletonList("gapple"), this.commands.registrations.get(0).aliases);
        assertEquals(GoldenAppleCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        GoldenAppleModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        GoldenAppleModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "goldenapple";
        GoldenAppleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);
        assertThrows(IllegalStateException.class, core::start);
        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
    }

    @Test
    void namedCoreStopStopsOnlyGoldenAppleModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        GoldenAppleModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("goldenapple");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresGoldenAppleBetweenExpAmplifierAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int expAmplifier = fieldNames.indexOf("expAmplifierModule");
        int goldenApple = fieldNames.indexOf("goldenAppleModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(expAmplifier >= 0);
        assertTrue(goldenApple > expAmplifier);
        assertTrue(handlerManager > goldenApple);
        assertEquals(GoldenAppleModule.class, Lazarus.class.getDeclaredField("goldenAppleModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.timer.GoldenAppleHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.GoldenAppleCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.goldenapple.GoldenAppleModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleTimers", false, loader));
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
