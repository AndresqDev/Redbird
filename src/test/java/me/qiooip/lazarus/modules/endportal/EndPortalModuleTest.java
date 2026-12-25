package me.qiooip.lazarus.modules.endportal;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.endportal.api.EndPortalApi;
import me.qiooip.lazarus.modules.endportal.bukkit.command.EndPortalCommandHandler;
import me.qiooip.lazarus.modules.endportal.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.endportal.support.FakeEndPortalMessages;
import me.qiooip.lazarus.modules.endportal.support.FakeEndPortalSelections;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class EndPortalModuleTest {

    private FakeEndPortalMessages messages;
    private FakeEndPortalSelections selections;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.messages = new FakeEndPortalMessages();
        this.selections = new FakeEndPortalSelections();
        this.commands = new FakeCommandRegistrar();
    }

    private EndPortalModule newModule() {
        return new EndPortalModule(this.messages, this.selections, this.commands);
    }

    @Test
    void startRegistersEndPortalCommandAndApiDelegatesToService() {
        EndPortalModule module = this.newModule();
        assertEquals("endportal", module.name());
        module.start();
        assertEquals(1, this.commands.registrations.size());
        FakeCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("endportal", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof EndPortalCommandHandler);
        Player player = mock(Player.class);
        module.startSelection(player);
        assertEquals(1, this.selections.toggleCount);
        assertSame(player, this.selections.toggledPlayers.get(0));
        assertNotNull(this.selections.lastCheck);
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
        core.stop("endportal");
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresEndPortalBetweenSpawnTeleportAndHandlerManagerAndRemovesLegacyClasses()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int spawn = names.indexOf("spawnTeleportModule");
        int endPortal = names.indexOf("endPortalModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(spawn >= 0);
        assertTrue(endPortal > spawn);
        assertTrue(handlerManager > endPortal);
        assertEquals(EndPortalModule.class,
            Lazarus.class.getDeclaredField("endPortalModule").getType());
        assertThrows(NoSuchFieldException.class,
            () -> Lazarus.class.getDeclaredField("endPortalHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.portal.EndPortalHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.EndPortalCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.endportal.EndPortalModule",
            false, Lazarus.class.getClassLoader()));
        assertEquals(EndPortalApi.class, EndPortalApi.class);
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
