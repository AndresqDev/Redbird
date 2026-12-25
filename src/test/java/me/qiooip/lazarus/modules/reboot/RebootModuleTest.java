package me.qiooip.lazarus.modules.reboot;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.reboot.api.RebootApi;
import me.qiooip.lazarus.modules.reboot.bukkit.command.RebootCommandHandler;
import me.qiooip.lazarus.modules.reboot.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootBroadcasts;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootMessages;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootScheduler;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootServer;
import me.qiooip.lazarus.modules.reboot.support.FakeRebootTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RebootModuleTest {

    private FakeRebootMessages messages;
    private FakeRebootTime time;
    private FakeRebootBroadcasts broadcasts;
    private FakeRebootScheduler scheduler;
    private FakeRebootServer server;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakeRebootMessages();
        this.time = new FakeRebootTime();
        this.broadcasts = new FakeRebootBroadcasts();
        this.scheduler = new FakeRebootScheduler();
        this.server = new FakeRebootServer();
        this.commands = new FakeCommandRegistrar();
    }

    private RebootModule newModule() {
        return new RebootModule(this.messages, this.time, this.broadcasts, this.scheduler,
            this.server, this.commands);
    }

    @Test
    void startRegistersRebootCommandAndApiDelegatesToService() {
        RebootModule module = this.newModule();
        assertEquals("reboot", module.name());
        module.start();
        assertEquals(1, this.commands.registrations.size());
        FakeCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("reboot", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof RebootCommandHandler);
        assertFalse(module.isRebooting());
        module.startReboot(60);
        assertTrue(module.isRebooting());
        assertEquals("S60", module.getScoreboardEntry());
        assertEquals(2, this.broadcasts.sent.size());
        module.cancelReboot();
        assertFalse(module.isRebooting());
        assertEquals(4, this.broadcasts.sent.size());
        module.stop();
    }

    @Test
    void namedCoreStopDoesNotInterfereWithOtherModules() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("reboot");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresRebootBetweenEndPortalAndHandlerManagerAndRemovesLegacyClasses()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int endPortal = names.indexOf("endPortalModule");
        int reboot = names.indexOf("rebootModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(endPortal >= 0);
        assertTrue(reboot > endPortal);
        assertTrue(handlerManager > reboot);
        assertEquals(RebootModule.class, Lazarus.class.getDeclaredField("rebootModule").getType());
        assertEquals(RebootApi.class, Lazarus.class.getDeclaredField("rebootHandler").getType());
        assertEquals(RebootApi.class, Lazarus.class.getMethod("getRebootHandler").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.staff.RebootHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.RebootCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.reboot.RebootModule",
            false, Lazarus.class.getClassLoader()));
        assertNotNull(Lazarus.class.getMethod("getRebootHandler"));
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
