package me.qiooip.lazarus.modules.cobwebremover;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.cobwebremover.bukkit.CobwebRemoverService;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeCobwebRemoverClock;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeCobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeCobwebRemoverSettings;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeListenerRegistrar;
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

class CobwebRemoverModuleTest {

    private FakeCobwebRemoverSettings settings;
    private FakeCobwebRemoverClock clock;
    private FakeCobwebRemoverScheduler scheduler;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeCobwebRemoverSettings();
        this.clock = new FakeCobwebRemoverClock();
        this.scheduler = new FakeCobwebRemoverScheduler();
        this.listeners = new FakeListenerRegistrar();
    }

    private CobwebRemoverModule newModule() {
        return new CobwebRemoverModule(this.settings, this.clock, this.scheduler, this.listeners);
    }

    @Test
    void nameIsCobwebRemover() {
        assertEquals("cobwebremover", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndSchedulesTaskAndStopStopsOnce() {
        CobwebRemoverModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof CobwebRemoverService);
        assertEquals(1, this.scheduler.asyncCalls);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.scheduler.task.cancelCalls);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.scheduler.task.cancelCalls);
    }

    @Test
    void disabledAtStartupDoesNotStartService() {
        this.settings.enabled = false;
        CobwebRemoverModule module = this.newModule();
        module.start();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.scheduler.asyncCalls);
        assertEquals(0, this.scheduler.task.cancelCalls);
    }

    @Test
    void listenerFailureRollsBackWithoutTask() {
        this.listeners.failOnRegisterCall = 0;
        CobwebRemoverModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.scheduler.asyncCalls);
    }

    @Test
    void namedCoreStopStopsOnlyCobwebRemoverModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        CobwebRemoverModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("cobwebremover");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.scheduler.task.cancelCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresCobwebRemoverBetweenRecipesAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int recipes = fieldNames.indexOf("recipesModule");
        int cobweb = fieldNames.indexOf("cobwebRemoverModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(recipes >= 0);
        assertTrue(cobweb > recipes);
        assertTrue(handlerManager > cobweb);
        assertEquals(CobwebRemoverModule.class,
            Lazarus.class.getDeclaredField("cobwebRemoverModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.block.CobwebRemoveHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.cobwebremover.CobwebRemoverModule",
            false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverScheduler",
            false, loader));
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
