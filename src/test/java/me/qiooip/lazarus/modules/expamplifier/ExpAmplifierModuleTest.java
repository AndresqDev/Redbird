package me.qiooip.lazarus.modules.expamplifier;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.expamplifier.bukkit.ExpAmplifierService;
import me.qiooip.lazarus.modules.expamplifier.support.FakeExpAmplifierSettings;
import me.qiooip.lazarus.modules.expamplifier.support.FakeListenerRegistrar;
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

class ExpAmplifierModuleTest {

    private FakeExpAmplifierSettings settings;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeExpAmplifierSettings();
        this.listeners = new FakeListenerRegistrar();
    }

    private ExpAmplifierModule newModule() {
        return new ExpAmplifierModule(this.settings, this.listeners);
    }

    @Test
    void nameIsExpAmplifier() {
        assertEquals("expamplifier", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        ExpAmplifierModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof ExpAmplifierService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        ExpAmplifierModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        ExpAmplifierModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyExpAmplifierModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        ExpAmplifierModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("expamplifier");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresExpAmplifierBetweenDisenchantAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int disenchant = fieldNames.indexOf("disenchantModule");
        int expAmplifier = fieldNames.indexOf("expAmplifierModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(disenchant >= 0);
        assertTrue(expAmplifier > disenchant);
        assertTrue(handlerManager > expAmplifier);
        assertEquals(ExpAmplifierModule.class, Lazarus.class.getDeclaredField("expAmplifierModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.ExpAmplifierHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.expamplifier.ExpAmplifierModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.expamplifier.api.ExpAmplifierSettings", false, loader));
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
