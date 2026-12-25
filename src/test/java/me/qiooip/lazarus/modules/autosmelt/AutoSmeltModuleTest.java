package me.qiooip.lazarus.modules.autosmelt;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltApi;
import me.qiooip.lazarus.modules.autosmelt.bukkit.AutoSmeltService;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltDrops;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltExperience;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltItems;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltRandom;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltSotw;
import me.qiooip.lazarus.modules.autosmelt.support.FakeAutoSmeltStatistics;
import me.qiooip.lazarus.modules.autosmelt.support.FakeListenerRegistrar;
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

class AutoSmeltModuleTest {

    private FakeAutoSmeltRandom random;
    private FakeAutoSmeltItems items;
    private FakeAutoSmeltDrops drops;
    private FakeAutoSmeltStatistics statistics;
    private FakeAutoSmeltExperience experience;
    private FakeAutoSmeltSotw sotw;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.random = new FakeAutoSmeltRandom();
        this.items = new FakeAutoSmeltItems();
        this.drops = new FakeAutoSmeltDrops();
        this.statistics = new FakeAutoSmeltStatistics();
        this.experience = new FakeAutoSmeltExperience();
        this.sotw = new FakeAutoSmeltSotw();
        this.listeners = new FakeListenerRegistrar();
    }

    private AutoSmeltModule newModule() {
        return new AutoSmeltModule(this.random, this.items, this.drops, this.statistics,
            this.experience, this.sotw, this.listeners);
    }

    @Test
    void nameIsAutoSmelt() {
        assertEquals("autosmelt", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        AutoSmeltModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof AutoSmeltService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        AutoSmeltModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        AutoSmeltModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyAutoSmeltModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        AutoSmeltModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("autosmelt");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresAutoSmeltBetweenReclaimAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int reclaim = fieldNames.indexOf("reclaimModule");
        int autoSmelt = fieldNames.indexOf("autoSmeltModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(reclaim >= 0);
        assertTrue(autoSmelt > reclaim);
        assertTrue(handlerManager > autoSmelt);
        assertEquals(AutoSmeltModule.class, Lazarus.class.getDeclaredField("autoSmeltModule").getType());
        assertEquals(AutoSmeltApi.class, Lazarus.class.getDeclaredField("autoSmeltHandler").getType());
        assertEquals(AutoSmeltApi.class, Lazarus.class.getMethod("getAutoSmeltHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.block.AutoSmeltHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.autosmelt.AutoSmeltModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltApi", false, loader));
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
