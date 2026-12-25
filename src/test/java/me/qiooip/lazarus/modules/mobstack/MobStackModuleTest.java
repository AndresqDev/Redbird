package me.qiooip.lazarus.modules.mobstack;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.mobstack.bukkit.MobStackService;
import me.qiooip.lazarus.modules.mobstack.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.mobstack.support.FakeMobStackLoggers;
import me.qiooip.lazarus.modules.mobstack.support.FakeMobStackSettings;
import me.qiooip.lazarus.modules.mobstack.support.FakeMobStackWorlds;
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

class MobStackModuleTest {

    private FakeMobStackSettings settings;
    private FakeMobStackLoggers loggers;
    private FakeMobStackWorlds worlds;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeMobStackSettings();
        this.loggers = new FakeMobStackLoggers();
        this.worlds = new FakeMobStackWorlds();
        this.listeners = new FakeListenerRegistrar();
    }

    private MobStackModule newModule() {
        return new MobStackModule(this.settings, this.loggers, this.worlds, this.listeners);
    }

    @Test
    void startAndStopDelegateConditionalLifecycle() {
        MobStackModule module = this.newModule();
        assertEquals("mobstack", module.name());
        module.start();
        assertTrue(this.listeners.registered.size() == 1);
        assertTrue(this.listeners.registered.get(0) instanceof MobStackService);
        module.stop();
        assertTrue(this.listeners.unregistered.size() == 1);
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("mobstack");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresMobStackAfterHandlerManagerAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int handlerManager = names.indexOf("handlerManager");
        int mobStack = names.indexOf("mobStackModule");
        assertTrue(handlerManager >= 0);
        assertTrue(mobStack > handlerManager);
        assertEquals(MobStackModule.class,
            Lazarus.class.getDeclaredField("mobStackModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.MobStackHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.mobstack.MobStackModule",
            false, Lazarus.class.getClassLoader()));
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
