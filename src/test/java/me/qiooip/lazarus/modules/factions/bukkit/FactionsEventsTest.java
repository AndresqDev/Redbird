package me.qiooip.lazarus.modules.factions.bukkit;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionChatEvent;
import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionCreateEvent.FactionType;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionDtrChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent;
import me.qiooip.lazarus.factions.event.FactionRallyEvent.RallyEventType;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent.LeaveReason;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class FactionsEventsTest {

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
        this.service.start();
    }

    @AfterEach
    void tearDown() {
        FactionsFacadeBinder.restore(this.previousFacade);
        this.bukkit.close();
    }

    private PlayerFaction createFaction(String name, TestPlayer leader) {
        this.online(leader);
        assertTrue(this.service.createPlayerFaction(name, leader.asPlayer()));
        return this.service.getPlayerFaction(leader.getUniqueId());
    }

    private void online(TestPlayer player) {
        this.server.onlinePlayers.put(player.getUniqueId(), player.asPlayer());
        this.server.offlinePlayers.put(player.getName(), player.asPlayer());
        this.bukkit.registerOnline(player);
    }

    private PlayerFaction createFactionWithMember(String name, TestPlayer leader, TestPlayer member) {
        PlayerFaction faction = this.createFaction(name, leader);
        this.online(member);
        FactionPlayer factionPlayer = this.service.joinFaction(member.asPlayer(), faction) ? faction.getMember(member.getUniqueId()) : null;
        assertNotNull(factionPlayer);
        return faction;
    }

    @Test
    void factionCreateHandlerChecksCooldownAndActivatesOnlyForPlayers() {
        TestPlayer player = new TestPlayer("Player");
        this.online(player);
        this.timers.createCooldownActive = true;
        this.timers.createCooldownRemaining = 4200L;

        FactionCreateEvent blocked = new FactionCreateEvent("Team", player.asPlayer(), FactionType.PLAYER_FACTION);

        assertTrue(blocked.isCancelled());
        assertEquals(Collections.singletonList("Pcreate D4200"), player.messages());
        assertEquals(0, this.timers.activateCreateCooldownCalls);
        assertEquals(Collections.singletonList(4200L), this.timers.formattedDurations);

        player.clearMessages();
        this.timers.createCooldownActive = false;
        FactionCreateEvent allowed = new FactionCreateEvent("Team", player.asPlayer(), FactionType.PLAYER_FACTION);

        assertFalse(allowed.isCancelled());
        assertEquals(1, this.timers.activateCreateCooldownCalls);
        assertTrue(player.messages().isEmpty());

        CommandSender console = mock(CommandSender.class);
        FactionCreateEvent system = new FactionCreateEvent("System", console, FactionType.SYSTEM_FACTION);

        assertFalse(system.isCancelled());
        assertEquals(1, this.timers.activateCreateCooldownCalls);
    }

    @Test
    void factionRenameHandlerChecksCooldownUpdatesNamesAndForceRenameSkipsCooldown() {
        TestPlayer leader = new TestPlayer("Leader");
        PlayerFaction faction = this.createFaction("Alpha", leader);
        long blockedCooldown = System.currentTimeMillis() + 5000L;
        faction.setRenameCooldown(blockedCooldown);

        assertFalse(faction.setName(leader.asPlayer(), "Beta", false));

        assertEquals("Alpha", faction.getName());
        assertEquals(blockedCooldown, faction.getRenameCooldown());
        assertSame(faction, this.service.getFactionByName("Alpha"));
        assertNull(this.service.getFactionByName("Beta"));
        assertTrue(leader.messages().get(0).startsWith("Prename D"));

        long before = System.currentTimeMillis();
        leader.clearMessages();
        faction.setRenameCooldown(0L);
        assertTrue(faction.setName(leader.asPlayer(), "Beta", false));
        long after = System.currentTimeMillis();

        assertEquals("Beta", faction.getName());
        assertTrue(faction.getRenameCooldown() >= before + 30_000L);
        assertTrue(faction.getRenameCooldown() <= after + 30_000L);
        assertNull(this.service.getFactionByName("Alpha"));
        assertSame(faction, this.service.getFactionByName("Beta"));
        assertTrue(leader.messages().isEmpty());

        long forceCooldown = System.currentTimeMillis() + 10_000L;
        faction.setRenameCooldown(forceCooldown);
        assertTrue(faction.setName(leader.asPlayer(), "Gamma", true));

        assertEquals("Gamma", faction.getName());
        assertEquals(forceCooldown, faction.getRenameCooldown());
        assertSame(faction, this.service.getFactionByName("Gamma"));
        assertEquals(1, this.timers.formattedDurations.size());

        CommandSender console = mock(CommandSender.class);
        SystemFaction system = this.service.createSystemFaction("Sys", SystemType.DEFAULT, console);
        assertTrue(system.setName(console, "Sys2", false));
        assertSame(system, this.service.getFactionByName("Sys2"));
        assertNull(this.service.getFactionByName("Sys"));

        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionRenameEvent) {
                ((FactionRenameEvent) event).setCancelled(true);
            }
        };
        assertFalse(faction.setName(leader.asPlayer(), "Delta", true));
        assertEquals("Gamma", faction.getName());
        assertNull(this.service.getFactionByName("Delta"));
    }

    @Test
    void disbandHandlerUpdatesFocusSchedulesScoreboardAndHooksStorage() {
        TestPlayer leaderA = new TestPlayer("LeaderA");
        TestPlayer leaderB = new TestPlayer("LeaderB");
        TestPlayer leaderC = new TestPlayer("LeaderC");
        TestPlayer memberA = new TestPlayer("MemberA");
        PlayerFaction alpha = this.createFaction("Alpha", leaderA);
        this.online(memberA);
        this.service.joinFaction(memberA.asPlayer(), alpha);
        PlayerFaction beta = this.createFaction("Beta", leaderB);
        PlayerFaction gamma = this.createFaction("Gamma", leaderC);
        alpha.setFocusedFaction(gamma.getId());
        alpha.getFocusing().add(beta.getId());
        beta.setFocusedFaction(alpha.getId());
        gamma.getFocusing().add(alpha.getId());
        this.scheduler.asyncTasks.clear();
        CommandSender console = mock(CommandSender.class);

        assertTrue(this.service.disbandFaction(alpha.getId(), console));

        assertFalse(gamma.getFocusing().contains(alpha.getId()));
        assertNull(beta.getFocusedFaction());
        assertSame(alpha, this.storage.disbandHooks.get(0));
        assertTrue(this.timers.cancelledFreeze.contains(alpha.getId()));
        assertTrue(this.timers.cancelledRally.contains(alpha.getId()));
        assertTrue(this.timers.removedDtr.contains(alpha));
        assertTrue(this.claims.removedClaims.contains(alpha));
        assertEquals(1, this.scheduler.asyncTasks.size());
        assertTrue(this.scoreboards.calls.isEmpty());

        this.scheduler.runAsync();

        assertEquals(1, this.scoreboards.calls.size());
        assertEquals(Collections.singletonList(leaderB.asPlayer()), this.scoreboards.calls.get(0).updateFor);
        assertEquals(2, this.scoreboards.calls.get(0).toUpdate.size());
        assertTrue(this.scoreboards.calls.get(0).toUpdate.containsAll(
            Arrays.asList(leaderA.asPlayer(), memberA.asPlayer())));
        assertFalse(this.scoreboards.calls.get(0).lunarOnly);
        assertTrue(alpha.getMembers().containsKey(memberA.getUniqueId()));
        assertFalse(this.service.getPlayers().containsKey(memberA.getUniqueId()));
        assertFalse(this.service.getPlayers().containsKey(leaderA.getUniqueId()));

        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionDisbandEvent) {
                ((FactionDisbandEvent) event).setCancelled(true);
            }
        };
        assertFalse(this.service.disbandFaction(beta, console));
        assertSame(beta, this.service.getFactionByUuid(beta.getId()));
        assertEquals(1, this.storage.disbandHooks.size());
        assertEquals(1, this.claims.removedClaims.size());
    }

    @Test
    void joinFactionHandlerSchedulesDtrRegenWithDtrAtExecutionTime() {
        TestPlayer leader = new TestPlayer("Leader");
        PlayerFaction faction = this.createFaction("Team", leader);
        this.scheduler.syncTasks.clear();
        this.timers.addedDtr.clear();
        TestPlayer player = new TestPlayer("Player");
        FactionPlayer factionPlayer = new FactionPlayer(player.getUniqueId(), faction);

        new PlayerJoinFactionEvent(factionPlayer, faction);
        assertEquals(1, this.scheduler.syncTasks.size());
        assertTrue(this.timers.addedDtr.isEmpty());

        faction.setDtrOnLoad(0.7D);
        this.scheduler.runSync();

        assertEquals(1, this.timers.addedDtr.size());
        assertSame(faction, this.timers.addedDtr.get(0).faction);
        assertEquals(0.7D, this.timers.addedDtr.get(0).dtr);
    }

    @Test
    void leaveFactionHandlerClampsScheduledDtrStoresLeaveHookAndSkipsDisband() {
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
            TestPlayer leader = new TestPlayer("Leader");
            TestPlayer member = new TestPlayer("Member");
            PlayerFaction faction = this.createFactionWithMember("Team", leader, member);
            this.scheduler.syncTasks.clear();
            this.storage.leaveHooks.clear();
            faction.setDtrOnLoad(5.0D);
            FactionPlayer leaving = faction.getMember(member.getUniqueId());

            new PlayerLeaveFactionEvent(leaving, faction, LeaveReason.LEAVE);

            assertEquals(1, this.scheduler.syncTasks.size());
            assertEquals(Collections.singletonList(leaving), this.storage.leaveHooks);
            assertEquals(5.0D, faction.getDtr());

            this.scheduler.runSync();

            assertEquals(1.8D, faction.getDtr());
            assertTrue(this.timers.removedDtr.contains(faction));
            this.scheduler.syncTasks.clear();
            this.timers.removedDtr.clear();

            new PlayerLeaveFactionEvent(leaving, faction, LeaveReason.LEAVE);
            this.scheduler.runSync();

            assertEquals(1.8D, faction.getDtr());
            assertTrue(this.timers.removedDtr.isEmpty());
            this.scheduler.syncTasks.clear();
            this.storage.leaveHooks.clear();

            new PlayerLeaveFactionEvent(leaving, faction, LeaveReason.DISBAND);

            assertTrue(this.scheduler.syncTasks.isEmpty());
            assertTrue(this.storage.leaveHooks.isEmpty());
        } finally {
            Config.FACTION_DTR_SOLO_FACTION_DTR = oldSolo;
            Config.FACTION_MAX_DTR = oldMax;
            Config.FACTION_DTR_PER_PLAYER = oldPerPlayer;
            Config.FACTION_MIN_DTR = oldMin;
            Config.DEFAULT_BALANCE_FACTION = oldBalance;
        }
    }

    @Test
    void dtrChangeMonitorUpdatesRegenTimer() {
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
            TestPlayer leader = new TestPlayer("Leader");
            TestPlayer member = new TestPlayer("Member");
            PlayerFaction faction = this.createFactionWithMember("Team", leader, member);
            this.timers.addedDtr.clear();
            this.timers.removedDtr.clear();

            new FactionDtrChangeEvent(faction, 1.0D, 1.8D);

            assertEquals(Collections.singletonList(faction), this.timers.removedDtr);
            assertTrue(this.timers.addedDtr.isEmpty());

            new FactionDtrChangeEvent(faction, 1.8D, 1.0D);

            assertEquals(1, this.timers.addedDtr.size());
            assertSame(faction, this.timers.addedDtr.get(0).faction);
            assertEquals(1.0D, this.timers.addedDtr.get(0).dtr);
        } finally {
            Config.FACTION_DTR_SOLO_FACTION_DTR = oldSolo;
            Config.FACTION_MAX_DTR = oldMax;
            Config.FACTION_DTR_PER_PLAYER = oldPerPlayer;
            Config.FACTION_MIN_DTR = oldMin;
            Config.DEFAULT_BALANCE_FACTION = oldBalance;
        }
    }

    @Test
    void rallyAndChatSpyHandlersPreserveBehaviorIncludingOfflineSpyNpe() {
        TestPlayer leader = new TestPlayer("Leader");
        PlayerFaction faction = this.createFaction("Team", leader);
        TestPlayer sender = new TestPlayer("Sender");
        TestPlayer spy = new TestPlayer("Spy");
        this.online(sender);
        this.online(spy);
        org.bukkit.Location location = leader.getLocation();

        new FactionRallyEvent(leader.getUniqueId(), location, faction, RallyEventType.ADD);
        assertEquals(Collections.singletonList(faction), this.timers.activatedRally);
        new FactionRallyEvent(leader.getUniqueId(), location, faction, RallyEventType.REMOVE);
        assertEquals(Collections.singletonList(faction.getId()), this.timers.cancelledRally);

        this.service.getChatSpy().add(spy.getUniqueId());
        this.service.getChatSpy().add(sender.getUniqueId());
        new FactionChatEvent(sender.asPlayer(), faction, "hello");

        assertEquals(Collections.singletonList("spy hello"), spy.messages());
        assertTrue(sender.messages().isEmpty());

        this.service.getChatSpy().clear();
        this.service.getChatSpy().add(spy.getUniqueId());
        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionChatEvent) {
                ((FactionChatEvent) event).setCancelled(true);
            }
        };
        new FactionChatEvent(sender.asPlayer(), faction, "silenced");
        assertTrue(spy.messages().size() == 1);

        this.bukkit.beforeDispatch = null;
        this.service.getChatSpy().clear();
        this.service.getChatSpy().add(UUID.randomUUID());
        assertThrows(NullPointerException.class, () -> new FactionChatEvent(sender.asPlayer(), faction, "boom"));
    }

    @Test
    void playerJoinQuitAndDeathbanHandlersPreserveCountersMessagesAndHooks() {
        TestPlayer leader = new TestPlayer("Leader");
        PlayerFaction faction = this.createFaction("Team", leader);
        leader.clearMessages();
        int count = faction.getOnlineMemberCount();

        this.bukkit.pluginManager().callEvent(new PlayerJoinEvent(leader.asPlayer(), "join"));

        assertEquals(count + 1, faction.getOnlineMemberCount());
        assertEquals(Collections.singletonList("online Leader"), leader.messages());
        assertTrue(this.scheduler.asyncTasks.isEmpty());

        this.settings.showFactionInfoOnJoin = true;
        this.bukkit.pluginManager().callEvent(new PlayerJoinEvent(leader.asPlayer(), "join"));
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.settings.showFactionInfoOnJoin = false;
        this.scheduler.asyncTasks.clear();
        leader.clearMessages();

        this.service.getChatSpy().add(leader.getUniqueId());
        this.service.setStuckInitialLocation(leader.asPlayer(), leader.getLocation());
        int beforeQuit = faction.getOnlineMemberCount();
        this.bukkit.pluginManager().callEvent(new PlayerQuitEvent(leader.asPlayer(), "quit"));

        assertEquals(Collections.singletonList(leader.asPlayer()), this.claims.removedMapUsers);
        assertTrue(this.service.getChatSpy().isEmpty());
        assertTrue(this.service.getStuckInit().isEmpty());
        assertEquals(beforeQuit - 1, faction.getOnlineMemberCount());
        assertEquals(Collections.singletonList("offline Leader"), leader.messages());

        TestPlayer alone = new TestPlayer("Alone");
        this.online(alone);
        this.service.getChatSpy().add(alone.getUniqueId());
        this.service.setStuckInitialLocation(alone.asPlayer(), alone.getLocation());
        this.bukkit.pluginManager().callEvent(new PlayerQuitEvent(alone.asPlayer(), "quit"));
        assertEquals(2, this.claims.removedMapUsers.size());
        assertTrue(this.service.getChatSpy().isEmpty());
        assertTrue(this.service.getStuckInit().isEmpty());
        assertTrue(alone.messages().isEmpty());

        faction.setAutoRevive(true);
        faction.setLives(2);
        assertTrue(this.service.handlePlayerDeathban(leader.asPlayer()));
        assertEquals(1, faction.getLives());
        assertTrue(this.service.shouldCancelDeathban(leader.asPlayer()));
        assertEquals(0, faction.getLives());
        assertFalse(this.service.handlePlayerDeathban(leader.asPlayer()));
        assertEquals(0, faction.getLives());
        faction.setLives(3);
        faction.setAutoRevive(false);
        assertFalse(this.service.handlePlayerDeathban(leader.asPlayer()));
        assertEquals(3, faction.getLives());
        TestPlayer stranger = new TestPlayer("Stranger");
        this.online(stranger);
        assertFalse(this.service.handlePlayerDeathban(stranger.asPlayer()));
    }
}
