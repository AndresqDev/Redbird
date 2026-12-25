package me.qiooip.lazarus.modules.spawnteleport;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportApi;
import me.qiooip.lazarus.modules.spawnteleport.bukkit.SpawnTeleportService;
import me.qiooip.lazarus.modules.spawnteleport.bukkit.command.SpawnCommandHandler;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportMessages;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportProfiles;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportSettings;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportTimers;
import org.bukkit.Location;
import org.bukkit.World;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SpawnTeleportModuleTest {

    private FakeSpawnTeleportSettings settings;
    private FakeSpawnTeleportProfiles profiles;
    private FakeSpawnTeleportTimers timers;
    private FakeSpawnTeleportMessages messages;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSpawnTeleportSettings();
        this.profiles = new FakeSpawnTeleportProfiles();
        this.timers = new FakeSpawnTeleportTimers();
        this.messages = new FakeSpawnTeleportMessages();
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private SpawnTeleportModule newModule() {
        return new SpawnTeleportModule(this.settings, this.profiles, this.timers, this.messages,
            this.listeners, this.commands);
    }

    @Test
    void startRegistersListenerAndSpawnCommandAndStopUnregistersListener() {
        SpawnTeleportModule module = this.newModule();
        assertEquals("spawnteleport", module.name());
        module.start();
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof SpawnTeleportService);
        assertEquals(1, this.commands.registrations.size());
        FakeCommandRegistrar.Registration registration = this.commands.registrations.get(0);
        assertEquals("spawn", registration.name);
        assertTrue(registration.aliases.isEmpty());
        assertTrue(registration.handler instanceof SpawnCommandHandler);
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void apiDelegatesToServiceForCreditsAndKitmapTeleports() {
        SpawnTeleportModule module = this.newModule();
        module.start();
        Player player = mock(Player.class);
        doAnswer(invocation -> null).when(player).sendMessage(anyString());
        this.profiles.setCredits(player, 0);
        module.startSpawnCreditsTeleport(player);
        verify(player).sendMessage("PSPAWN_CREDITS_NOT_ENOUGH_CREDITS");

        this.settings.spawns.put(World.Environment.NORMAL,
            new Location(mock(World.class), 1, 64, 1));
        this.settings.kitmapDelay = 4;
        module.startKitmapSpawnTeleport(player);
        assertEquals(1, this.timers.activations.size());
        assertEquals(4, this.timers.activations.get(0).delay);
    }

    @Test
    void namedCoreStopStopsOnlySpawnTeleportModule() {
        List<String> stops = new ArrayList<>();
        SpawnTeleportModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(module);
        core.register(new TraceModule("schedule", stops));
        core.start();
        core.stop("spawnteleport");
        assertEquals(1, this.listeners.unregistered.size());
        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresSpawnTeleportBetweenCombatTagAndHandlerManagerAndRemovesLegacyClasses()
        throws Exception {
        List<String> names = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            names.add(field.getName());
        }
        int combatTag = names.indexOf("combatTagModule");
        int spawnTeleport = names.indexOf("spawnTeleportModule");
        int handlerManager = names.indexOf("handlerManager");
        assertTrue(combatTag >= 0);
        assertTrue(spawnTeleport > combatTag);
        assertTrue(handlerManager > spawnTeleport);
        assertEquals(SpawnTeleportModule.class,
            Lazarus.class.getDeclaredField("spawnTeleportModule").getType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.SpawnTeleportHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.SpawnCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.spawnteleport.SpawnTeleportModule",
            false, Lazarus.class.getClassLoader()));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportApi",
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
