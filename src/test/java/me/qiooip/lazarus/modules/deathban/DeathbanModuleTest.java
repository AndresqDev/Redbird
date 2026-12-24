package me.qiooip.lazarus.modules.deathban;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.deathban.bukkit.command.DeathbanCommand;
import me.qiooip.lazarus.modules.deathban.bukkit.command.LivesCommand;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanLives;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanMessages;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanRepository;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanServer;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanSettings;
import me.qiooip.lazarus.modules.deathban.support.MutableClock;
import me.qiooip.lazarus.modules.deathban.support.RecordingCommandRegistrar;
import me.qiooip.lazarus.modules.deathban.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.deathban.support.TestDeathbanPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class DeathbanModuleTest {

    private FakeDeathbanRepository repository;
    private FakeDeathbanSettings settings;
    private FakeDeathbanMessages messages;
    private FakeDeathbanLives lives;
    private FakeDeathbanServer server;
    private RecordingListenerRegistrar listeners;
    private RecordingCommandRegistrar commands;
    private MutableClock clock;

    @BeforeEach
    void setUp() {
        this.repository = new FakeDeathbanRepository();
        this.settings = new FakeDeathbanSettings();
        this.messages = new FakeDeathbanMessages();
        this.lives = new FakeDeathbanLives();
        this.server = new FakeDeathbanServer();
        this.listeners = new RecordingListenerRegistrar();
        this.commands = new RecordingCommandRegistrar();
        this.clock = MutableClock.fixed(1_000_000L);
    }

    private DeathbanModule newModule() {
        return new DeathbanModule(this.repository, this.settings, this.messages, this.lives, this.server,
            this.listeners, this.commands, this.clock);
    }

    private Deathban ban(long bannedUntil, String reason) {
        Deathban deathban = new Deathban();
        deathban.setBannedUntil(bannedUntil);
        deathban.setReason(reason);
        deathban.setLocation("world:1,2,3");
        return deathban;
    }

    @Test
    void nameIsDeathban() {
        assertEquals("deathban", this.newModule().name());
    }

    @Test
    void startLoadsRegistersListenerAndCommandsAndDelegatesApi() {
        UUID id = UUID.randomUUID();
        this.repository.loaded.put(id, this.ban(1_500_000L, "reason"));
        DeathbanModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.listeners.registered.size());
        assertEquals(2, this.commands.registrations.size());
        assertEquals("deathban", this.commands.registrations.get(0).name);
        assertTrue(this.commands.registrations.get(0).aliases.isEmpty());
        assertEquals(DeathbanCommand.class, this.commands.registrations.get(0).handler.getClass());
        assertEquals("lives", this.commands.registrations.get(1).name);
        assertTrue(this.commands.registrations.get(1).aliases.isEmpty());
        assertEquals(LivesCommand.class, this.commands.registrations.get(1).handler.getClass());
        assertTrue(module.isDeathBanned(id));
        assertNotNull(module.getDeathban(id));
        assertEquals(180 * 60 * 1000, module.getBanTime(new TestDeathbanPlayer("Player").asPlayer()));

        module.revivePlayer(id);
        assertFalse(module.isDeathBanned(id));
        this.lives.set(id, 4);
        this.server.runAllAsync();
        assertEquals(1, this.repository.saved.size());
        TestDeathbanPlayer player = new TestDeathbanPlayer("Player");
        assertEquals(0, module.getLives(player.asPlayer()));
        this.lives.set(player.getUniqueId(), 3);
        assertEquals(3, module.getLives(player.asPlayer()));
        module.deleteAllDeathbans(false);
        this.server.runAllAsync();
        assertEquals(2, this.repository.saved.size());
        this.repository.saved.clear();

        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertNull(module.getDeathban(id));

        module.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregisterTwice() {
        DeathbanModule module = this.newModule();

        module.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutListenerCommandsOrSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        DeathbanModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void listenerRegistrationFailureRollsBackWithoutCommandsOrSave() {
        this.listeners.failOnRegisterCall = 0;
        DeathbanModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackServicesAndRegistersBothCommands() {
        this.commands.failOnName = "lives";
        DeathbanModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(2, this.commands.registrations.size());
        assertEquals("deathban", this.commands.registrations.get(0).name);
        assertEquals("lives", this.commands.registrations.get(1).name);
    }

    @Test
    void namedCoreStopStopsOnlyDeathbanModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        DeathbanModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("deathban");

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDeathbanApiAndModuleBeforeEconomy() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int deathbanApi = fieldNames.indexOf("deathbanManager");
        int deathbanModule = fieldNames.indexOf("deathbanModule");
        int economy = fieldNames.indexOf("economyModule");

        assertTrue(deathbanApi >= 0);
        assertTrue(deathbanModule > deathbanApi);
        assertTrue(economy > deathbanModule);
        assertEquals(DeathbanApi.class, Lazarus.class.getDeclaredField("deathbanManager").getType());
        assertEquals(DeathbanModule.class, Lazarus.class.getDeclaredField("deathbanModule").getType());
        assertEquals(DeathbanApi.class, Lazarus.class.getMethod("getDeathbanManager").getReturnType());
        assertEquals(DeathbanModule.class, Lazarus.class.getMethod("getDeathbanModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.deathban.DeathbanManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.DeathbanCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.staff.LivesCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.deathban.Deathban"));
        assertNotNull(Class.forName("me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent"));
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
