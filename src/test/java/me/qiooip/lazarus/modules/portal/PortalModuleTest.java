package me.qiooip.lazarus.modules.portal;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.portal.bukkit.PortalService;
import me.qiooip.lazarus.modules.portal.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.portal.support.FakePortalClaims;
import me.qiooip.lazarus.modules.portal.support.FakePortalSettings;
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

class PortalModuleTest {

    private FakePortalSettings settings;
    private FakePortalClaims claims;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakePortalSettings();
        this.claims = new FakePortalClaims();
        this.listeners = new FakeListenerRegistrar();
    }

    private PortalModule newModule() {
        return new PortalModule(this.settings, this.claims, this.listeners);
    }

    @Test
    void startAndStopRegisterListener() {
        PortalModule module = this.newModule();
        assertEquals("portal", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof PortalService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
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
        core.stop("portal");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresPortalBetweenPotionLimiterAndHandlerManagerAndRemovesLegacyHandler()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int potion = names.indexOf("potionLimiterModule");
        int portal = names.indexOf("portalModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(potion >= 0);
        assertTrue(portal > potion);
        assertTrue(handlerManager > portal);
        assertEquals(PortalModule.class, Lazarus.class.getDeclaredField("portalModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.portal.PortalHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.portal.PortalModule",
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
