package me.qiooip.lazarus.modules.border;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.border.bukkit.BorderService;
import me.qiooip.lazarus.modules.border.support.FakeBorderMessages;
import me.qiooip.lazarus.modules.border.support.FakeBorderSettings;
import me.qiooip.lazarus.modules.border.support.FakeListenerRegistrar;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BorderModuleTest {

    private FakeBorderSettings settings;
    private FakeBorderMessages messages;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeBorderSettings();
        this.messages = new FakeBorderMessages();
        this.listeners = new FakeListenerRegistrar();
    }

    private BorderModule newModule() {
        return new BorderModule(this.settings, this.messages, this.listeners);
    }

    @Test
    void nameIsBorder() {
        assertEquals("border", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        BorderModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof BorderService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        BorderModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        BorderModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyBorderModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        BorderModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("border");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresBorderBeforeHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int blocked = fieldNames.indexOf("blockedCommandsModule");
        int border = fieldNames.indexOf("borderModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(blocked >= 0);
        assertTrue(border > blocked);
        assertTrue(handlerManager > border);
        assertEquals(BorderModule.class, Lazarus.class.getDeclaredField("borderModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.BorderHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.border.BorderModule", false, loader));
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
