package me.qiooip.lazarus.modules.factions;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.core.Module;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.support.FactionsFacadeBinder;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsClaims;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsLog;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsMessages;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsScoreboards;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsServer;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsSettings;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsStorage;
import me.qiooip.lazarus.modules.factions.support.FakeFactionsTimers;
import me.qiooip.lazarus.modules.factions.support.RecordingFactionsListenerRegistrar;
import me.qiooip.lazarus.modules.factions.support.RecordingFactionsListeners;
import me.qiooip.lazarus.modules.factions.support.RecordingFactionsScheduler;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.modules.factions.support.TestPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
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

class FactionsModuleTest {

    private TestBukkitServer bukkit;
    private FactionsManager previousFacade;
    private FakeFactionsStorage storage;
    private FakeFactionsSettings settings;
    private FakeFactionsMessages messages;
    private RecordingFactionsScheduler scheduler;
    private FakeFactionsServer server;
    private FakeFactionsTimers timers;
    private FakeFactionsClaims claims;
    private FakeFactionsScoreboards scoreboards;
    private FakeFactionsLog log;
    private RecordingFactionsListenerRegistrar listeners;
    private RecordingFactionsListeners legacyListeners;

    @BeforeEach
    void setUp() {
        this.bukkit = TestBukkitServer.install();
        this.previousFacade = FactionsFacadeBinder.previous();
        this.storage = new FakeFactionsStorage();
        this.settings = new FakeFactionsSettings();
        this.messages = new FakeFactionsMessages();
        this.scheduler = new RecordingFactionsScheduler();
        this.server = new FakeFactionsServer();
        this.timers = new FakeFactionsTimers();
        this.claims = new FakeFactionsClaims();
        this.scoreboards = new FakeFactionsScoreboards();
        this.log = new FakeFactionsLog();
        this.listeners = new RecordingFactionsListenerRegistrar();
        this.legacyListeners = new RecordingFactionsListeners();
    }

    @AfterEach
    void tearDown() {
        FactionsFacadeBinder.restore(this.previousFacade);
        this.bukkit.close();
    }

    private FactionsModule newModule() {
        return new FactionsModule(this.storage, this.settings, this.messages, this.scheduler, this.server,
            this.timers, this.claims, this.scoreboards, this.log, this.listeners, this.legacyListeners);
    }

    @Test
    void nameIsFactionsAndStartStopManageListenersAndAutosave() {
        FactionsModule module = this.newModule();
        assertEquals("factions", module.name());

        module.start();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.legacyListeners.registered.size());
        assertEquals(1, this.scheduler.timers.size());
        assertEquals(9, module.getFactions().size());

