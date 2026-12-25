package me.qiooip.lazarus.modules.foundore;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.foundore.bukkit.FoundOreService;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOreBlocks;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOreMessages;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOrePlayers;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOreSettings;
import me.qiooip.lazarus.modules.foundore.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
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
import static org.mockito.Mockito.mock;

class FoundOreModuleTest {

    private ProfilesApi profiles;
    private ChatControlApi chatControl;
    private FakeFoundOreSettings settings;
    private FakeFoundOreMessages messages;
    private FakeFoundOreBlocks blocks;
    private FakeFoundOrePlayers players;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.chatControl = mock(ChatControlApi.class);
        this.settings = new FakeFoundOreSettings();
        this.messages = new FakeFoundOreMessages();
        this.blocks = new FakeFoundOreBlocks();
        this.players = new FakeFoundOrePlayers();
        this.listeners = new FakeListenerRegistrar();
    }

    private FoundOreModule newModule() {
        return new FoundOreModule(this.profiles, this.chatControl, this.settings, this.messages,
            this.blocks, this.players, this.listeners);
    }

    @Test
    void nameIsFoundOre() {
        assertEquals("foundore", this.newModule().name());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        FoundOreModule module = this.newModule();
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof FoundOreService);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        FoundOreModule module = this.newModule();
        module.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        FoundOreModule failed = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(failed);
        assertThrows(IllegalStateException.class, core::start);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void namedCoreStopStopsOnlyFoundOreModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        FoundOreModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("foundore");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapPreservesFilterFoundOreFreezeOrderAndRemovesLegacyClass() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int filterModule = fieldNames.indexOf("filterModule");
        int foundOreModule = fieldNames.indexOf("foundOreModule");
        int freezeModule = fieldNames.indexOf("freezeModule");

        assertTrue(filterModule >= 0);
        assertTrue(foundOreModule > filterModule);
        assertTrue(freezeModule > foundOreModule);
        assertEquals(FoundOreModule.class, Lazarus.class.getDeclaredField("foundOreModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.block.FoundOreHandler"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.foundore.FoundOreModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.foundore.api.FoundOreSettings", false, loader));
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
