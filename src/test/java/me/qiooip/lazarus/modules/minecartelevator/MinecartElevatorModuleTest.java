package me.qiooip.lazarus.modules.minecartelevator;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.minecartelevator.bukkit.MinecartElevatorService;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorClaims;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorMessages;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorScheduler;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorSettings;
import me.qiooip.lazarus.modules.minecartelevator.support.FakeMinecartElevatorTimers;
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

class MinecartElevatorModuleTest {

    private FakeMinecartElevatorSettings settings;
    private FakeMinecartElevatorClaims claims;
    private FakeMinecartElevatorTimers timers;
    private FakeMinecartElevatorMessages messages;
    private FakeMinecartElevatorScheduler scheduler;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeMinecartElevatorSettings();
        this.claims = new FakeMinecartElevatorClaims();
        this.timers = new FakeMinecartElevatorTimers();
        this.messages = new FakeMinecartElevatorMessages();
        this.scheduler = new FakeMinecartElevatorScheduler();
        this.listeners = new FakeListenerRegistrar();
    }

    private MinecartElevatorModule newModule() {
        return new MinecartElevatorModule(this.settings, this.claims, this.timers,
            this.messages, this.scheduler, this.listeners);
    }

    @Test
    void startAndStopRegisterListener() {
        MinecartElevatorModule module = this.newModule();
        assertEquals("minecartelevator", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof MinecartElevatorService);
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
        core.stop("minecartelevator");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresMinecartElevatorAfterEntityLimiterAndRemovesLegacyHandler()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int limiter = names.indexOf("entityLimiterModule");
        int minecart = names.indexOf("minecartElevatorModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(limiter >= 0);
        assertTrue(minecart > limiter);
        assertTrue(handlerManager > minecart);
        assertEquals(MinecartElevatorModule.class,
            Lazarus.class.getDeclaredField("minecartElevatorModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.elevator.MinecartElevatorHandler"));
        assertNotNull(Class.forName(
            "me.qiooip.lazarus.modules.minecartelevator.MinecartElevatorModule",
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
