package me.qiooip.lazarus.modules.combatlogger;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.combatlogger.api.CombatLoggerApi;
import me.qiooip.lazarus.modules.combatlogger.bukkit.CombatLoggerService;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerEvents;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerHandle;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerMetadata;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggerProtections;
import me.qiooip.lazarus.modules.combatlogger.support.FakeCombatLoggers;
import me.qiooip.lazarus.modules.combatlogger.support.FakeListenerRegistrar;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CombatLoggerModuleTest {

    private FakeCombatLoggers loggers;
    private FakeCombatLoggerEvents events;
    private FakeCombatLoggerProtections protections;
    private FakeCombatLoggerMetadata metadata;
    private FakeListenerRegistrar listeners;

    @BeforeEach
    void setUp() {
        this.loggers = new FakeCombatLoggers();
        this.events = new FakeCombatLoggerEvents();
        this.protections = new FakeCombatLoggerProtections();
        this.metadata = new FakeCombatLoggerMetadata();
        this.listeners = new FakeListenerRegistrar();
    }

    private CombatLoggerModule newModule() {
        return new CombatLoggerModule(this.loggers, this.events, this.protections,
            this.metadata, this.listeners);
    }

    private Player newPlayer(UUID uuid) {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(uuid);
        when(player.getHealth()).thenReturn(20.0D);
        when(player.hasPermission("lazarus.combatlogger.bypass")).thenReturn(false);
        when(player.getWorld()).thenReturn(mock(World.class));
        return player;
    }

    @Test
    void startRegistersTypeAndListenerAndStopRemovesStoredLoggersAndUnregisters() {
        CombatLoggerModule module = this.newModule();
        assertEquals("combatlogger", module.name());
        module.start();
        assertEquals(1, this.loggers.registerCalls);
        assertEquals(1, this.listeners.registered.size());
        CombatLoggerService service = (CombatLoggerService) this.listeners.registered.get(0);

        UUID uuid = UUID.randomUUID();
        Player player = this.newPlayer(uuid);
        FakeCombatLoggerHandle handle = new FakeCombatLoggerHandle();
        this.loggers.nextHandle = handle;
        service.onPlayerQuit(new PlayerQuitEvent(player, "quit"));
        assertEquals(1, this.loggers.spawns.size());

        module.stop();

        assertEquals(1, handle.removeCalls);
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(service, this.listeners.unregistered.get(0));
        assertNull(module.removeCombatLogger(uuid));

        module.start();
        assertEquals(2, this.loggers.registerCalls);
        assertEquals(2, this.listeners.registered.size());
        module.stop();
        assertEquals(2, this.listeners.unregistered.size());
    }

    @Test
    void apiSetKickAllAndRemoveCombatLoggerDelegateThroughService() {
        CombatLoggerModule module = this.newModule();
        module.start();
        CombatLoggerService service = (CombatLoggerService) this.listeners.registered.get(0);
        UUID uuid = UUID.randomUUID();
        Player player = this.newPlayer(uuid);
        FakeCombatLoggerHandle handle = new FakeCombatLoggerHandle();
        this.loggers.nextHandle = handle;
        service.onPlayerQuit(new PlayerQuitEvent(player, "quit"));
        assertSame(handle, module.removeCombatLogger(uuid));
        assertNull(module.removeCombatLogger(uuid));

        module.setKickAll(true);
        Player kicked = this.newPlayer(UUID.randomUUID());
        service.onPlayerQuit(new PlayerQuitEvent(kicked, "quit"));
        assertEquals(1, this.loggers.spawns.size());

        module.setKickAll(false);
        Player next = this.newPlayer(UUID.randomUUID());
        this.loggers.nextHandle = new FakeCombatLoggerHandle();
        service.onPlayerQuit(new PlayerQuitEvent(next, "quit"));
        assertEquals(2, this.loggers.spawns.size());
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
        core.stop("combatlogger");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void bootstrapDeclaresCombatLoggerBeforeHandlerManagerAndRemovesLegacyHandler() throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int minecart = names.indexOf("minecartElevatorModule");
        int combatLogger = names.indexOf("combatLoggerModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(minecart >= 0);
        assertTrue(combatLogger > minecart);
        assertTrue(handlerManager > combatLogger);
        assertEquals(CombatLoggerModule.class,
            Lazarus.class.getDeclaredField("combatLoggerModule").getType());
        assertEquals(CombatLoggerApi.class,
            Lazarus.class.getDeclaredField("combatLoggerHandler").getType());
        assertEquals(CombatLoggerApi.class,
            Lazarus.class.getMethod("getCombatLoggerHandler").getReturnType());
        assertNotNull(Lazarus.class.getMethod("getCombatLoggerHandler"));
        assertThrows(ClassNotFoundException.class, () -> Class.forName(
            "me.qiooip.lazarus.handlers.logger.CombatLoggerHandler"));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.logger.CombatLogger",
            false, Lazarus.class.getClassLoader()));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.logger.CombatLoggerType",
            false, Lazarus.class.getClassLoader()));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.combatlogger.CombatLoggerModule",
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
