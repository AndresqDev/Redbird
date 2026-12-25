package me.qiooip.lazarus.modules.entitylimiter;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.entitylimiter.bukkit.EntityLimiterService;
import me.qiooip.lazarus.modules.entitylimiter.support.FakeEntityLimiterSettings;
import me.qiooip.lazarus.modules.entitylimiter.support.FakeEntityLimits;
import me.qiooip.lazarus.modules.entitylimiter.support.FakeListenerRegistrar;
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

class EntityLimiterModuleTest {

    private FakeEntityLimits limits;
    private FakeEntityLimiterSettings settings;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.limits = new FakeEntityLimits();
        this.settings = new FakeEntityLimiterSettings();
        this.listeners = new FakeListenerRegistrar();
    }

    private EntityLimiterModule newModule() {
        return new EntityLimiterModule(this.limits, this.settings, this.listeners);
    }

    @Test
    void startAndStopRegisterListener() {
        EntityLimiterModule module = this.newModule();
        assertEquals("entitylimiter", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof EntityLimiterService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("entitylimiter");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresEntityLimiterAfterPortalAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int portal = names.indexOf("portalModule");
        int limiter = names.indexOf("entityLimiterModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(portal >= 0);
        assertTrue(limiter > portal);
        assertTrue(handlerManager > limiter);
        assertEquals(EntityLimiterModule.class,
            Lazarus.class.getDeclaredField("entityLimiterModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.limiter.EntityLimiterHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.entitylimiter.EntityLimiterModule",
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
