package me.qiooip.lazarus.modules.headdrop;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.headdrop.bukkit.HeadDropService;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropDrops;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropItems;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropMessages;
import me.qiooip.lazarus.modules.headdrop.support.FakeHeadDropSettings;
import me.qiooip.lazarus.modules.headdrop.support.FakeListenerRegistrar;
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

class HeadDropModuleTest {

    private FakeHeadDropSettings settings;
    private FakeHeadDropItems items;
    private FakeHeadDropDrops drops;
    private FakeHeadDropMessages messages;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeHeadDropSettings();
        this.items = new FakeHeadDropItems();
        this.drops = new FakeHeadDropDrops();
        this.messages = new FakeHeadDropMessages();
        this.listeners = new FakeListenerRegistrar();
    }

    private HeadDropModule newModule() {
        return new HeadDropModule(this.settings, this.items, this.drops, this.messages,
            this.listeners);
    }

    @Test
    void nameStartRegistersListenerAndStopUnregistersOnce() {
        HeadDropModule module = this.newModule();
        assertEquals("headdrop", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof HeadDropService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlyHeadDropModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        HeadDropModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);
        core.stop("headdrop");
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresHeadDropBetweenRankReviveAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int rankRevive = fieldNames.indexOf("rankReviveModule");
        int headDrop = fieldNames.indexOf("headDropModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(rankRevive >= 0);
        assertTrue(headDrop > rankRevive);
        assertTrue(handlerManager > headDrop);
        assertEquals(HeadDropModule.class, Lazarus.class.getDeclaredField("headDropModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.death.HeadDropHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.headdrop.HeadDropModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.headdrop.api.HeadDropSettings", false, loader));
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
