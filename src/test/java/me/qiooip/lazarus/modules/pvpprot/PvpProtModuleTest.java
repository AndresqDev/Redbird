package me.qiooip.lazarus.modules.pvpprot;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.pvpprot.bukkit.PvpProtService;
import me.qiooip.lazarus.modules.pvpprot.bukkit.command.PvpProtCommandHandler;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtAttackers;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtClaims;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtClock;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtCommandRegistrar;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtEotw;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtEvents;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtItems;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtListenerRegistrar;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtMessages;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtScheduler;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtSettings;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtTags;
import me.qiooip.lazarus.modules.pvpprot.support.FakePvpProtTimers;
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

class PvpProtModuleTest {

    private FakePvpProtSettings settings;
    private FakePvpProtTimers timers;
    private FakePvpProtAttackers attackers;
    private FakePvpProtItems items;
    private FakePvpProtMessages messages;
    private FakePvpProtClaims claims;
    private FakePvpProtEvents events;
    private FakePvpProtScheduler scheduler;
    private FakePvpProtClock clock;
    private FakePvpProtEotw eotw;
    private FakePvpProtTags tags;
    private FakePvpProtListenerRegistrar listeners;
    private FakePvpProtCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakePvpProtSettings();
        this.timers = new FakePvpProtTimers();
        this.attackers = new FakePvpProtAttackers();
        this.items = new FakePvpProtItems();
        this.messages = new FakePvpProtMessages();
        this.claims = new FakePvpProtClaims();
        this.events = new FakePvpProtEvents();
        this.scheduler = new FakePvpProtScheduler();
        this.clock = new FakePvpProtClock();
        this.eotw = new FakePvpProtEotw();
        this.tags = new FakePvpProtTags();
        this.listeners = new FakePvpProtListenerRegistrar();
        this.commands = new FakePvpProtCommandRegistrar();
    }

    private PvpProtModule newModule() {
        return new PvpProtModule(this.settings, this.timers, this.attackers, this.items,
            this.messages, this.claims, this.events, this.scheduler, this.clock, this.eotw,
            this.tags, this.listeners, this.commands);
    }

    @Test
    void startRegistersListenerBindsClaimEventsAndRegistersPvpCommand() {
        PvpProtModule module = this.newModule();
        assertEquals("pvpprot", module.name());

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof PvpProtService);
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.listener != null);
        assertEquals(1, this.commands.registrations.size());
        FakePvpProtCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("pvp", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof PvpProtCommandHandler);

        module.stop();
        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertTrue(this.listeners.unregistered.get(0) == this.listeners.registered.get(0));
        assertEquals(1, this.events.unbindCalls);
        assertEquals(null, this.events.listener);
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("pvpprot");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void bootstrapDeclaresPvpProtBetweenDeathMessageAndSotwAndRemovesLegacyClasses() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int handlerManager = names.indexOf("handlerManager");
        int deathMessage = names.indexOf("deathMessageModule");
        int pvpProt = names.indexOf("pvpProtModule");
        int sotw = names.indexOf("sotwModule");
        int subclaim = names.indexOf("subclaimModule");
        int kitmap = names.indexOf("kitmapModule");
        assertTrue(handlerManager >= 0);
        assertTrue(deathMessage > handlerManager);
        assertTrue(pvpProt > deathMessage);
        assertTrue(sotw > pvpProt);
        assertTrue(subclaim > sotw);
        assertTrue(kitmap > subclaim);
        assertEquals(PvpProtModule.class, Lazarus.class.getDeclaredField("pvpProtModule").getType());
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.timer.PvpProtHandler"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.commands.PvpCommand"));
        assertThrows(NoSuchMethodException.class, () -> Lazarus.class.getMethod("getPvpProtHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.pvpprot.PvpProtModule",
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