        module.stop();
        module.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.legacyListeners.unregisterCalls);
        assertTrue(this.scheduler.timers.get(0).task.cancelled);
        assertTrue(module.getFactions().isEmpty());
        assertTrue(this.storage.savedFactions.size() == 1);
    }

    @Test
    void startFailureRollsBackThroughCoreWithoutListenerOrSave() {
        this.storage.loadPlayersFailure = new IllegalStateException("players failed");
        FactionsModule module = this.newModule();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.storage.savedFactions.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.legacyListeners.registered.isEmpty());
        assertTrue(this.scheduler.timers.isEmpty());
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void namedCoreStopStopsOnlyFactionsModule() {
        List<String> stops = new ArrayList<>();
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(new TraceModule("profiles", stops));
        core.register(this.newModule());
        core.register(new TraceModule("schedule", stops));
        core.start();

        core.stop("factions");

        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.legacyListeners.unregisterCalls);
        assertEquals(Arrays.asList("start:profiles", "start:schedule"), stops);

        core.stop("schedule");
        core.stop();
        assertEquals(Arrays.asList("start:profiles", "start:schedule", "stop:schedule", "stop:profiles"), stops);
    }

    @Test
    void moduleDelegatesAllApiOperations() {
        FactionsModule module = this.newModule();
        module.start();
        TestPlayer leader = new TestPlayer("Leader");
        this.server.offlinePlayers.put(leader.getName(), leader.asPlayer());
        this.bukkit.registerOnline(leader);

        assertTrue(module.createPlayerFaction("Team", leader.asPlayer()));
        PlayerFaction team = module.getPlayerFaction(leader.asPlayer());
        assertSame(team, module.getFactionByName("team"));
        assertSame(team, module.getPlayerFactionByName("Team"));
        assertSame(team, module.getPlayerFactionByUuid(team.getId()));
        assertSame(team, module.getPlayerFaction(leader.getUniqueId()));
        assertSame(team, module.getPlayerFaction("Leader"));
        assertSame(team, module.getAnyFaction("Team"));
        assertSame(team, module.searchForFaction("Team"));
        assertTrue(module.isNameTaken("team"));
        assertTrue(module.getFactionNames().containsKey("Team"));
        assertTrue(module.getPlayers().containsKey(leader.getUniqueId()));
        assertTrue(module.getChatSpy().isEmpty());
        assertTrue(module.getStuckInit().isEmpty());
        module.setStuckInitialLocation(leader.asPlayer(), leader.getLocation());
        assertTrue(module.getStuckInit().containsKey(leader.getUniqueId()));
        assertFalse(module.hasExceededStuckLimit(leader.asPlayer()));
        module.removeStuckInitialLocation(leader.asPlayer());
        module.toggleChatSpy(leader.asPlayer());
        assertTrue(module.getChatSpy().contains(leader.getUniqueId()));
        module.toggleChatSpy(leader.asPlayer());
        module.checkHomeTeleports(team, "msg");
        module.setAllRaidable(false);

        team.setAutoRevive(true);
        team.setLives(1);
        FactionPlayer fplayer = team.getMember(leader.getUniqueId());
        assertTrue(module.handlePlayerDeathban(leader.asPlayer()));
        assertEquals(0, team.getLives());
        this.bukkit.beforeDispatch = event -> {
            if(event instanceof me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent) {
                ((me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent) event).setCancelled(true);
            }
        };
        TestPlayer other = new TestPlayer("Other");
        assertFalse(module.joinFaction(other.asPlayer(), team));
        this.bukkit.beforeDispatch = null;
        assertTrue(module.joinFaction(other.asPlayer(), team));
        assertTrue(module.leaveFaction(other.asPlayer(), team));
        assertTrue(module.joinFaction(other.asPlayer(), team));
        assertTrue(module.kickPlayer(other.asPlayer(), team));
        assertNotNull(fplayer);

        PlayerFaction beta = new PlayerFaction("Beta");
        beta.setId(UUID.randomUUID());
        beta.setAllies(new ArrayList<>());
        assertTrue(module.acceptAllyRequest(team, beta));
        assertTrue(module.removeAllyRelation(team, beta));

        module.saveFactions(true, false);
        module.savePlayers(true);
        assertFalse(this.storage.savedFactions.isEmpty());
        assertFalse(this.storage.savedPlayers.isEmpty());

        module.resetPlayerFactionPoints();
        module.setAllRaidable(true);
        assertTrue(module.disbandFaction(beta.getId(), mock(CommandSender.class)));

        CommandSender console = mock(CommandSender.class);
        module.removeKothFactionsWithoutKoths(Arrays.asList("Missing"));
        assertNotNull(module.createSystemFaction("System", me.qiooip.lazarus.factions.type.SystemType.DEFAULT, console));
        module.saveFactions(false, false);
    }

    @Test
    void moduleDeleteAllAndDisbandAndDeathbanDelegation() {
        FactionsModule module = this.newModule();
        module.start();
        TestPlayer leader = new TestPlayer("Leader");
        this.bukkit.registerOnline(leader);
        assertTrue(module.createPlayerFaction("Team", leader.asPlayer()));
        PlayerFaction team = module.getPlayerFaction(leader.asPlayer());

        assertFalse(module.handlePlayerDeathban(leader.asPlayer()));
        team.setAutoRevive(true);
        team.setLives(2);
        assertTrue(module.handlePlayerDeathban(leader.asPlayer()));
        assertEquals(1, team.getLives());

        module.deleteAllPlayerFactions();
        assertEquals(1, this.storage.deletePlayersCalls);
        assertEquals(1, this.storage.deleteFactionsCalls);
        assertNull(module.getFactionByName("Team"));
        assertTrue(module.getPlayers().isEmpty());
    }

    @Test
    void facadeAttachDelegatesAndDisableStopsModule() {
        FactionsModule module = this.newModule();
        module.start();
        FactionsManager manager = FactionsFacadeBinder.attach(module);

        assertSame(manager, FactionsManager.getInstance());
        assertSame(module.getFactions(), manager.getFactions());
        assertSame(module.getFactionNames(), manager.getFactionNames());
        assertSame(module.getPlayers(), manager.getPlayers());
        assertSame(module.getChatSpy(), manager.getChatSpy());
        assertSame(module.getStuckInit(), manager.getStuckInit());
        TestPlayer leader = new TestPlayer("Leader");
        this.bukkit.registerOnline(leader);
        assertTrue(manager.createPlayerFaction("FacadeTeam", leader.asPlayer()));
        assertSame(module.getPlayerFaction(leader.asPlayer()), manager.getPlayerFaction(leader.asPlayer()));
        assertTrue(manager.isNameTaken("FacadeTeam"));
        TestPlayer other = new TestPlayer("Other");
        assertTrue(manager.joinFaction(other.asPlayer(), manager.getPlayerFaction(leader.asPlayer())));
        assertTrue(manager.leaveFaction(other.asPlayer(), manager.getPlayerFaction(leader.asPlayer())));
        assertTrue(manager.joinFaction(other.asPlayer(), manager.getPlayerFaction(leader.asPlayer())));
        assertTrue(manager.kickPlayer(other.asPlayer(), manager.getPlayerFaction(leader.asPlayer())));
        manager.saveFactions(true, false);
        manager.savePlayers(true);
        manager.toggleChatSpy(leader.asPlayer());
        manager.toggleChatSpy(leader.asPlayer());
        manager.checkHomeTeleports(manager.getPlayerFaction(leader.asPlayer()), "msg");
        manager.setAllRaidable(false);
        manager.resetPlayerFactionPoints();
        manager.setStuckInitialLocation(leader.asPlayer(), leader.getLocation());
        assertFalse(manager.hasExceededStuckLimit(leader.asPlayer()));
        manager.removeStuckInitialLocation(leader.asPlayer());

        manager.disable();

        assertTrue(module.getFactions().isEmpty());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.legacyListeners.unregisterCalls);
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
