package me.qiooip.lazarus.modules.dynamic;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.dynamic.bukkit.DynamicService;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicBroadcasts;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicChat;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicClaims;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicColors;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicEvents;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicItems;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicListenerRegistrar;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicMessages;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicProfiles;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicRandom;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicRuntime;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicScheduler;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicServer;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicSettings;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicTimers;
import me.qiooip.lazarus.modules.dynamic.support.FakeDynamicTransfer;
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

class DynamicModuleTest {

    private FakeDynamicSettings settings;
    private FakeDynamicMessages messages;
    private FakeDynamicClaims claims;
    private FakeDynamicRuntime runtime;
    private FakeDynamicItems items;
    private FakeDynamicScheduler scheduler;
    private FakeDynamicProfiles profiles;
    private FakeDynamicTimers timers;
    private FakeDynamicRandom random;
    private FakeDynamicTransfer transfer;
    private FakeDynamicServer server;
    private FakeDynamicBroadcasts broadcasts;
    private FakeDynamicColors colors;
    private FakeDynamicChat chat;
    private FakeDynamicEvents events;
    private FakeDynamicListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDynamicSettings();
        this.messages = new FakeDynamicMessages();
        this.claims = new FakeDynamicClaims();
        this.runtime = new FakeDynamicRuntime();
        this.items = new FakeDynamicItems();
        this.scheduler = new FakeDynamicScheduler();
        this.profiles = new FakeDynamicProfiles();
        this.timers = new FakeDynamicTimers();
        this.random = new FakeDynamicRandom();
        this.transfer = new FakeDynamicTransfer();
        this.server = new FakeDynamicServer();
        this.broadcasts = new FakeDynamicBroadcasts();
        this.colors = new FakeDynamicColors();
        this.chat = new FakeDynamicChat();
        this.events = new FakeDynamicEvents();
        this.listeners = new FakeDynamicListenerRegistrar();
    }

    private DynamicModule newModule() {
        return new DynamicModule(this.settings, this.messages, this.claims, this.runtime,
            this.items, this.scheduler, this.profiles, this.timers, this.random, this.transfer,
            this.server, this.broadcasts, this.colors, this.chat, this.events, this.listeners);
    }

    @Test
    void startInitializesRuntimeRegistersListenerAndBindsKickEvents() {
        DynamicModule module = this.newModule();
        assertEquals("dynamic", module.name());

        module.start();
        module.start();

        assertEquals(Arrays.asList("weather", "listeners"), this.runtime.calls);
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof DynamicService);
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.listener != null);

        module.stop();
        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertTrue(this.listeners.unregistered.get(0) == this.listeners.registered.get(0));
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("dynamic");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void bootstrapDeclaresDynamicBetweenEnchantLimiterAndDeathMessageAndRemovesLegacyClass() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int enchantLimiter = names.indexOf("enchantLimiterModule");
        int dynamic = names.indexOf("dynamicModule");
        int deathMessage = names.indexOf("deathMessageModule");
        int pvpProt = names.indexOf("pvpProtModule");
        int sotw = names.indexOf("sotwModule");
        assertTrue(enchantLimiter >= 0);
        assertTrue(dynamic > enchantLimiter);
        assertTrue(deathMessage > dynamic);
        assertTrue(pvpProt > deathMessage);
        assertTrue(sotw > pvpProt);
        assertEquals(DynamicModule.class, Lazarus.class.getDeclaredField("dynamicModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.DynamicEventHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.dynamic.DynamicModule",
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
