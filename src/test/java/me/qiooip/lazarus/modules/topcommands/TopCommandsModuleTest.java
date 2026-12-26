package me.qiooip.lazarus.modules.topcommands;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.CoordsCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.FocusCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.HelpCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.LazarusCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.ListCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.MinerEffectsCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.ReportCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.RequestCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.SpawnCreditsCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.TellLocationCommandHandler;
import me.qiooip.lazarus.modules.topcommands.bukkit.command.UnfocusCommandHandler;
import me.qiooip.lazarus.modules.topcommands.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsBroadcasts;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsClock;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMinerEffects;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsPlugin;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsProfiles;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsVanish;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TopCommandsModuleTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsConfig config;
    private FakeTopCommandsServer server;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsClock clock;
    private FakeTopCommandsFormatter formatter;
    private FakeTopCommandsBroadcasts broadcasts;
    private FakeTopCommandsCooldowns cooldowns;
    private FakeTopCommandsFactions factions;
    private FakeTopCommandsVanish vanish;
    private FakeTopCommandsMinerEffects minerEffects;
    private FakeTopCommandsProfiles profiles;
    private FakeTopCommandsPlugin plugin;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.config = new FakeTopCommandsConfig();
        this.server = new FakeTopCommandsServer();
        this.scheduler = new FakeTopCommandsScheduler();
        this.clock = new FakeTopCommandsClock();
        this.formatter = new FakeTopCommandsFormatter();
        this.broadcasts = new FakeTopCommandsBroadcasts();
        this.cooldowns = new FakeTopCommandsCooldowns();
        this.factions = new FakeTopCommandsFactions();
        this.vanish = new FakeTopCommandsVanish();
        this.minerEffects = new FakeTopCommandsMinerEffects();
        this.profiles = new FakeTopCommandsProfiles();
        this.plugin = new FakeTopCommandsPlugin();
        this.commands = new FakeCommandRegistrar();
    }

    private TopCommandsModule newModule() {
        return new TopCommandsModule(this.messages, this.config, this.server, this.scheduler,
            this.clock, this.formatter, this.broadcasts, this.cooldowns, this.factions,
            this.vanish, this.minerEffects, this.profiles, this.plugin, this.commands);
    }

    @Test
    void nameIsTopCommands() {
        assertEquals("topcommands", this.newModule().name());
    }

    @Test
    void startRegistersAllCommandsInLegacyOrderWithAliasesAndHandlers() {
        TopCommandsModule module = this.newModule();
        module.start();

        assertEquals(11, this.commands.registrations.size());
        assertRegistration(0, "coords", Collections.emptyList(), CoordsCommandHandler.class);
        assertRegistration(1, "focus", Collections.emptyList(), FocusCommandHandler.class);
        assertRegistration(2, "help", Collections.singletonList("?"),
            HelpCommandHandler.class);
        assertRegistration(3, "lazarus", Collections.emptyList(),
            LazarusCommandHandler.class);
        assertRegistration(4, "list", Collections.emptyList(), ListCommandHandler.class);
        assertRegistration(5, "minereffects", Collections.singletonList("minereffect"),
            MinerEffectsCommandHandler.class);
        assertRegistration(6, "report", Collections.emptyList(), ReportCommandHandler.class);
        assertRegistration(7, "request", Collections.singletonList("helpop"),
            RequestCommandHandler.class);
        assertRegistration(8, "spawncredits", Collections.emptyList(),
            SpawnCreditsCommandHandler.class);
        assertRegistration(9, "telllocation", Arrays.asList("tellloc", "tl"),
            TellLocationCommandHandler.class);
        assertRegistration(10, "unfocus", Collections.emptyList(),
            UnfocusCommandHandler.class);
    }

    private void assertRegistration(int index, String name, List<String> aliases,
                                   Class<?> handlerClass) {
        FakeCommandRegistrar.Registration registration = this.commands.registrations.get(index);
        assertEquals(name, registration.name);
        assertEquals(aliases, registration.aliases);
        assertSame(handlerClass, registration.handler.getClass());
    }

    @Test
    void stopIsRepeatedlySafeAndDoesNotUnregisterCommands() {
        TopCommandsModule module = this.newModule();
        module.start();
        module.stop();
        module.stop();
        assertEquals(11, this.commands.registrations.size());
    }

    @Test
    void registrationFailurePropagatesAndCoreStopsModule() {
        this.commands.failOnName = "help";
        TopCommandsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);
        assertEquals(3, this.commands.registrations.size());
    }

    @Test
    void namedCoreStopStopsOnlyTopCommandsAndPreservesOtherModules() {
        List<String> events = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("before", events));
        core.register(new RecordingTopCommandsModule(this.newModule(), events));
        core.register(new TraceModule("after", events));

        core.start();
        assertEquals(Arrays.asList("start:before", "start:topcommands", "start:after"),
            events);

        core.stop("topcommands");
        assertEquals(Arrays.asList("start:before", "start:topcommands", "start:after",
            "stop:topcommands"), events);

        core.stop("after");
        core.stop();
        assertEquals(Arrays.asList("start:before", "start:topcommands", "start:after",
            "stop:topcommands", "stop:after", "stop:before"), events);
    }

    private static final class RecordingTopCommandsModule implements Module {

        private final TopCommandsModule delegate;
        private final List<String> events;

        private RecordingTopCommandsModule(TopCommandsModule delegate, List<String> events) {
            this.delegate = delegate;
            this.events = events;
        }

        @Override
        public String name() {
            return this.delegate.name();
        }

        @Override
        public void start() {
            this.delegate.start();
            this.events.add("start:" + this.delegate.name());
        }

        @Override
        public void stop() {
            this.delegate.stop();
            this.events.add("stop:" + this.delegate.name());
        }
    }

    private static final class TraceModule implements Module {

        private final String name;
        private final List<String> events;

        private TraceModule(String name, List<String> events) {
            this.name = name;
            this.events = events;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public void start() {
            this.events.add("start:" + this.name);
        }

        @Override
        public void stop() {
            this.events.add("stop:" + this.name);
        }
    }

    @Test
    void dependenciesAreRequired() {
        assertThrows(NullPointerException.class, () -> new TopCommandsModule(null, this.config,
            this.server, this.scheduler, this.clock, this.formatter, this.broadcasts,
            this.cooldowns, this.factions, this.vanish, this.minerEffects, this.profiles,
            this.plugin, this.commands));
        assertThrows(NullPointerException.class, () -> new TopCommandsModule(this.messages,
            this.config, this.server, this.scheduler, this.clock, this.formatter, this.broadcasts,
            this.cooldowns, this.factions, this.vanish, this.minerEffects, this.profiles,
            this.plugin, null));
    }

    @Test
    void moduleIsDiscoverableByClassNameAndModuleContract() {
        TopCommandsModule module = this.newModule();
        assertTrue(module instanceof Module);
        assertEquals(TopCommandsModule.class.getSimpleName(), "TopCommandsModule");
    }
}
