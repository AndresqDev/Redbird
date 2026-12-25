package me.qiooip.lazarus.modules.netherportaltrap;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.netherportaltrap.bukkit.NetherPortalTrapService;
import me.qiooip.lazarus.modules.netherportaltrap.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.netherportaltrap.support.FakeNetherPortalTrapMessages;
import me.qiooip.lazarus.modules.netherportaltrap.support.FakeNetherPortalTrapScheduler;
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

class NetherPortalTrapModuleTest {

    private FakeNetherPortalTrapMessages messages;
    private FakeNetherPortalTrapScheduler scheduler;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.messages = new FakeNetherPortalTrapMessages();
        this.scheduler = new FakeNetherPortalTrapScheduler();
        this.listeners = new FakeListenerRegistrar();
    }

    private NetherPortalTrapModule newModule() {
        return new NetherPortalTrapModule(this.messages, this.scheduler, this.listeners);
    }

    @Test
    void nameIsNetherPortalTrap() {
        assertEquals("netherportaltrap", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        NetherPortalTrapModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof NetherPortalTrapService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        NetherPortalTrapModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        NetherPortalTrapModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyNetherPortalTrapModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        NetherPortalTrapModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("netherportaltrap");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresNetherPortalTrapAfterGoldenAppleAndBeforeHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int goldenApple = fieldNames.indexOf("goldenAppleModule");
        int portalTrap = fieldNames.indexOf("netherPortalTrapModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(goldenApple >= 0);
        assertTrue(portalTrap > goldenApple);
        assertTrue(handlerManager > portalTrap);
        assertEquals(NetherPortalTrapModule.class,
            Lazarus.class.getDeclaredField("netherPortalTrapModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.portal.NetherPortalTrapHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.netherportaltrap.NetherPortalTrapModule",
            false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapScheduler",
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
