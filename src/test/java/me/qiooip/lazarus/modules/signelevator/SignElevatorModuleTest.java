package me.qiooip.lazarus.modules.signelevator;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.signelevator.bukkit.SignElevatorService;
import me.qiooip.lazarus.modules.signelevator.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorClaims;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorCombat;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorMessages;
import me.qiooip.lazarus.modules.signelevator.support.FakeSignElevatorSettings;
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

class SignElevatorModuleTest {

    private FakeSignElevatorSettings settings;
    private FakeSignElevatorMessages messages;
    private FakeSignElevatorClaims claims;
    private FakeSignElevatorCombat combat;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSignElevatorSettings();
        this.messages = new FakeSignElevatorMessages();
        this.claims = new FakeSignElevatorClaims();
        this.combat = new FakeSignElevatorCombat();
        this.listeners = new FakeListenerRegistrar();
    }

    private SignElevatorModule newModule() {
        return new SignElevatorModule(this.settings, this.messages, this.claims, this.combat,
            this.listeners);
    }

    @Test
    void nameStartRegistersListenerAndStopUnregistersOnce() {
        SignElevatorModule module = this.newModule();
        assertEquals("signelevator", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof SignElevatorService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlySignElevatorModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        SignElevatorModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("signelevator");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresSignElevatorBetweenDeathSignAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int deathSign = fieldNames.indexOf("deathSignModule");
        int signElevator = fieldNames.indexOf("signElevatorModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(deathSign >= 0);
        assertTrue(signElevator > deathSign);
        assertTrue(handlerManager > signElevator);
        assertEquals(SignElevatorModule.class,
            Lazarus.class.getDeclaredField("signElevatorModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.elevator.SignElevatorHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.signelevator.SignElevatorModule",
            false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.signelevator.api.SignElevatorSettings",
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
