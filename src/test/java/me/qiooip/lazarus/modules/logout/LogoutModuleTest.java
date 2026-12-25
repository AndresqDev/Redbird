package me.qiooip.lazarus.modules.logout;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.logout.bukkit.LogoutService;
import me.qiooip.lazarus.modules.logout.bukkit.command.LogoutCommandHandler;
import me.qiooip.lazarus.modules.logout.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.logout.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutMessages;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutServer;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutSettings;
import me.qiooip.lazarus.modules.logout.support.FakeLogoutTimers;
import me.qiooip.lazarus.modules.logout.support.TestLogoutPlayer;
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

class LogoutModuleTest {

    private FakeLogoutMessages messages;
    private FakeLogoutSettings settings;
    private FakeLogoutTimers timers;
    private FakeLogoutServer server;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakeLogoutMessages();
        this.settings = new FakeLogoutSettings();
        this.timers = new FakeLogoutTimers();
        this.server = new FakeLogoutServer();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private LogoutModule newModule() {
        return new LogoutModule(this.messages, this.settings, this.timers, this.server, this.listeners,
            this.commands);
    }

    private static Object moduleService(LogoutModule module) {
        try {
            Field field = LogoutModule.class.getDeclaredField("service");
            field.setAccessible(true);
            return field.get(module);
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    @Test
    void nameIsLogout() {
        assertEquals("logout", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndCommandAndDelegatesApi() {
        LogoutModule module = this.newModule();
        TestLogoutPlayer player = new TestLogoutPlayer("Player");

        module.start();

        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.registered);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("logout", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(LogoutCommandHandler.class, this.commands.registrations.get(0).handler.getClass());

        assertFalse(module.isActive(player.asPlayer()));
        module.activate(player.asPlayer());
        assertTrue(module.isActive(player.asPlayer()));
        module.cancel(player.asPlayer());
        assertFalse(module.isActive(player.asPlayer()));

        module.stop();
        assertEquals(Collections.singletonList(moduleService(module)), this.listeners.unregistered);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotUnregister() {
        LogoutModule module = this.newModule();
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
        LogoutModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "logout";
        LogoutModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("logout", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyLogoutModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        LogoutModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("logout");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresLogoutBetweenBorderAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int border = fieldNames.indexOf("borderModule");
        int logout = fieldNames.indexOf("logoutModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(border >= 0);
        assertTrue(logout > border);
        assertTrue(handlerManager > logout);
        assertEquals(LogoutModule.class, Lazarus.class.getDeclaredField("logoutModule").getType());
        assertEquals(LogoutModule.class, Lazarus.class.getMethod("getLogoutModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.timer.LogoutHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.LogoutCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.logout.LogoutModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.logout.api.LogoutApi", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.logout.api.LogoutServer", false, loader));
        assertNotNull(LogoutService.class);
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
