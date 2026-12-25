package me.qiooip.lazarus.modules.deathsign;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.deathsign.bukkit.DeathSignService;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignClock;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignDateFormatter;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignItems;
import me.qiooip.lazarus.modules.deathsign.support.FakeDeathSignSettings;
import me.qiooip.lazarus.modules.deathsign.support.FakeListenerRegistrar;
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

class DeathSignModuleTest {

    private FakeDeathSignSettings settings;
    private FakeDeathSignItems items;
    private FakeDeathSignClock clock;
    private FakeDeathSignDateFormatter formatter;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDeathSignSettings();
        this.items = new FakeDeathSignItems();
        this.clock = new FakeDeathSignClock();
        this.formatter = new FakeDeathSignDateFormatter();
        this.listeners = new FakeListenerRegistrar();
    }

    private DeathSignModule newModule() {
        return new DeathSignModule(this.settings, this.items, this.clock, this.formatter,
            this.listeners);
    }

    @Test
    void nameStartRegistersListenerAndStopUnregistersOnce() {
        DeathSignModule module = this.newModule();
        assertEquals("deathsign", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof DeathSignService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlyDeathSignModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        DeathSignModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("deathsign");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDeathSignBetweenMapkitAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int mapkit = fieldNames.indexOf("mapkitModule");
        int deathSign = fieldNames.indexOf("deathSignModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(mapkit >= 0);
        assertTrue(deathSign > mapkit);
        assertTrue(handlerManager > deathSign);
        assertEquals(DeathSignModule.class, Lazarus.class.getDeclaredField("deathSignModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.death.DeathSignHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.deathsign.DeathSignModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.deathsign.api.DeathSignSettings", false, loader));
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
