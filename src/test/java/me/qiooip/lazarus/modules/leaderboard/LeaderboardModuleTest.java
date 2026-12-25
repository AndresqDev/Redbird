package me.qiooip.lazarus.modules.leaderboard;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.modules.leaderboard.bukkit.LeaderboardService;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.LeaderboardCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopBalanceCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopDeathsCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopKillstreakCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.bukkit.command.TopKillsCommandHandler;
import me.qiooip.lazarus.modules.leaderboard.support.FakeCommandRegistrar;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardEvents;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardFactions;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardLog;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardRepository;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardSettings;
import me.qiooip.lazarus.modules.leaderboard.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.leaderboard.support.TestConsoleSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LeaderboardModuleTest {

    private FakeLeaderboardRepository repository;
    private FakeLeaderboardSettings settings;
    private FakeLeaderboardMessages messages;
    private FakeLeaderboardEvents events;
    private FakeLeaderboardFactions factions;
    private FakeLeaderboardLog log;
    private FakeCommandRegistrar commands;

    @BeforeEach
    void setUp() {
        this.repository = new FakeLeaderboardRepository();
        this.settings = new FakeLeaderboardSettings();
        this.messages = new FakeLeaderboardMessages();
        this.events = new FakeLeaderboardEvents();
        this.factions = new FakeLeaderboardFactions();
        this.log = new FakeLeaderboardLog();
        this.commands = new FakeCommandRegistrar();
    }

    private LeaderboardModule newModule() {
        return new LeaderboardModule(this.repository, this.settings, this.messages, this.events, this.factions,
            this.log, this.commands);
    }

    private static UUID id(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void nameIsLeaderboard() {
        assertEquals("leaderboard", this.newModule().name());
    }

    @Test
    void startLoadsBindsRegistersFiveCommandsAndDelegatesApi() {
        LeaderboardModule module = this.newModule();

        module.start();

        assertEquals(1, this.repository.loadCalls);
        assertSame(this.repository.players, module.getPlayerCacheHolder());
        assertSame(this.repository.factions, module.getFactionCacheHolder());
        assertEquals(1, this.events.bindCalls);
        assertEquals(5, this.commands.registrations.size());
        assertEquals("leaderboard", this.commands.registrations.get(0).name);
        assertEquals(Collections.singletonList("lb"), this.commands.registrations.get(0).aliases);
        assertEquals(LeaderboardCommandHandler.class, this.commands.registrations.get(0).handler.getClass());
        assertEquals("topbalance", this.commands.registrations.get(1).name);
        assertEquals(Collections.emptyList(), this.commands.registrations.get(1).aliases);
        assertEquals(TopBalanceCommandHandler.class, this.commands.registrations.get(1).handler.getClass());
        assertEquals("topdeaths", this.commands.registrations.get(2).name);
        assertEquals(TopDeathsCommandHandler.class, this.commands.registrations.get(2).handler.getClass());
        assertEquals("topkills", this.commands.registrations.get(3).name);
        assertEquals(TopKillsCommandHandler.class, this.commands.registrations.get(3).handler.getClass());
        assertEquals("topkillstreak", this.commands.registrations.get(4).name);
        assertEquals(Collections.singletonList("topkillstreaks"),
            this.commands.registrations.get(4).aliases);
        assertEquals(TopKillstreakCommandHandler.class, this.commands.registrations.get(4).handler.getClass());

        this.repository.players.getTopKills().add(new UuidCacheEntry<>(id("Alice"), "Alice", 10, 1L));
        TestConsoleSender sender = new TestConsoleSender();
        module.sendPlayerLeaderboard(sender, PlayerBoardType.KILLS);
        assertEquals(Arrays.asList("HEADER", "TITLE_KILLS", "LINE_KILLS 1 Alice 10", "FOOTER"),
            sender.getMessages());

        LeaderboardType legacyType = mock(LeaderboardType.class);
        when(legacyType.getLeaderboard()).thenReturn(new ConcurrentSkipListSet<>());
        module.updateCacheValue(legacyType, id("Bob"), "Bob", 5);
        assertTrue(this.events.legacyUpdates.isEmpty());

        this.repository.factions.getTopKills().add(new UuidCacheEntry<>(id("Faction"), "Faction", 4, 1L));
        this.factions.playerFactions = Collections.singletonList(
            new LeaderboardFactionSnapshot(id("Other"), "Other", 8, 0, 0, 0));
        module.removeFactionOnDisband(id("Missing"));
        assertTrue(this.events.factionUpdates.isEmpty());

        module.deleteAllLeaderboards();
        assertTrue(this.repository.players.getTopKills().isEmpty());
        assertTrue(this.repository.factions.getTopKills().isEmpty());
        assertEquals(Collections.singletonList("- &cDeleted all leaderboards."), this.log.messages);

        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(this.repository.players, this.repository.savedPlayers);
        assertSame(this.repository.factions, this.repository.savedFactions);
        assertEquals(1, this.events.unbindCalls);
        module.stop();
        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSaveOrUnbind() {
        LeaderboardModule module = this.newModule();

        module.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.unbindCalls);
        assertTrue(this.commands.registrations.isEmpty());

        module.start();
        module.stop();
        module.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(5, this.commands.registrations.size());
    }

    @Test
    void loadFailureRollsBackThroughCoreWithoutListenerOrCommands() {
        this.repository.loadFailure = new IllegalStateException("load failed");
        LeaderboardModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertTrue(this.commands.registrations.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void bindFailureRollsBackWithoutSaveOrCommands() {
        this.events.bindFailure = new IllegalStateException("bind failed");
        LeaderboardModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.unbindCalls);
        assertTrue(this.commands.registrations.isEmpty());
    }

    @Test
    void commandRegistrationFailureRollsBackService() {
        this.commands.failOnName = "topbalance";
        LeaderboardModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(2, this.commands.registrations.size());
        assertEquals("topbalance", this.commands.registrations.get(1).name);
    }

    @Test
    void namedCoreStopStopsOnlyLeaderboardModule() {
        List<String> stops = new ArrayList<>();
        TraceModule profiles = new TraceModule("profiles", stops);
        TraceModule schedule = new TraceModule("schedule", stops);
        LeaderboardModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(profiles);
        core.register(module);
        core.register(schedule);

        core.start();
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("leaderboard");

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule"), stops);

        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule",
            "stop:profiles"), stops);
    }

    @Test
    void bootstrapDeclaresLeaderboardApiAndModuleBeforeHologramAndRemovesLegacyClasses() throws Exception {
        List<String> fieldNames = new ArrayList<>();
        for(Field field : Lazarus.class.getDeclaredFields()) {
            fieldNames.add(field.getName());
        }

        int handlerManager = fieldNames.indexOf("handlerManager");
        int leaderboardApi = fieldNames.indexOf("leaderboardHandler");
        int leaderboardModule = fieldNames.indexOf("leaderboardModule");
        int hologramManager = fieldNames.indexOf("hologramManager");

        assertTrue(handlerManager >= 0);
        assertTrue(leaderboardApi > handlerManager);
        assertTrue(leaderboardModule > leaderboardApi);
        assertTrue(hologramManager > leaderboardModule);
        assertEquals(LeaderboardApi.class, Lazarus.class.getDeclaredField("leaderboardHandler").getType());
        assertEquals(LeaderboardModule.class, Lazarus.class.getDeclaredField("leaderboardModule").getType());
        assertEquals(LeaderboardApi.class, Lazarus.class.getMethod("getLeaderboardHandler").getReturnType());
        assertEquals(LeaderboardModule.class, Lazarus.class.getMethod("getLeaderboardModule").getReturnType());
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.handlers.leaderboard.LeaderboardHandler"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.LeaderboardCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.TopBalanceCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.TopDeathsCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.TopKillsCommand"));
        assertThrows(ClassNotFoundException.class,
            () -> Class.forName("me.qiooip.lazarus.commands.TopKillstreaksCommand"));
        ClassLoader loader = Lazarus.class.getClassLoader();
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.type.PlayerLeaderboardType", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.type.FactionLeaderboardType", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.handlers.leaderboard.event.LeaderboardUpdateEvent", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.hologram.type.LeaderboardHologramType", false, loader));
        assertNotNull(Class.forName("me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi", false, loader));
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
