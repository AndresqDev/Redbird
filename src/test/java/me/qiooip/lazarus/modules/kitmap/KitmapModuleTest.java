package me.qiooip.lazarus.modules.kitmap;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.kitmap.bukkit.KitmapService;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapClaims;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapCommands;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapMessages;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapScheduler;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapSettings;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapTimers;
import me.qiooip.lazarus.modules.kitmap.support.FakeKitmapWorlds;
import me.qiooip.lazarus.modules.kitmap.support.FakeListenerRegistrar;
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

class KitmapModuleTest {

    private FakeKitmapSettings settings;
    private FakeKitmapTimers timers;
    private FakeKitmapClaims claims;
    private FakeKitmapCommands commands;
    private FakeKitmapMessages messages;
    private FakeKitmapScheduler scheduler;
    private FakeKitmapWorlds worlds;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeKitmapSettings();
        this.timers = new FakeKitmapTimers();
        this.claims = new FakeKitmapClaims();
        this.commands = new FakeKitmapCommands();
        this.messages = new FakeKitmapMessages();
        this.scheduler = new FakeKitmapScheduler();
        this.worlds = new FakeKitmapWorlds();
        this.listeners = new FakeListenerRegistrar();
    }

    private KitmapModule newModule() {
        return new KitmapModule(this.settings, this.timers, this.claims, this.commands,
            this.messages, this.scheduler, this.worlds, this.listeners);
    }

    @Test
    void startAndStopDelegateConditionalLifecycle() {
        KitmapModule module = this.newModule();
        assertEquals("kitmap", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof KitmapService);
        assertEquals(1, this.timers.clearPvpProtectionsCalls);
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
        core.stop("kitmap");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresKitmapBetweenPotionLimiterAndHandlerManagerAndRemovesLegacyHandler()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int potion = names.indexOf("potionLimiterModule");
        int kitmap = names.indexOf("kitmapModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(potion >= 0);
        assertTrue(kitmap > potion);
        assertTrue(handlerManager > kitmap);
        assertEquals(KitmapModule.class,
            Lazarus.class.getDeclaredField("kitmapModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.kitmap.KitmapHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.kitmap.KitmapModule",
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
