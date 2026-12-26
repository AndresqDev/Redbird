package me.qiooip.lazarus.modules.enchantlimiter;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterItems;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterMessages;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterRules;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeEnchantLimiterSettings;
import me.qiooip.lazarus.modules.enchantlimiter.support.FakeListenerRegistrar;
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

class EnchantLimiterModuleTest {

    private FakeEnchantLimiterRules rules;
    private FakeEnchantLimiterSettings settings;
    private FakeEnchantLimiterMessages messages;
    private FakeEnchantLimiterItems items;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.rules = new FakeEnchantLimiterRules();
        this.settings = new FakeEnchantLimiterSettings();
        this.messages = new FakeEnchantLimiterMessages();
        this.items = new FakeEnchantLimiterItems();
        this.listeners = new FakeListenerRegistrar();
    }

    private EnchantLimiterModule newModule() {
        return new EnchantLimiterModule(this.rules, this.settings, this.messages, this.items,
            this.listeners);
    }

    @Test
    void startAndStopDelegateListenerRegistrationOnce() {
        EnchantLimiterModule module = this.newModule();
        assertEquals("enchantlimiter", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0)
            instanceof me.qiooip.lazarus.modules.enchantlimiter.bukkit.EnchantLimiterService);
        module.stop();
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
        core.stop("enchantlimiter");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void bootstrapDeclaresEnchantLimiterBeforeHandlerManagerAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int enderPearl = names.indexOf("enderPearlModule");
        int enchantLimiter = names.indexOf("enchantLimiterModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(enderPearl >= 0);
        assertTrue(enchantLimiter > enderPearl);
        assertTrue(handlerManager > enchantLimiter);
        assertEquals(EnchantLimiterModule.class,
            Lazarus.class.getDeclaredField("enchantLimiterModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.limiter.EnchantLimiterHandler"));
        assertNotNull(Class.forName(
            "me.qiooip.lazarus.modules.enchantlimiter.EnchantLimiterModule",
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
