package me.qiooip.lazarus.modules.freeze;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.freeze.bukkit.FreezeService;
import me.qiooip.lazarus.modules.freeze.bukkit.command.FreezeAllCommandHandler;
import me.qiooip.lazarus.modules.freeze.bukkit.command.FreezeCommandHandler;
import me.qiooip.lazarus.modules.freeze.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeAttackers;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeBroadcasts;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeEffects;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeEvents;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeMessages;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeScheduler;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeServer;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeSettings;
import me.qiooip.lazarus.modules.freeze.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.freeze.support.TestConsoleSender;
import me.qiooip.lazarus.modules.freeze.support.TestFreezePlayer;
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

class FreezeModuleTest {

    private FakeFreezeSettings settings;
    private FakeFreezeMessages messages;
    private FakeFreezeEvents events;
    private FakeFreezeBroadcasts broadcasts;
    private FakeFreezeServer server;
    private FakeFreezeScheduler scheduler;
    private FakeFreezeEffects effects;
    private FakeFreezeAttackers attackers;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeFreezeSettings();
        this.messages = new FakeFreezeMessages();
        this.events = new FakeFreezeEvents();
        this.broadcasts = new FakeFreezeBroadcasts();
        this.server = new FakeFreezeServer();
        this.scheduler = new FakeFreezeScheduler();
        this.effects = new FakeFreezeEffects();
        this.attackers = new FakeFreezeAttackers();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private FreezeModule newModule() {
        return new FreezeModule(this.settings, this.messages, this.events, this.broadcasts, this.server,
            this.scheduler, this.effects, this.attackers, this.listeners, this.commands);
    }

    @Test
    void nameIsFreeze() {
        assertEquals("freeze", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndTwoCommandsAndDelegatesApi() {
        FreezeModule module = this.newModule();
        TestConsoleSender sender = new TestConsoleSender();
        TestFreezePlayer target = new TestFreezePlayer("Target");
        this.server.consoleSender = sender;
        this.server.playersByUuid.put(target.getUniqueId(), target.asPlayer());

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(2, this.commands.registrations.size());
        assertEquals("freeze", this.commands.registrations.get(0).name);
        assertEquals(Collections.singletonList("ss"), this.commands.registrations.get(0).aliases);
        assertEquals(FreezeCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        assertEquals("freezeall", this.commands.registrations.get(1).name);
        assertEquals(Collections.singletonList("ssall"), this.commands.registrations.get(1).aliases);
        assertEquals(FreezeAllCommandHandler.class, this.commands.registrations.get(1).handler.getClass());

        module.toggleFreeze(sender, target.asPlayer());
        assertTrue(module.isFrozen(target.asPlayer()));
        assertEquals(1, this.scheduler.tasks.size());
        module.toggleFreeze(sender, target.asPlayer());
        assertFalse(module.isFrozen(target.asPlayer()));
        assertEquals(1, this.scheduler.tasks.get(0).cancelCalls);

        module.toggleFreezeAll(sender);
        assertFalse(module.isFrozen(target.asPlayer()));
        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertFalse(module.isFrozen(target.asPlayer()));
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    private static Object moduleService(FreezeModule module) {
        try {
            Field field = FreezeModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        FreezeModule module = this.newModule();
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
        FreezeModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "freezeall";
        FreezeModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(2, this.commands.registrations.size());
        assertEquals("freezeall", this.commands.registrations.get(1).name);
    }

    @Test
    void namedCoreStopStopsOnlyFreezeModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        FreezeModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("freeze");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresFreezeApiAndModuleAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int freezeApi = fieldNames.indexOf("freezeHandler");
        int freezeModule = fieldNames.indexOf("freezeModule");

        assertTrue(handlerManager >= 0);
        assertTrue(freezeApi > handlerManager);
        assertTrue(freezeModule > freezeApi);
        assertEquals(FreezeApi.class, Lazarus.class.getDeclaredField("freezeHandler").getType());
        assertEquals(FreezeModule.class, Lazarus.class.getDeclaredField("freezeModule").getType());
        assertEquals(FreezeApi.class, Lazarus.class.getMethod("getFreezeHandler").getReturnType());
        assertEquals(FreezeModule.class, Lazarus.class.getMethod("getFreezeModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.staff.FreezeHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.FreezeCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.FreezeAllCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.event.freeze.FreezePlayerEvent", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.event.freeze.UnfreezePlayerEvent", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.freeze.api.FreezeApi", false, loader));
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
