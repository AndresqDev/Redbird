package me.qiooip.lazarus.modules.factions.bukkit;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionRelationChangeEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.factions.type.SystemType;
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
import org.bukkit.event.Event;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class FactionsServiceTest {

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
    private FactionsService service;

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
        this.service = new FactionsService(this.storage, this.settings, this.messages, this.scheduler,
            this.server, this.timers, this.claims, this.scoreboards, this.log, this.listeners, this.legacyListeners);
        FactionsFacadeBinder.attach(this.service);
        this.bukkit.pluginManager().registerEvents(this.service, mock(org.bukkit.plugin.Plugin.class));
    }

    @AfterEach
    void tearDown() {
        FactionsFacadeBinder.restore(this.previousFacade);
        this.bukkit.close();
    }

    private void start() {
        this.service.start();
    }

    private PlayerFaction playerFaction(String name) {
        return new PlayerFaction(name);
    }

    private FactionPlayer member(PlayerFaction faction, UUID uuid, Role role) {
        FactionPlayer factionPlayer = new FactionPlayer(uuid, faction);
        factionPlayer.setRole(role);
        faction.addMember(factionPlayer);
        return factionPlayer;
    }

    private void online(TestPlayer player) {
        this.server.onlinePlayers.put(player.getUniqueId(), player.asPlayer());
        this.server.offlinePlayers.put(player.getName(), player.asPlayer());
        this.bukkit.registerOnline(player);
    }

    @Test
    void startWithEmptyStorageCreatesDefaultsCaseInsensitiveNamesAndSchedulesAutosave() {
        this.settings.autoSaveMinutes = 2;
        this.storage.announceFactionsLoaded = false;
        this.storage.announcePlayersLoaded = false;

        this.start();

        assertEquals(9, this.service.getFactions().size());
        assertTrue(this.service.isNameTaken("spawn"));
        assertTrue(this.service.isNameTaken("NORTHROAD"));
        assertFalse(this.service.isNameTaken("missing"));
        Faction spawn = this.service.getFactionByName("SpAwN");
        assertTrue(spawn instanceof SpawnFaction);
        assertTrue(spawn.isSafezone());
        assertFalse(spawn.isDeathban());
        assertTrue(this.service.getFactionByName("northroad") instanceof RoadFaction);
        assertEquals("§cNorth Road", this.service.getFactionByName("NorthRoad").getDisplayName(null));
        assertNull(this.service.getFactionByName("missing"));
        assertTrue(this.log.messages.isEmpty());
        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));
        assertEquals(1, this.legacyListeners.registered.size());
        assertSame(this.service, this.legacyListeners.registered.get(0));
        assertEquals(1, this.scheduler.timers.size());
        RecordingFactionsScheduler.TimerCall timer = this.scheduler.timers.get(0);
        assertEquals(2400L, timer.delay);
        assertEquals(2400L, timer.period);

        timer.runnable.run();

        assertEquals(1, this.storage.savedFactions.size());
        assertEquals(9, this.storage.savedFactions.get(0).size());
        assertEquals(1, this.storage.savedPlayers.size());
        assertEquals(Arrays.asList(true), this.claims.saveClaimsCalls);
        assertEquals(Arrays.asList("&3===&b=============================================&3===",
            "- &7Saved &a9 &7factions.", "- &7Saved &a0 &7players.",
            "&3===&b=============================================&3==="), this.log.messages);
    }

    @Test
    void startLoadsFactionsPlayersAttachesOnlineCountsRetainsOrphansAndAnnounces() {
        PlayerFaction team = this.playerFaction("Team");
        UUID teamId = UUID.randomUUID();
        team.setId(teamId);
        team.setDtrOnLoad(1.5D);
        SpawnFaction spawn = new SpawnFaction();
        UUID spawnId = UUID.randomUUID();
        spawn.setId(spawnId);
        spawn.setName("Spawn");
        spawn.setSafezone(false);
        spawn.setDeathban(true);
        spawn.setColor("&a");
        RoadFaction road = new RoadFaction("NorthRoad");
        UUID roadId = UUID.randomUUID();
        road.setId(roadId);
        road.setDisplayName(null);
        SystemFaction system = new SystemFaction("Sys");
        UUID systemId = UUID.randomUUID();
        system.setId(systemId);
        system.setColor("&b");
        this.storage.loadedFactions.put(teamId, team);
        this.storage.loadedFactions.put(spawnId, spawn);
        this.storage.loadedFactions.put(roadId, road);
        this.storage.loadedFactions.put(systemId, system);

        TestPlayer online = new TestPlayer("Online");
        TestPlayer offline = new TestPlayer("Offline").online(false);
        TestPlayer orphan = new TestPlayer("Orphan");
        this.online(online);
        this.server.onlinePlayers.remove(offline.getUniqueId());
        FactionPlayer onlineMember = new FactionPlayer(online.getUniqueId(), team);
        onlineMember.setRole(Role.LEADER);
        FactionPlayer offlineMember = new FactionPlayer(offline.getUniqueId(), team);
        offlineMember.setRole(Role.MEMBER);
        FactionPlayer orphanPlayer = new FactionPlayer();
        orphanPlayer.setUuid(orphan.getUniqueId());
        orphanPlayer.setFactionId(UUID.randomUUID());
        orphanPlayer.setRole(Role.MEMBER);
        this.storage.loadedPlayers.put(onlineMember.getUuid(), onlineMember);
        this.storage.loadedPlayers.put(offlineMember.getUuid(), offlineMember);
        this.storage.loadedPlayers.put(orphanPlayer.getUuid(), orphanPlayer);
        this.storage.retainsOrphanPlayers = true;

        this.start();

        assertEquals(Arrays.asList("- &7Loaded &a4 &7factions.", "- &7Loaded &a3 &7players."),
            this.log.messages);
        assertEquals(2, team.getMembers().size());
        assertEquals(1, team.getOnlineMemberCount());
        assertTrue(this.service.getPlayers().containsKey(orphan.getUniqueId()));
        assertTrue(this.service.getFactionByUuid(spawnId) instanceof SpawnFaction);
        assertTrue(spawn.isSafezone());
        assertFalse(spawn.isDeathban());
        assertEquals("§a", spawn.getColor());
        assertEquals("§cNorth Road", road.getDisplayName(null));
        assertEquals("§b", system.getColor());
        assertSame(team, this.service.getPlayerFactionByUuid(teamId));
        assertSame(team, this.service.getPlayerFaction(online.getUniqueId()));
        assertSame(team, this.service.getPlayerFaction(online.asPlayer()));
        assertSame(team, this.service.getPlayerFactionByName("TEAM"));
        assertNull(this.service.getPlayerFactionByName("spawn"));
        assertSame(team, this.service.getFactionByName("team"));
        assertSame(spawn, this.service.getFactionByUuid(spawnId));
        assertNull(this.service.getFactionByUuid(UUID.randomUUID()));
    }

    @Test
    void startDiscardsOrphansWhenStorageDoesNotRetainThemAndAnnouncesEmptyStorage() {
        TestPlayer member = new TestPlayer("Member").online(false);
        PlayerFaction team = this.playerFaction("Team");
        UUID teamId = UUID.randomUUID();
        team.setId(teamId);
        this.storage.loadedFactions.put(teamId, team);
        FactionPlayer valid = new FactionPlayer(member.getUniqueId(), team);
        FactionPlayer orphan = new FactionPlayer();
        orphan.setUuid(UUID.randomUUID());
        orphan.setFactionId(UUID.randomUUID());
        this.storage.loadedPlayers.put(valid.getUuid(), valid);
        this.storage.loadedPlayers.put(orphan.getUuid(), orphan);
        this.storage.retainsOrphanPlayers = false;
        this.storage.announceFactionsLoaded = true;
        this.storage.announcePlayersLoaded = true;

        this.start();

        assertEquals(1, this.service.getPlayers().size());
        assertTrue(this.service.getPlayers().containsKey(member.getUniqueId()));
        assertFalse(this.service.getPlayers().containsKey(orphan.getUuid()));
        assertTrue(this.log.messages.contains("- &7Loaded &a1 &7players."));

        this.service.stop();
        this.storage.loadedFactions.clear();
        this.storage.loadedPlayers.clear();
        this.log.messages.clear();
        this.storage.announceFactionsLoaded = true;
        this.storage.announcePlayersLoaded = true;
        this.service.start();

        assertEquals(Arrays.asList("- &7Loaded &a0 &7factions.", "- &7Loaded &a0 &7players."),
            this.log.messages);
    }

    @Test
    void stopSavesOnDisableStripsColorsClearsStateCancelsTaskAndUnregistersOnce() {
        this.storage.announceFactionsLoaded = false;
        this.storage.announcePlayersLoaded = false;
        this.start();
        TestPlayer spy = new TestPlayer("Spy");
        this.service.getChatSpy().add(spy.getUniqueId());
        this.service.setStuckInitialLocation(spy.asPlayer(), spy.getLocation());
        RecordingFactionsScheduler.FakeTask task = this.scheduler.timers.get(0).task;

        this.service.stop();

        assertEquals(1, this.storage.savedFactions.size());
        Faction savedSpawn = null;
        for(Faction faction : this.storage.savedFactions.get(0).values()) {
            if("Spawn".equals(faction.getName())) {
                savedSpawn = faction;
            }
        }
        assertNotNull(savedSpawn);
        assertEquals("&a", ((SystemFaction) savedSpawn).getColor());
        assertEquals(1, this.storage.savedPlayers.size());
        assertTrue(this.service.getFactionNames().isEmpty());
        assertTrue(this.service.getFactions().isEmpty());
        assertTrue(this.service.getPlayers().isEmpty());
        assertTrue(this.service.getChatSpy().isEmpty());
        assertTrue(this.service.getStuckInit().isEmpty());
        assertTrue(task.cancelled);
        assertEquals(Arrays.asList(this.service), this.listeners.unregistered);
        assertEquals(1, this.legacyListeners.unregisterCalls);
        assertEquals(Arrays.asList("- &7Saved &a9 &7factions.", "- &7Saved &a0 &7players."), this.log.messages);

        this.service.stop();

        assertEquals(1, this.storage.savedFactions.size());
        assertEquals(1, this.storage.savedPlayers.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.legacyListeners.unregisterCalls);
    }

    @Test
    void startAfterStopReloadsStorageAndCreatesNewSaveTask() {
        this.storage.announceFactionsLoaded = false;
        this.storage.announcePlayersLoaded = false;
        this.start();
        RecordingFactionsScheduler.FakeTask firstTask = this.scheduler.timers.get(0).task;
        this.service.stop();

        PlayerFaction persisted = this.playerFaction("Persisted");
        UUID id = UUID.randomUUID();
        persisted.setId(id);
        this.storage.loadedFactions.put(id, persisted);
        this.service.start();

        assertSame(persisted, this.service.getFactionByName("persisted"));
        assertEquals(2, this.scheduler.timers.size());
        assertTrue(firstTask.cancelled);
        assertEquals(2, this.listeners.registered.size());
        assertEquals(2, this.legacyListeners.registered.size());
    }

    @Test
    void startFailureRollsBackWithoutSavingOrRegisteringListeners() {
        this.storage.loadFactionsFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, this::start);

        assertNull(this.service.getFactions());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.legacyListeners.registered.isEmpty());
        assertTrue(this.scheduler.timers.isEmpty());
        assertTrue(this.storage.savedFactions.isEmpty());
    }

    @Test
    void failureInLegacyListenerRegistrationUnregistersListenerCancelTaskAndClearsState() {
        this.legacyListeners.failOnRegister = true;

        assertThrows(IllegalStateException.class, this::start);

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
        assertEquals(1, this.legacyListeners.unregisterCalls);
        assertEquals(1, this.scheduler.timers.size());
        assertTrue(this.scheduler.timers.get(0).task.cancelled);
        assertTrue(this.storage.savedFactions.isEmpty());
        assertTrue(this.service.getFactions().isEmpty());
    }

    @Test
    void queriesResolveNamesPlayersAndOfflineLookupRules() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        this.online(leader);
        assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
        PlayerFaction team = this.service.getPlayerFaction(leader.getUniqueId());
        TestPlayer missing = new TestPlayer("missing").played(false).online(false);
        this.server.offlinePlayers.put("missing", missing.asPlayer());

        assertTrue(this.service.isNameTaken("TeAm"));
        assertSame(team, this.service.getAnyFaction("team"));
        assertSame(team, this.service.getAnyFaction("Leader"));
        assertSame(team, this.service.searchForFaction("TEAM"));
        assertSame(team, this.service.searchForFaction("Leader"));
        assertNull(this.service.searchForFaction("missing"));
        assertTrue(this.service.getAnyFaction("spawn") instanceof SpawnFaction);
        assertSame(team, this.service.getPlayerFaction(leader.asPlayer()));
        assertSame(team, this.service.getPlayerFaction(leader.getUniqueId()));
        assertSame(team, this.service.getPlayerFaction(leader.getName()));
        assertSame(team, this.service.getPlayerFactionByUuid(team.getId()));
        assertNull(this.service.getPlayerFactionByUuid(UUID.randomUUID()));

        TestPlayer ghost = new TestPlayer("Ghost").played(false).online(false);
        this.server.offlinePlayers.put(ghost.getName(), ghost.asPlayer());
        assertNull(this.service.getPlayerFaction("Ghost"));

        TestPlayer fresh = new TestPlayer("Fresh").played(false).online(true);
        this.server.offlinePlayers.put(fresh.getName(), fresh.asPlayer());
        FactionPlayer freshPlayer = new FactionPlayer(fresh.getUniqueId(), team);
        this.service.getPlayers().put(fresh.getUniqueId(), freshPlayer);
        assertSame(team, this.service.getPlayerFaction("Fresh"));
    }

    @Test
    void createPlayerFactionHonorsCreateCancellationAndIgnoresJoinCancellation() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        this.online(leader);
        List<Event> seen = new ArrayList<>();
        this.bukkit.beforeDispatch = event -> {
            seen.add(event);
            if(event instanceof FactionCreateEvent) {
                ((FactionCreateEvent) event).setCancelled(true);
            }
        };

        assertFalse(this.service.createPlayerFaction("Team", leader.asPlayer()));
        assertNull(this.service.getFactionByName("Team"));
        assertTrue(this.service.getFactions().size() == 9);

        this.bukkit.beforeDispatch = event -> {
            if(event instanceof PlayerJoinFactionEvent) {
                ((PlayerJoinFactionEvent) event).setCancelled(true);
            }
        };

        assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
        Faction found = this.service.getFactionByName("Team");
        assertNotNull(found);
        PlayerFaction team = (PlayerFaction) found;
        FactionPlayer fplayer = team.getMember(leader.getUniqueId());
        assertEquals(Role.LEADER, fplayer.getRole());
        assertEquals(1, team.getOnlineMemberCount());
        assertSame(fplayer, this.service.getPlayers().get(leader.getUniqueId()));
        assertEquals(1, this.service.getFactions().size() - 9);
        assertTrue(this.scheduler.syncTasks.isEmpty());
        assertTrue(seen.stream().anyMatch(event -> event instanceof FactionCreateEvent));
    }

    @Test
    void joinCancellationRemovesExistingPlayerEntryAndLeavesFactionUntouched() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        TestPlayer joiner = new TestPlayer("Joiner");
        this.online(leader);
        assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
        this.scheduler.syncTasks.clear();
        PlayerFaction team = this.service.getPlayerFaction(leader.getUniqueId());
        FactionPlayer orphan = new FactionPlayer();
        orphan.setUuid(joiner.getUniqueId());
        orphan.setFactionId(UUID.randomUUID());
        this.service.getPlayers().put(joiner.getUniqueId(), orphan);
        this.bukkit.beforeDispatch = event -> {
            if(event instanceof PlayerJoinFactionEvent) {
                ((PlayerJoinFactionEvent) event).setCancelled(true);
            }
        };

        assertFalse(this.service.joinFaction(joiner.asPlayer(), team));

        assertFalse(this.service.getPlayers().containsKey(joiner.getUniqueId()));
        assertNull(team.getMember(joiner.getUniqueId()));
        assertEquals(1, team.getOnlineMemberCount());
        assertTrue(this.scheduler.syncTasks.isEmpty());
    }

    @Test
    void joinLeaveAndKickRespectCancellationAndMaintainCounters() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        TestPlayer member = new TestPlayer("Member");
        this.online(leader);
        assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
        this.scheduler.syncTasks.clear();
        PlayerFaction team = this.service.getPlayerFaction(leader.getUniqueId());
        team.getPlayerInvitations().add(member.getName());

        assertTrue(this.service.joinFaction(member.asPlayer(), team));

        FactionPlayer joined = team.getMember(member.getUniqueId());
        assertEquals(Role.MEMBER, joined.getRole());
        assertFalse(team.getPlayerInvitations().contains(member.getName()));
        assertEquals(2, team.getOnlineMemberCount());
        assertSame(joined, this.service.getPlayers().get(member.getUniqueId()));
        assertEquals(1, this.scheduler.syncTasks.size());
        this.scheduler.runSync();
        assertEquals(1, this.timers.addedDtr.size());
        assertSame(team, this.timers.addedDtr.get(0).faction);

        this.bukkit.beforeDispatch = event -> {
            if(event instanceof PlayerLeaveFactionEvent) {
                ((PlayerLeaveFactionEvent) event).setCancelled(true);
            }
        };
        assertFalse(this.service.leaveFaction(member.asPlayer(), team));
        assertEquals(2, team.getMembers().size());
        assertEquals(2, team.getOnlineMemberCount());
        assertTrue(this.service.getPlayers().containsKey(member.getUniqueId()));
        assertTrue(this.storage.leaveHooks.isEmpty());

        this.bukkit.beforeDispatch = null;
        assertTrue(this.service.leaveFaction(member.asPlayer(), team));
        assertNull(team.getMember(member.getUniqueId()));
        assertEquals(1, team.getOnlineMemberCount());
        assertFalse(this.service.getPlayers().containsKey(member.getUniqueId()));
        assertEquals(1, this.storage.leaveHooks.size());
        assertSame(joined, this.storage.leaveHooks.get(0));

        assertTrue(this.service.joinFaction(member.asPlayer(), team));
        this.bukkit.beforeDispatch = event -> {
            if(event instanceof PlayerLeaveFactionEvent) {
                ((PlayerLeaveFactionEvent) event).setCancelled(true);
            }
        };
        assertFalse(this.service.kickPlayer(member.asPlayer(), team));
        assertEquals(2, team.getMembers().size());
        assertEquals(2, team.getOnlineMemberCount());

        this.bukkit.beforeDispatch = null;
        assertTrue(this.service.kickPlayer(member.asPlayer(), team));
        assertEquals(1, team.getOnlineMemberCount());
        assertNull(team.getMember(member.getUniqueId()));
        assertEquals(2, this.storage.leaveHooks.size());

        assertTrue(this.service.joinFaction(member.asPlayer(), team));
        member.online(false);
        assertTrue(this.service.kickPlayer(member.asPlayer(), team));
        assertEquals(2, team.getOnlineMemberCount());
        assertNull(team.getMember(member.getUniqueId()));
    }

    @Test
    void allyRelationsAreSymmetricCancelableAndCanDuplicateIds() {
        this.start();
        TestPlayer leaderA = new TestPlayer("LeaderA");
        TestPlayer leaderB = new TestPlayer("LeaderB");
        this.online(leaderA);
        this.online(leaderB);
        assertTrue(this.service.createPlayerFaction("Alpha", leaderA.asPlayer()));
        assertTrue(this.service.createPlayerFaction("Beta", leaderB.asPlayer()));
        PlayerFaction alpha = this.service.getPlayerFaction(leaderA.getUniqueId());
        PlayerFaction beta = this.service.getPlayerFaction(leaderB.getUniqueId());

        alpha.getAllyInvitations().add(beta.getId());
        beta.getAllyInvitations().add(alpha.getId());
        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionRelationChangeEvent) {
                ((FactionRelationChangeEvent) event).setCancelled(true);
            }
        };

        assertFalse(this.service.acceptAllyRequest(alpha, beta));
        assertTrue(alpha.getAllies().isEmpty());
        assertTrue(beta.getAllies().isEmpty());
        assertEquals(1, alpha.getAllyInvitations().size());
        assertEquals(1, beta.getAllyInvitations().size());

        this.bukkit.beforeDispatch = null;
        assertTrue(this.service.acceptAllyRequest(alpha, beta));
        assertEquals(Arrays.asList(beta.getId()), alpha.getAllies());
        assertEquals(Arrays.asList(alpha.getId()), beta.getAllies());
        assertTrue(alpha.getAllyInvitations().isEmpty());
        assertTrue(beta.getAllyInvitations().isEmpty());

        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionRelationChangeEvent) {
                ((FactionRelationChangeEvent) event).setCancelled(true);
            }
        };
        assertFalse(this.service.removeAllyRelation(alpha, beta));
        assertEquals(1, alpha.getAllies().size());
        assertEquals(1, beta.getAllies().size());

        this.bukkit.beforeDispatch = null;
        assertTrue(this.service.removeAllyRelation(alpha, beta));
        assertTrue(alpha.getAllies().isEmpty());
        assertTrue(beta.getAllies().isEmpty());

        beta.getAllyInvitations().add(alpha.getId());
        assertTrue(this.service.acceptAllyRequest(alpha, beta));
        assertTrue(this.service.acceptAllyRequest(alpha, beta));
        assertEquals(2, alpha.getAllies().size());
        assertTrue(this.service.removeAllyRelation(alpha, beta));
        assertEquals(1, alpha.getAllies().size());
    }

    @Test
    void disbandRespectsCancellationRemovesStateCallsClaimsTimersAndStorageButKeepsMembers() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        TestPlayer member = new TestPlayer("Member");
        this.online(leader);
        this.online(member);
        assertTrue(this.service.createPlayerFaction("Alpha", leader.asPlayer()));
        PlayerFaction alpha = this.service.getPlayerFaction(leader.getUniqueId());
        FactionPlayer memberPlayer = this.member(alpha, member.getUniqueId(), Role.MEMBER);
        alpha.incrementOnlineMembers();
        this.service.getPlayers().put(member.getUniqueId(), memberPlayer);
        assertTrue(this.service.createPlayerFaction("Beta", new TestPlayer("LeaderB").asPlayer()));
        PlayerFaction beta = this.service.getPlayerFactionByName("Beta");
        alpha.getAllies().add(beta.getId());
        beta.getAllies().add(alpha.getId());
        CommandSender console = mock(CommandSender.class);
        this.server.consoleSender = console;

        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionDisbandEvent) {
                ((FactionDisbandEvent) event).setCancelled(true);
            }
        };
        assertFalse(this.service.disbandFaction(alpha.getId(), console));
        assertSame(alpha, this.service.getFactionByUuid(alpha.getId()));
        assertTrue(this.claims.removedClaims.isEmpty());
        assertTrue(this.storage.disbandHooks.isEmpty());

        this.bukkit.beforeDispatch = null;
        int onlineBefore = alpha.getOnlineMemberCount();
        assertTrue(this.service.disbandFaction(alpha.getId(), console));

        assertNull(this.service.getFactionByUuid(alpha.getId()));
        assertNull(this.service.getFactionByName("Alpha"));
        assertSame(alpha, this.claims.removedClaims.get(0));
        assertTrue(this.storage.disbandHooks.contains(alpha));
        assertTrue(this.timers.cancelledFreeze.contains(alpha.getId()));
        assertTrue(this.timers.cancelledRally.contains(alpha.getId()));
        assertTrue(this.timers.removedDtr.contains(alpha));
        assertFalse(beta.getAllies().contains(alpha.getId()));
        assertEquals(2, alpha.getMembers().size());
        assertEquals(onlineBefore, alpha.getOnlineMemberCount());
        assertFalse(this.service.getPlayers().containsKey(leader.getUniqueId()));
        assertFalse(this.service.getPlayers().containsKey(member.getUniqueId()));
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();
        assertEquals(1, this.scoreboards.calls.size());
        assertTrue(this.scoreboards.calls.get(0).updateFor.isEmpty());

        assertTrue(this.service.disbandFaction(alpha.getId(), console));
        assertTrue(this.service.disbandFaction(UUID.randomUUID(), console));
    }

    @Test
    void disbandSystemFactionRemovesMapsClaimsCallsFreezeRallyAndHookWithoutDtr() {
        this.start();
        CommandSender console = mock(CommandSender.class);
        this.server.consoleSender = console;
        SystemFaction koth = this.service.createSystemFaction("Koth", SystemType.KOTH, console);
        assertNotNull(koth);
        assertTrue(this.service.disbandFaction(koth, console));

        assertNull(this.service.getFactionByName("Koth"));
        assertTrue(this.claims.removedClaims.contains(koth));
        assertTrue(this.storage.disbandHooks.contains(koth));
        assertTrue(this.timers.cancelledFreeze.contains(koth.getId()));
        assertTrue(this.timers.cancelledRally.contains(koth.getId()));
        assertTrue(this.timers.removedDtr.isEmpty());
    }

    @Test
    void setAllRaidableUsesConfiguredFallbackAndRestoresMaxDtr() {
        double oldSolo = Config.FACTION_DTR_SOLO_FACTION_DTR;
        double oldMax = Config.FACTION_MAX_DTR;
        double oldPerPlayer = Config.FACTION_DTR_PER_PLAYER;
        double oldMin = Config.FACTION_MIN_DTR;
        int oldBalance = Config.DEFAULT_BALANCE_FACTION;
        try {
            Config.FACTION_DTR_SOLO_FACTION_DTR = 1.1;
            Config.FACTION_MAX_DTR = 6.5;
            Config.FACTION_DTR_PER_PLAYER = 0.9;
            Config.FACTION_MIN_DTR = -7.0;
            Config.DEFAULT_BALANCE_FACTION = 0;
            this.start();
            TestPlayer leader = new TestPlayer("Leader");
            this.online(leader);
            assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
            PlayerFaction team = this.service.getPlayerFaction(leader.getUniqueId());
            this.member(team, UUID.randomUUID(), Role.MEMBER);
            team.setDtrOnLoad(1.0D);
            this.settings.factionMinDtr = 0.5D;

            this.service.setAllRaidable(true);

            assertEquals(-6.5D, team.getDtr());
            assertEquals(1, this.timers.addedDtr.size());
            assertEquals(-6.5D, this.timers.addedDtr.get(0).dtr);

            this.settings.factionMinDtr = -4.0D;
            this.service.setAllRaidable(true);
            assertEquals(-4.0D, team.getDtr());
            assertEquals(-4.0D, this.timers.addedDtr.get(1).dtr);

            this.service.setAllRaidable(false);
            assertEquals(1.8D, team.getDtr());
            assertTrue(this.timers.removedDtr.contains(team));
        } finally {
            Config.FACTION_DTR_SOLO_FACTION_DTR = oldSolo;
            Config.FACTION_MAX_DTR = oldMax;
            Config.FACTION_DTR_PER_PLAYER = oldPerPlayer;
            Config.FACTION_MIN_DTR = oldMin;
            Config.DEFAULT_BALANCE_FACTION = oldBalance;
        }
    }

    @Test
    void deleteAllPlayerFactionsRemovesPlayersAndOnlyNonSystemFactions() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        this.online(leader);
        assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
        assertTrue(this.service.getPlayers().size() == 1);

        this.service.deleteAllPlayerFactions();

        assertEquals(1, this.storage.deletePlayersCalls);
        assertTrue(this.service.getPlayers().isEmpty());
        assertNull(this.service.getFactionByName("Team"));
        assertTrue(this.service.getFactionNames().size() == 9);
        assertEquals(9, this.service.getFactions().size());
        for(Faction faction : this.service.getFactions().values()) {
            assertTrue(faction instanceof SystemFaction);
        }
        assertEquals(1, this.storage.deleteFactionsCalls);
        assertEquals(1, this.storage.savedFactions.size());
        assertEquals(9, this.storage.savedFactions.get(0).size());
        assertEquals("- &cDeleted &e1 &cplayer factions.", this.log.messages.get(this.log.messages.size() - 1));
    }

    @Test
    void removeKothFactionsWithoutKothsDisbandsOnlyMissingOnes() {
        this.start();
        CommandSender console = mock(CommandSender.class);
        this.server.consoleSender = console;
        SystemFaction koth1 = this.service.createSystemFaction("Koth1", SystemType.KOTH, console);
        SystemFaction koth2 = this.service.createSystemFaction("Koth2", SystemType.KOTH, console);

        this.service.removeKothFactionsWithoutKoths(Arrays.asList("Koth2", "Other"));

        assertNull(this.service.getFactionByName("Koth1"));
        assertSame(koth2, this.service.getFactionByName("Koth2"));
        assertTrue(this.storage.disbandHooks.contains(koth1));
        assertFalse(this.storage.disbandHooks.contains(koth2));
    }

    @Test
    void resetPlayerFactionPointsZerosOnlyPlayerFactionsAndLogsCount() {
        this.start();
        TestPlayer leader = new TestPlayer("Leader");
        this.online(leader);
        assertTrue(this.service.createPlayerFaction("Team", leader.asPlayer()));
        PlayerFaction team = this.service.getPlayerFaction(leader.getUniqueId());
        team.setPoints(25);
        this.service.createSystemFaction("Koth", SystemType.KOTH, mock(CommandSender.class));

        this.service.resetPlayerFactionPoints();

        assertEquals(0, team.getPoints());
        assertEquals("- &cReset &e1 &cplayer faction points.", this.log.messages.get(this.log.messages.size() - 1));
    }

    @Test
    void checkHomeTeleportsCancelsOnlyActiveMembersAndSendsPrefixedMessage() {
        this.start();
        PlayerFaction faction = this.playerFaction("Team");
        TestPlayer active = new TestPlayer("Active");
        TestPlayer inactive = new TestPlayer("Inactive");
        this.online(active);
        this.online(inactive);
        FactionPlayer activeMember = this.member(faction, active.getUniqueId(), Role.LEADER);
        FactionPlayer inactiveMember = this.member(faction, inactive.getUniqueId(), Role.MEMBER);
        this.timers.activeHomeTeleports.add(active.getUniqueId());
        this.timers.activeHomeTeleports.add(inactive.getUniqueId());
        this.timers.activeHomeTeleports.remove(inactive.getUniqueId());

        this.service.checkHomeTeleports(faction, "CANCELLED");

        assertEquals(Arrays.asList(active.getUniqueId()), this.timers.cancelledHomeTeleports);
        assertEquals(Arrays.asList("PCANCELLED"), active.messages());
        assertTrue(inactive.messages().isEmpty());
        assertNotNull(activeMember);
        assertNotNull(inactiveMember);
    }

    @Test
    void stuckLocationsCompareDistanceSquaredAndRemoveClearsEntry() {
        this.start();
        TestPlayer player = new TestPlayer("Player");
        this.online(player);
        this.service.setStuckInitialLocation(player.asPlayer(), player.getLocation());
        org.bukkit.Location moved = player.getLocation();
        moved.add(4, 0, 0);

        assertFalse(this.service.hasExceededStuckLimit(player.asPlayer()));
        moved.add(2, 0, 0);
        TestPlayer movedPlayer = new TestPlayer("Player");
        movedPlayer.location(moved);
        this.bukkit.registerOnline(movedPlayer);

        assertTrue(this.service.hasExceededStuckLimit(movedPlayer.asPlayer()));
        this.service.removeStuckInitialLocation(movedPlayer.asPlayer());
        assertThrows(NullPointerException.class, () -> this.service.hasExceededStuckLimit(movedPlayer.asPlayer()));
    }

    @Test
    void toggleChatSpyAddsRemovesAndSendsMessages() {
        this.start();
        TestPlayer spy = new TestPlayer("Spy");
        this.online(spy);

        this.service.toggleChatSpy(spy.asPlayer());
        assertTrue(this.service.getChatSpy().contains(spy.getUniqueId()));
        this.service.toggleChatSpy(spy.asPlayer());
        assertFalse(this.service.getChatSpy().contains(spy.getUniqueId()));
        assertEquals(Arrays.asList("Pspy-on", "Pspy-off"), spy.messages());
    }

    @Test
    void playerLookupUsesOnlineCountWhenFactionMembersLoadedOnline() {
        TestPlayer online = new TestPlayer("Online");
        this.online(online);
        PlayerFaction team = this.playerFaction("Team");
        UUID id = UUID.randomUUID();
        team.setId(id);
        this.storage.loadedFactions.put(id, team);
        FactionPlayer member = new FactionPlayer(online.getUniqueId(), team);
        this.storage.loadedPlayers.put(member.getUuid(), member);

        this.start();

        assertEquals(1, team.getOnlineMemberCount());
        assertSame(team, this.service.getPlayerFaction(online.asPlayer()));
    }
}
