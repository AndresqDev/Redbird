package me.qiooip.lazarus.modules.killstreak;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakApi;
import me.qiooip.lazarus.modules.killstreak.bukkit.KillstreakService;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakBroadcasts;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakCommands;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakMessages;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakProfiles;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakRewards;
import me.qiooip.lazarus.modules.killstreak.support.FakeKillstreakSettings;
import me.qiooip.lazarus.modules.killstreak.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.killstreak.support.TestKillstreakPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KillstreakModuleTest {

    private FakeKillstreakSettings settings;
    private FakeKillstreakRewards rewards;
    private FakeKillstreakProfiles profiles;
    private FakeKillstreakCommands commands;
    private FakeKillstreakBroadcasts broadcasts;
    private FakeKillstreakMessages messages;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.settings = new FakeKillstreakSettings();
        this.rewards = new FakeKillstreakRewards();
        this.profiles = new FakeKillstreakProfiles();
        this.commands = new FakeKillstreakCommands();
        this.broadcasts = new FakeKillstreakBroadcasts();
        this.messages = new FakeKillstreakMessages();
        this.listeners = new FakeListenerRegistrar();
    }

    private KillstreakModule newModule() {
        return new KillstreakModule(this.settings, this.rewards, this.profiles, this.commands,
            this.broadcasts, this.messages, this.listeners);
    }

    @Test
    void nameStartRegistersListenerAndApiDelegates() {
        KillstreakModule module = this.newModule();
        assertEquals("killstreak", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof KillstreakService);
        TestKillstreakPlayer player = new TestKillstreakPlayer("Player");
        module.checkKillerKillstreak(player.asPlayer());
        assertEquals(1, this.profiles.streaks.get(player.asPlayer()));
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void namedCoreStopStopsOnlyKillstreak() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        KillstreakModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);
        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);
        core.stop("killstreak");
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresKillstreakBetweenCrowbarAndHandlerManagerAndRemovesLegacyClass() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int crowbar = names.indexOf("crowbarModule");
        int killstreak = names.indexOf("killstreakModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(crowbar >= 0);
        assertTrue(killstreak > crowbar);
        assertTrue(handlerManager > killstreak);
        assertEquals(KillstreakModule.class, Lazarus.class.getDeclaredField("killstreakModule").getType());
        assertEquals(KillstreakApi.class, Lazarus.class.getDeclaredField("killstreakHandler").getType());
        assertEquals(KillstreakApi.class, Lazarus.class.getMethod("getKillstreakHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.kitmap.KillstreakHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.killstreak.KillstreakModule", false,
            Lazarus.class.getClassLoader()));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.killstreak.api.KillstreakApi", false,
            Lazarus.class.getClassLoader()));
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
