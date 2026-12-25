package me.qiooip.lazarus.modules.purge;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.purge.bukkit.command.PurgeCommandHandler;
import me.qiooip.lazarus.modules.purge.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.purge.support.FakePurgeBroadcasts;
import me.qiooip.lazarus.modules.purge.support.FakePurgeDurationParser;
import me.qiooip.lazarus.modules.purge.support.FakePurgeFormatter;
import me.qiooip.lazarus.modules.purge.support.FakePurgeMessages;
import me.qiooip.lazarus.modules.purge.support.FakePurgeServer;
import me.qiooip.lazarus.modules.purge.support.FakePurgeTimers;
import me.qiooip.lazarus.modules.purge.support.TestPurgePlayer;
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

class PurgeModuleTest {

    private FakePurgeMessages messages;
    private FakePurgeFormatter formatter;
    private FakePurgeTimers timers;
    private FakePurgeBroadcasts broadcasts;
    private FakePurgeDurationParser parser;
    private FakePurgeServer server;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakePurgeMessages();
        this.formatter = new FakePurgeFormatter();
        this.timers = new FakePurgeTimers();
        this.broadcasts = new FakePurgeBroadcasts();
        this.parser = new FakePurgeDurationParser();
        this.server = new FakePurgeServer();
        this.commands = new FakeCommandRegistrar();
    }

    private PurgeModule newModule() {
        return new PurgeModule(this.messages, this.formatter, this.timers, this.broadcasts,
            this.parser, this.server, this.commands);
    }

    @Test
    void nameIsPurgeAndApiDelegatesToService() {
        PurgeModule module = this.newModule();
        assertEquals("purge", module.name());
        assertTrue(module instanceof PurgeApi);

        assertTrue(!module.isActive());
        this.timers.purgeActive = true;
        assertTrue(module.isActive());
        module.startPrePurgeTask(new TestPurgePlayer("Admin").asPlayer(), 1, 2);
        assertEquals(1, this.timers.activateInitialDelayCalls);
        module.startPurge(3);
        assertEquals(1, this.timers.activatePurgeCalls);
        this.timers.preTaskOrActive = true;
        module.stopPurge(new TestPurgePlayer("Admin").asPlayer());
        assertEquals(1, this.timers.cancelCalls);
        assertEquals(3, this.broadcasts.messages.size());
    }

    @Test
    void startRegistersPurgeCommandWithoutAliases() {
        PurgeModule module = this.newModule();
        module.start();
        assertEquals(1, this.commands.registrations.size());
        assertEquals("purge", this.commands.registrations.get(0).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(0).aliases);
        assertEquals(PurgeCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        module.stop();
    }

    @Test
    void namedCoreStopStopsOnlyPurgeModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        PurgeModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("purge");

        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void commandRegistrationFailurePropagates() {
        this.commands.failOnName = "purge";
        PurgeModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);
        assertThrows(IllegalStateException.class, core::start);
    }

    @Test
    void bootstrapDeclaresPurgeBetweenCobwebRemoverAndHandlerManagerAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int cobweb = fieldNames.indexOf("cobwebRemoverModule");
        int purge = fieldNames.indexOf("purgeModule");
        int handlerManager = fieldNames.indexOf("handlerManager");

        assertTrue(cobweb >= 0);
        assertTrue(purge > cobweb);
        assertTrue(handlerManager > purge);
        assertEquals(PurgeModule.class, Lazarus.class.getDeclaredField("purgeModule").getType());
        assertEquals(PurgeApi.class, Lazarus.class.getDeclaredField("purgeHandler").getType());
        assertEquals(PurgeApi.class, Lazarus.class.getMethod("getPurgeHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.timer.PurgeHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.PurgeCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.purge.PurgeModule", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.purge.api.PurgeApi", false, loader));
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
