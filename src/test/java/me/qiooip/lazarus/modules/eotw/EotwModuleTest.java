package me.qiooip.lazarus.modules.eotw;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.eotw.bukkit.command.EotwCommandHandler;
import me.qiooip.lazarus.modules.eotw.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwBroadcasts;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwDeathbans;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwEvents;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwFactions;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwKoths;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwMessages;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwPlayers;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwScheduler;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwSettings;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwTime;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwTimers;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EotwModuleTest {

    private FakeEotwSettings settings;
    private FakeEotwKoths koths;
    private FakeEotwFactions factions;
    private FakeEotwDeathbans deathbans;
    private FakeEotwBroadcasts broadcasts;
    private FakeEotwTimers timers;
    private FakeEotwPlayers players;
    private FakeEotwScheduler scheduler;
    private FakeEotwEvents events;
    private FakeEotwMessages messages;
    private FakeEotwTime time;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeEotwSettings();
        this.koths = new FakeEotwKoths();
        this.factions = new FakeEotwFactions();
        this.deathbans = new FakeEotwDeathbans();
        this.broadcasts = new FakeEotwBroadcasts();
        this.timers = new FakeEotwTimers();
        this.players = new FakeEotwPlayers();
        this.scheduler = new FakeEotwScheduler();
        this.events = new FakeEotwEvents();
        this.messages = new FakeEotwMessages();
        this.time = new FakeEotwTime();
        this.commands = new FakeCommandRegistrar();
    }

    private EotwModule newModule() {
        return new EotwModule(this.settings, this.koths, this.factions, this.deathbans,
            this.broadcasts, this.timers, this.players, this.scheduler, this.events,
            this.messages, this.time, this.commands);
    }

    @Test
    void startRegistersEotwCommandAndBindsEventsAndStopUnbinds() {
        EotwModule module = this.newModule();
        assertEquals("eotw", module.name());
        assertFalse(module.isActive());

        module.start();
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.bound);
        assertEquals(1, this.commands.registrations.size());
        FakeCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("eotw", registration.name);
        assertEquals(Collections.emptyList(), registration.aliases);
        assertTrue(registration.handler instanceof EotwCommandHandler);

        module.stop();
        assertEquals(1, this.events.unbindCalls);
        assertFalse(this.events.bound);
    }

    @Test
    void apiDelegatesToService() {
        EotwModule module = this.newModule();
        module.start();
        CommandSender sender = org.mockito.Mockito.mock(CommandSender.class);

        module.startPreEotwTask(sender, 30);
        assertEquals(1, this.timers.activations.size());
        assertEquals(30, this.timers.activations.get(0).delay);
        assertEquals(Collections.singletonList("TIMER:30"), this.broadcasts.messages);

        module.startEotw(10);
        assertTrue(module.isActive());
        assertEquals(Collections.singletonList("EOTW"), this.koths.startCalls);

        module.stopEotw(sender);
        assertFalse(module.isActive());
        assertEquals(Collections.singletonList("EOTW"), this.koths.stopRunningCalls);
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("eotw");
        assertEquals(1, this.events.unbindCalls);
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void bootstrapDeclaresEotwAfterRankAnnouncerAndRemovesLegacyClasses() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int handlerManager = names.indexOf("handlerManager");
        int rankAnnouncer = names.indexOf("rankAnnouncerModule");
        int eotw = names.indexOf("eotwModule");
        int leaderboard = names.indexOf("leaderboardModule");
        assertTrue(handlerManager >= 0);
        assertTrue(rankAnnouncer > handlerManager);
        assertTrue(eotw > rankAnnouncer);
        assertTrue(leaderboard > eotw);
        assertEquals(EotwModule.class, Lazarus.class.getDeclaredField("eotwModule").getType());
        assertEquals(EotwApi.class, Lazarus.class.getDeclaredField("eotwHandler").getType());
        assertEquals(EotwApi.class,
            Lazarus.class.getMethod("getEotwHandler").getReturnType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.timer.EotwHandler"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.commands.staff.EotwCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.eotw.EotwModule",
            false, Lazarus.class.getClassLoader()));
        assertNotNull(Lazarus.class.getMethod("getEotwHandler"));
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
