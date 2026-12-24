package me.qiooip.lazarus.modules.deathban.bukkit;

import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanMessage;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanLives;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanMessages;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanRepository;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanServer;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanSettings;
import me.qiooip.lazarus.modules.deathban.support.MutableClock;
import me.qiooip.lazarus.modules.deathban.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.deathban.support.TestConsoleSender;
import me.qiooip.lazarus.modules.deathban.support.TestDeathbanPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeathbanServiceTest {

    private FakeDeathbanRepository repository;
    private FakeDeathbanSettings settings;
    private FakeDeathbanMessages messages;
    private FakeDeathbanLives lives;
    private FakeDeathbanServer server;
    private RecordingListenerRegistrar listeners;
    private MutableClock clock;
    private DeathbanService service;

    @BeforeEach
    void setUp() {
        this.repository = new FakeDeathbanRepository();
        this.settings = new FakeDeathbanSettings();
        this.messages = new FakeDeathbanMessages();
        this.lives = new FakeDeathbanLives();
        this.server = new FakeDeathbanServer();
        this.listeners = new RecordingListenerRegistrar();
        this.clock = MutableClock.fixed(1_000_000L);
        this.service = new DeathbanService(this.repository, this.settings, this.messages, this.lives,
            this.server, this.listeners, this.clock);
    }

    private void start() {
        this.service.start();
    }

    private Deathban deathban(long uuidSeed, long bannedUntil, String reason, String location) {
        Deathban deathban = new Deathban();
        deathban.setBannedUntil(bannedUntil);
        deathban.setReason(reason);
        deathban.setLocation(location);
        return deathban;
    }

    @Test
    void startLoadsFiltersExpiredLogsRegistersListenerAndLoadsRules() {
        UUID active = UUID.randomUUID();
        UUID expired = UUID.randomUUID();
        this.repository.loaded.put(active, this.deathban(1, 1_500_000L, "active", "world:1,2,3"));
        this.repository.loaded.put(expired, this.deathban(2, 500_000L, "expired", "world:4,5,6"));
        this.settings.addRule(30, "lazarus.deathban.30");
        this.settings.addRule(45, "lazarus.deathban.45");

        this.start();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(1, this.settings.banTimesCalls);
        assertEquals(Collections.singletonList(1), this.server.loadedLogs);
        assertTrue(this.service.isDeathBanned(active));
        assertFalse(this.service.isDeathBanned(expired));
        assertNull(this.service.getDeathban(expired));
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
    }

    @Test
    void startWithoutContentDoesNotLogLoaded() {
        this.repository.announceLoaded = false;

        this.start();

        assertTrue(this.server.loadedLogs.isEmpty());
        assertFalse(this.service.isDeathBanned(UUID.randomUUID()));
    }

    @Test
    void startFailureClearsStateWithoutSavingOrRegisteringListener() {
        this.repository.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, this::start);
        this.service.stop();

        assertTrue(this.repository.saved.isEmpty());
        assertTrue(this.server.savedLogs.isEmpty());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());

        FakeDeathbanRepository nullRepository = new FakeDeathbanRepository();
        nullRepository.nullEntries = true;
        DeathbanService other = new DeathbanService(nullRepository, this.settings, this.messages, this.lives,
            this.server, this.listeners, this.clock);
        assertThrows(NullPointerException.class, other::start);
        other.stop();
        assertTrue(nullRepository.saved.isEmpty());
    }

    @Test
    void ruleParsingFailureLeavesNoListenerAndNoSave() {
        UUID active = UUID.randomUUID();
        this.repository.loaded.put(active, this.deathban(1, 1_500_000L, "active", "world:1,2,3"));
        this.settings.banTimesFailure = new IllegalArgumentException("bad rule");

        assertThrows(IllegalArgumentException.class, this::start);
        this.service.stop();

        assertEquals(Collections.singletonList(1), this.server.loadedLogs);
        assertTrue(this.repository.saved.isEmpty());
        assertFalse(this.service.isDeathBanned(active));
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void stopSavesLogsClearsStateUnregistersAndIsIdempotent() {
        UUID id = UUID.randomUUID();
        this.repository.loaded.put(id, this.deathban(1, 1_500_000L, "reason", "loc"));
        this.start();

        this.service.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.repository.saved.get(0).size());
        assertEquals(Collections.singletonList(1), this.server.savedLogs);
        assertFalse(this.service.isDeathBanned(id));
        assertNull(this.service.getDeathban(id));
        assertEquals(1, this.listeners.unregistered.size());

        this.service.stop();

        assertEquals(1, this.repository.saved.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void banTimeChoosesFirstMatchingPermissionElseDefaultInMilliseconds() {
        this.settings.defaultBanMinutes = 180;
        this.settings.addRule(30, "lazarus.deathban.30");
        this.settings.addRule(45, "lazarus.deathban.45");
        this.start();
        TestDeathbanPlayer player = new TestDeathbanPlayer("Player").permission("lazarus.deathban.45")
            .permission("lazarus.deathban.30");

        assertEquals(30 * 60 * 1000, this.service.getBanTime(player.asPlayer()));

        TestDeathbanPlayer noRule = new TestDeathbanPlayer("Other");
        assertEquals(180 * 60 * 1000, this.service.getBanTime(noRule.asPlayer()));
    }

    @Test
    void isDeathBannedUsesClockBoundary() {
        UUID id = UUID.randomUUID();
        this.repository.loaded.put(id, this.deathban(1, 1_000_001L, "r", "l"));
        this.start();

        assertTrue(this.service.isDeathBanned(id));
        this.clock.setMillis(1_000_001L);
        assertFalse(this.service.isDeathBanned(id));
        assertNotNull(this.service.getDeathban(id));
        assertFalse(this.service.isDeathBanned(UUID.randomUUID()));
    }

    @Test
    void deleteAllDeathbansClearsSchedulesAsyncSaveAndLogsOptionally() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        this.repository.loaded.put(first, this.deathban(1, 1_500_000L, "a", "l"));
        this.repository.loaded.put(second, this.deathban(2, 1_500_000L, "b", "l"));
        this.start();
        this.repository.saved.clear();

        this.service.deleteAllDeathbans(true);

        assertFalse(this.service.isDeathBanned(first));
        assertEquals(1, this.server.asyncTasks.size());
        assertTrue(this.repository.saved.isEmpty());
        assertEquals(Collections.singletonList(2), this.server.deletedLogs);

        this.server.runAllAsync();

        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
        assertTrue(this.server.savedLogs.isEmpty());

        this.service.deleteAllDeathbans(false);
        assertEquals(1, this.server.deletedLogs.size());
        this.server.runAllAsync();
        assertEquals(2, this.repository.saved.size());
    }

    @Test
    void revivePlayerByUuidRemovesAndSavesAsyncWithoutLog() {
        UUID id = UUID.randomUUID();
        this.repository.loaded.put(id, this.deathban(1, 1_500_000L, "r", "l"));
        this.start();
        this.repository.saved.clear();

        this.service.revivePlayer(id);

        assertFalse(this.service.isDeathBanned(id));
        assertEquals(1, this.server.asyncTasks.size());
        this.server.runAllAsync();
        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
        assertTrue(this.server.savedLogs.isEmpty());
    }

    @Test
    void revivePlayerByCommandValidatesAndBroadcastsStaff() {
        TestDeathbanPlayer sender = new TestDeathbanPlayer("Admin");
        TestDeathbanPlayer target = new TestDeathbanPlayer("Target");
        this.server.offlinePlayers.put("Target", target.asPlayer());
        this.start();

        this.service.revivePlayer(sender.asPlayer(), target.asPlayer());

        assertEquals(Collections.singletonList("PNOT_BANNED Target"), sender.messages());
        assertTrue(this.server.broadcasts.isEmpty());
        assertTrue(this.server.asyncTasks.isEmpty());

        this.service.deathbanPlayer(target.asPlayer(), target.asPlayer().getLocation(), 60_000, "reason");
        sender.clearMessages();

        this.service.revivePlayer(sender.asPlayer(), target.asPlayer());

        assertFalse(this.service.isDeathBanned(target.getUniqueId()));
        assertEquals(Collections.singletonList("PREVIVED Admin Target"), this.server.broadcasts);
        assertEquals(1, this.server.asyncTasks.size());
        this.server.runAllAsync();
        assertEquals(1, this.repository.saved.size());
        assertTrue(this.repository.saved.get(0).isEmpty());
    }

    @Test
    void checkStatusReportsInfoWithRemainingDurationAndMissingMessage() {
        TestDeathbanPlayer sender = new TestDeathbanPlayer("Admin");
        TestDeathbanPlayer target = new TestDeathbanPlayer("Target");
        this.repository.loaded.put(target.getUniqueId(),
            this.deathban(1, 1_060_000L, "Killed by mob", "world:1,64,2"));
        this.start();

        this.service.checkStatus(sender.asPlayer(), target.asPlayer());

        assertEquals(java.util.Arrays.asList("C1:Target", "C2:1 minute", "C3:Killed by mob",
            "C4:world:1,64,2"), sender.messages());
        sender.clearMessages();

        this.service.checkStatus(sender.asPlayer(), new TestDeathbanPlayer("Ghost").asPlayer());

        assertEquals(Collections.singletonList("PNOT_BANNED Ghost"), sender.messages());
    }

    @Test
    void sendLivesCountHandlesConsoleSelfAndOthers() {
        TestConsoleSender console = new TestConsoleSender();
        TestDeathbanPlayer player = new TestDeathbanPlayer("Player");
        TestDeathbanPlayer other = new TestDeathbanPlayer("Other");
        this.lives.set(player.getUniqueId(), 3).set(other.getUniqueId(), 5);
        this.start();

        this.service.sendLivesCount(console);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.getMessages());

        this.service.sendLivesCount(player.asPlayer());
        assertEquals(Collections.singletonList("PSELF 3"), player.messages());

        player.clearMessages();
        this.service.sendLivesCount(player.asPlayer(), other.asPlayer());
        assertEquals(Collections.singletonList("POTHERS Other 5"), player.messages());

        this.service.sendLivesCount(player.asPlayer(), player.asPlayer());
        assertEquals("PSELF 3", player.messages().get(1));
    }

    @Test
    void reviveUsingLivesValidatesConsoleTargetLivesAndConsumesOneLife() {
        TestConsoleSender console = new TestConsoleSender();
        TestDeathbanPlayer player = new TestDeathbanPlayer("Player");
        TestDeathbanPlayer target = new TestDeathbanPlayer("Target").online(false);
        this.repository.loaded.put(target.getUniqueId(), this.deathban(1, 1_500_000L, "r", "l"));
        this.start();

        this.service.reviveUsingLives(console, target.asPlayer());
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.getMessages());

        this.service.reviveUsingLives(player.asPlayer(), player.asPlayer());
        assertEquals(Collections.singletonList("PLIVES_NOT_BANNED Player"), player.messages());
        player.clearMessages();

        this.service.reviveUsingLives(player.asPlayer(), target.asPlayer());
        assertEquals(Collections.singletonList("PLIVES_ZERO_LIVES"), player.messages());
        assertNotNull(this.service.getDeathban(target.getUniqueId()));
        player.clearMessages();

        this.lives.set(player.getUniqueId(), 2);
        this.service.reviveUsingLives(player.asPlayer(), target.asPlayer());

        assertEquals(1, this.lives.stored(player.getUniqueId()));
        assertFalse(this.service.isDeathBanned(target.getUniqueId()));
        assertEquals(Collections.singletonList("PLIVES_REVIVED Target"), player.messages());
        assertEquals(1, this.server.asyncTasks.size());
        this.server.runAllAsync();
        assertEquals(1, this.repository.saved.size());
    }

    @Test
    void sendLivesValidatesOrderAbsAmountInsufficiencyAndNotifiesTarget() {
        TestConsoleSender console = new TestConsoleSender();
        TestDeathbanPlayer sender = new TestDeathbanPlayer("Sender");
        TestDeathbanPlayer target = new TestDeathbanPlayer("Target");
        this.lives.set(sender.getUniqueId(), 3).set(target.getUniqueId(), 1);
        this.start();

        this.service.sendLives(console, target.asPlayer(), "abc");
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.getMessages());

        this.service.sendLives(sender.asPlayer(), target.asPlayer(), "abc");
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), sender.messages());
        sender.clearMessages();

        this.service.sendLives(sender.asPlayer(), sender.asPlayer(), "1");
        assertEquals(Collections.singletonList("PLIVES_CAN_NOT_SEND_LIVES_TO_YOURSELF"), sender.messages());
        sender.clearMessages();

        this.service.sendLives(sender.asPlayer(), target.asPlayer(), "4");
        assertEquals(Collections.singletonList("PNOT_ENOUGH 4"), sender.messages());
        assertEquals(3, this.lives.stored(sender.getUniqueId()));
        sender.clearMessages();

        this.service.sendLives(sender.asPlayer(), target.asPlayer(), "-2");

        assertEquals(1, this.lives.stored(sender.getUniqueId()));
        assertEquals(3, this.lives.stored(target.getUniqueId()));
        assertEquals(Collections.singletonList("PSENT 2 Target"), sender.messages());
        assertEquals(Collections.singletonList("PRECEIVED 2 Sender"), target.messages());

        target.clearMessages();
        target.online(false);
        this.service.sendLives(sender.asPlayer(), target.asPlayer(), "1");
        assertTrue(target.messages().isEmpty());
        assertEquals(0, this.lives.stored(sender.getUniqueId()));
        assertEquals(4, this.lives.stored(target.getUniqueId()));
    }

    @Test
    void changeLivesAddsAndSetsWithAbsoluteValuesAndRawEcho() {
        TestConsoleSender console = new TestConsoleSender();
        TestDeathbanPlayer sender = new TestDeathbanPlayer("Admin");
        TestDeathbanPlayer target = new TestDeathbanPlayer("Target");
        this.start();

        this.service.changeLives(console, target.asPlayer(), "abc", true);
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), console.getMessages());

        this.service.changeLives(sender.asPlayer(), target.asPlayer(), "-4", true);

        assertEquals(4, this.lives.stored(target.getUniqueId()));
        assertEquals(Collections.singletonList("PADDED -4 Target"), sender.messages());
        assertEquals(Collections.singletonList("PADD_RECEIVED -4 Admin"), target.messages());
        sender.clearMessages();
        target.clearMessages();

        this.service.changeLives(sender.asPlayer(), target.asPlayer(), "-2", false);

        assertEquals(2, this.lives.stored(target.getUniqueId()));
        assertEquals(Collections.singletonList("PSET -2 Target"), sender.messages());
        assertEquals(Collections.singletonList("PSET_RECEIVED -2 Admin"), target.messages());
        sender.clearMessages();
        target.clearMessages();

        target.online(false);
        this.service.changeLives(sender.asPlayer(), target.asPlayer(), "7", true);
        assertEquals(9, this.lives.stored(target.getUniqueId()));
        assertEquals(Collections.singletonList("PADDED 7 Target"), sender.messages());
        assertTrue(target.messages().isEmpty());
    }
}
