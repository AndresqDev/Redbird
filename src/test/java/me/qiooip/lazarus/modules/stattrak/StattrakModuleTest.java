package me.qiooip.lazarus.modules.stattrak;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.stattrak.bukkit.StattrakService;
import me.qiooip.lazarus.modules.stattrak.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.stattrak.support.FakeStattrakClock;
import me.qiooip.lazarus.modules.stattrak.support.FakeStattrakDateFormatter;
import me.qiooip.lazarus.modules.stattrak.support.FakeStattrakSettings;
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

class StattrakModuleTest {

    private FakeStattrakSettings settings;
    private FakeStattrakClock clock;
    private FakeStattrakDateFormatter dateFormatter;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeStattrakSettings();
        this.clock = new FakeStattrakClock();
        this.dateFormatter = new FakeStattrakDateFormatter();
        this.listeners = new FakeListenerRegistrar();
    }

    private StattrakModule newModule() {
        return new StattrakModule(this.settings, this.clock, this.dateFormatter, this.listeners);
    }

    @Test
    void nameStartRegistersListenerAndStopUnregistersOnce() {
        StattrakModule module = this.newModule();
        assertEquals("stattrak", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof StattrakService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlyStattrakModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        StattrakModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);
        core.stop("stattrak");
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresStattrakBetweenHeadDropAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int headDrop = fieldNames.indexOf("headDropModule");
        int stattrak = fieldNames.indexOf("stattrakModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(headDrop >= 0);
        assertTrue(stattrak > headDrop);
        assertTrue(handlerManager > stattrak);
        assertEquals(StattrakModule.class, Lazarus.class.getDeclaredField("stattrakModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.death.StattrakHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.stattrak.StattrakModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.stattrak.api.StattrakSettings", false, loader));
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
