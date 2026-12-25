package me.qiooip.lazarus.modules.dragon;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.api.DragonApi;
import me.qiooip.lazarus.modules.dragon.bukkit.DragonService;
import me.qiooip.lazarus.modules.dragon.bukkit.command.DragonCommandExecutor;
import me.qiooip.lazarus.modules.dragon.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonFactory;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonFormatter;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonMessages;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonPlayers;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonSettings;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonSpawnStorage;
import me.qiooip.lazarus.modules.dragon.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.dragon.support.TestConsoleSender;
import me.qiooip.lazarus.modules.dragon.support.TestDragonPlayer;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DragonModuleTest {

    private FakeDragonSettings settings;
    private FakeDragonMessages messages;
    private FakeDragonBroadcasts broadcasts;
    private FakeDragonFormatter formatter;
    private FakeDragonFactory factory;
    private FakeDragonSpawnStorage storage;
    private FakeDragonPlayers players;
    private LootApi lootApi;
    private FakeListenerRegistrar listeners;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDragonSettings();
        this.messages = new FakeDragonMessages();
        this.broadcasts = new FakeDragonBroadcasts();
        this.formatter = new FakeDragonFormatter();
        this.factory = new FakeDragonFactory();
        this.storage = new FakeDragonSpawnStorage();
        this.players = new FakeDragonPlayers();
        this.lootApi = mock(LootApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.commands = new FakeCommandRegistrar();
    }

    private DragonModule newModule() {
        return new DragonModule(this.settings, this.messages, this.broadcasts, this.formatter, this.factory,
            this.storage, this.players, () -> this.lootApi, this.listeners, this.commands);
    }

    @Test
    void nameIsDragon() {
        assertEquals("dragon", this.newModule().name());
    }

    @Test
    void startLoadsRegistersListenerAndCommandAndDelegatesApiThenStopStopsDragonAndUnregisters() {
        Location spawn = new Location(null, 10.5D, 64.0D, 20.5D);
        this.storage.loaded = spawn;
        EnderDragon dragon = mock(EnderDragon.class);
        Entity entity = mock(Entity.class);
        when(dragon.getDragonBukkitEntity()).thenReturn(entity);
        when(dragon.getDragonHealth()).thenReturn(9.8F);
        when(dragon.getDragonMaxHealth()).thenReturn(600.2F);
        this.factory.spawned = dragon;
        LootData loot = mock(LootData.class);
        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(loot);
        DragonModule module = this.newModule();

        module.start();

        assertEquals(1, this.storage.loadCalls);
        assertEquals(1, this.factory.registerCalls);
        assertSame(spawn, module.getSpawnLocation());
        assertFalse(module.isActive());
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof DragonService);
        assertEquals(1, this.commands.registrations.size());
        assertEquals("enderdragon", this.commands.registrations.get(0).name);
        assertEquals(Collections.singletonList("dragon"), this.commands.registrations.get(0).aliases);
        assertEquals(DragonCommandExecutor.class, this.commands.registrations.get(0).handler.getClass());

        module.startEnderDragon(new TestConsoleSender());
        assertTrue(module.isActive());
        assertEquals("9/600", module.getScoreboardEntry());

        module.changeDragonHealth(700);
        verify(dragon).setDragonMaxHealth(700.0F);
        verify(dragon).setDragonHealth(700.0F);

        TestDragonPlayer player = new TestDragonPlayer("Player")
            .location(new Location(null, 1.5D, 2.5D, 3.5D));
        module.teleportToDragon(player.asPlayer());
        assertEquals(Collections.singletonList(entity), player.teleportedEntities());

        module.setSpawnLocation(player.asPlayer());
        assertEquals(1, this.storage.saveCalls);
        assertEquals(1, module.getSpawnLocation().getBlockX());

        module.stop();

        verify(entity).remove();
        verify(dragon).disable();
        assertFalse(module.isActive());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Collections.singletonList(this.listeners.registered.get(0)),
            this.listeners.unregistered);
        module.stop();
        verify(entity, times(1)).remove();
        verify(dragon, times(1)).disable();
        assertEquals(1, this.listeners.unregistered.size());

        TestConsoleSender afterStop = new TestConsoleSender("lazarus.enderdragon.admin");
        assertEquals(Collections.emptyList(), ((DragonCommandExecutor) this.commands.registrations.get(0).handler)
            .tabComplete(afterStop, "enderdragon", new String[]{""}));
    }

    @Test
    void handleDragonDeathDelegatesToService() {
        this.storage.loaded = new Location(null, 10.5D, 64.0D, 20.5D);
        EnderDragon dragon = mock(EnderDragon.class);
        Entity entity = mock(Entity.class);
        when(dragon.getDragonBukkitEntity()).thenReturn(entity);
        this.factory.spawned = dragon;
        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(mock(LootData.class));
        this.messages.endedLines = Collections.emptyList();
        DragonModule module = this.newModule();
        module.start();
        module.startEnderDragon(new TestConsoleSender());

        module.handleDragonDeath(Collections.emptyMap(), mock(LootData.class));

        verify(dragon).disable();
        verify(entity, never()).remove();
        assertFalse(module.isActive());
        module.stop();
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnregisterTwice() {
        DragonModule module = this.newModule();

        module.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        this.storage.loaded = new Location(null, 10.5D, 64.0D, 20.5D);
        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutCommandOrListener() {
        this.storage.loadFailure = new IllegalStateException("load failed");
        DragonModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.factory.registerCalls);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void factoryRegistrationFailureRollsBackWithoutListenerOrCommand() {
        this.factory.registerFailure = new IllegalStateException("register failed");
        DragonModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.factory.registerCalls);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void listenerFailureRollsBackWithoutCommandsOrUnregister() {
        this.listeners.failOnRegisterCall = 0;
        DragonModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "enderdragon";
        DragonModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.commands.registrations.size());
        assertEquals("enderdragon", this.commands.registrations.get(0).name);
    }

    @Test
    void namedCoreStopStopsOnlyDragonModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        DragonModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("dragon");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresDragonApiAndModuleBetweenConquestAndDtcAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int conquestModule = fieldNames.indexOf("conquestModule");
        int dragonApi = fieldNames.indexOf("enderDragonManager");
        int dragonModule = fieldNames.indexOf("dragonModule");
        int dtcManager = fieldNames.indexOf("dtcManager");

        assertTrue(conquestModule >= 0);
        assertTrue(dragonApi > conquestModule);
        assertTrue(dragonModule > dragonApi);
        assertTrue(dtcManager > dragonModule);
        assertFalse(fieldNames.contains("enderDragonCommandExecutor"));
        assertEquals(DragonApi.class, Lazarus.class.getDeclaredField("enderDragonManager").getType());
        assertEquals(DragonModule.class, Lazarus.class.getDeclaredField("dragonModule").getType());
        assertEquals(DragonApi.class, Lazarus.class.getMethod("getEnderDragonManager").getReturnType());
        assertEquals(DragonModule.class, Lazarus.class.getMethod("getDragonModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dragon.EnderDragonManager"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dragon.commands.EnderDragonCommandExecutor"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.games.dragon.commands.EnderDragonInfoCommand"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.dragon.EnderDragon"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.dragon.nms.EnderDragon_1_7"));
        assertNotNull(Class.forName("me.qiooip.lazarus.games.dragon.nms.EnderDragon_1_8"));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.dragon.api.DragonApi"));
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
