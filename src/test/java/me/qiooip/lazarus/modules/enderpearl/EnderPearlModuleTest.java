package me.qiooip.lazarus.modules.enderpearl;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlAbilities;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlMessages;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlSettings;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlTags;
import me.qiooip.lazarus.modules.enderpearl.support.FakeEnderPearlTimers;
import me.qiooip.lazarus.modules.enderpearl.support.FakeListenerRegistrar;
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

class EnderPearlModuleTest {

    private FakeEnderPearlSettings settings;
    private FakeEnderPearlTimers timers;
    private FakeEnderPearlAbilities abilities;
    private FakeEnderPearlTags tags;
    private FakeEnderPearlMessages messages;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeEnderPearlSettings();
        this.timers = new FakeEnderPearlTimers();
        this.abilities = new FakeEnderPearlAbilities();
        this.tags = new FakeEnderPearlTags();
        this.messages = new FakeEnderPearlMessages();
        this.listeners = new FakeListenerRegistrar();
    }

    private EnderPearlModule newModule() {
        return new EnderPearlModule(this.settings, this.timers, this.abilities, this.tags,
            this.messages, this.listeners);
    }

    @Test
    void startAndStopDelegateListenerRegistration() {
        EnderPearlModule module = this.newModule();
        assertEquals("enderpearl", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0)
            instanceof me.qiooip.lazarus.modules.enderpearl.bukkit.EnderPearlService);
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
        core.stop("enderpearl");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void bootstrapDeclaresEnderPearlBeforeHandlerManagerAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int combatLogger = names.indexOf("combatLoggerModule");
        int enderPearl = names.indexOf("enderPearlModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(combatLogger >= 0);
        assertTrue(enderPearl > combatLogger);
        assertTrue(handlerManager > enderPearl);
        assertEquals(EnderPearlModule.class,
            Lazarus.class.getDeclaredField("enderPearlModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.timer.EnderPearlHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.enderpearl.EnderPearlModule",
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
