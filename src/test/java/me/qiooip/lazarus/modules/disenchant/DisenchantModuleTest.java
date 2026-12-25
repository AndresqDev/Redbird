package me.qiooip.lazarus.modules.disenchant;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.disenchant.bukkit.DisenchantService;
import me.qiooip.lazarus.modules.disenchant.support.FakeDisenchantItems;
import me.qiooip.lazarus.modules.disenchant.support.FakeDisenchantMessages;
import me.qiooip.lazarus.modules.disenchant.support.FakeListenerRegistrar;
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

class DisenchantModuleTest {

    private FakeDisenchantItems items;
    private FakeDisenchantMessages messages;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.items = new FakeDisenchantItems();
        this.messages = new FakeDisenchantMessages();
        this.listeners = new FakeListenerRegistrar();
    }

    private DisenchantModule newModule() {
        return new DisenchantModule(this.items, this.messages, this.listeners);
    }

    @Test
    void nameIsDisenchant() {
        assertEquals("disenchant", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        DisenchantModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof DisenchantService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        DisenchantModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        DisenchantModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyDisenchantModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        DisenchantModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("disenchant");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDisenchantBetweenDisabledBlocksAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int disabledBlocks = fieldNames.indexOf("disabledBlocksModule");
        int disenchant = fieldNames.indexOf("disenchantModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(disabledBlocks >= 0);
        assertTrue(disenchant > disabledBlocks);
        assertTrue(handlerManager > disenchant);
        assertEquals(DisenchantModule.class, Lazarus.class.getDeclaredField("disenchantModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.DisenchantHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.disenchant.DisenchantModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.disenchant.api.DisenchantItems", false, loader));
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
