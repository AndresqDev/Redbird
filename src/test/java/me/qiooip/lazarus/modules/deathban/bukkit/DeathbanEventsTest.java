package me.qiooip.lazarus.modules.deathban.bukkit;

import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanLives;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanMessages;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanRepository;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanServer;
import me.qiooip.lazarus.modules.deathban.support.FakeDeathbanSettings;
import me.qiooip.lazarus.modules.deathban.support.MutableClock;
import me.qiooip.lazarus.modules.deathban.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.modules.deathban.support.TestDeathbanPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeathbanEventsTest {

    private FakeDeathbanRepository repository;
    private FakeDeathbanSettings settings;
    private FakeDeathbanMessages messages;
    private FakeDeathbanLives lives;
    private FakeDeathbanServer server;
    private MutableClock clock;
    private DeathbanService service;
    private TestDeathbanPlayer player;

    @BeforeEach
    void setUp() {
        this.repository = new FakeDeathbanRepository();
        this.settings = new FakeDeathbanSettings();
        this.messages = new FakeDeathbanMessages();
        this.lives = new FakeDeathbanLives();
        this.server = new FakeDeathbanServer();
        this.clock = MutableClock.fixed(1_000_000L);
        this.service = new DeathbanService(this.repository, this.settings, this.messages, this.lives,
            this.server, new RecordingListenerRegistrar(), this.clock);
        this.player = new TestDeathbanPlayer("Victim");
    }

    private void start() {
        this.service.start();
    }

    @Test
    void deathbanPlayerAlwaysSavesInventoryButSkipsOnDisabledOrBypass() {
        this.settings.enabled = false;
        this.start();

        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "reason");

        assertEquals(1, this.server.inventorySaves.size());
        assertTrue(this.server.deathbanEventCalls == 0);
        assertNull(this.service.getDeathban(this.player.getUniqueId()));
        assertTrue(this.server.syncLaterTasks.isEmpty());

        this.settings.enabled = true;
        this.player.permission("lazarus.deathban.bypass");
        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "reason");

        assertEquals(2, this.server.inventorySaves.size());
        assertEquals(0, this.server.deathbanEventCalls);
        assertNull(this.service.getDeathban(this.player.getUniqueId()));
    }

    @Test
    void deathbanPlayerSkipsKitmapDisabledFactionAndCancelledEvent() {
        this.settings.kitmapModeEnabled = true;
        this.settings.kitmapDisableDeathban = true;
        this.start();

        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "reason");

        assertEquals(1, this.server.inventorySaves.size());
        assertEquals(0, this.server.deathbanEventCalls);

        this.settings.kitmapDisableDeathban = false;
        this.server.factionDeathban = false;
        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "reason");

        assertEquals(2, this.server.inventorySaves.size());
        assertEquals(0, this.server.deathbanEventCalls);

        this.server.factionDeathban = true;
        this.server.deathbanEventCancelled = true;
        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "reason");

        assertEquals(3, this.server.inventorySaves.size());
        assertEquals(1, this.server.deathbanEventCalls);
        assertNull(this.service.getDeathban(this.player.getUniqueId()));
        assertTrue(this.server.syncLaterTasks.isEmpty());
    }

    @Test
    void deathbanPlayerZeroTimeFiresEventButDoesNotStoreOrKick() {
        this.start();

        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 0, "reason");

        assertEquals(1, this.server.inventorySaves.size());
        assertEquals(1, this.server.deathbanEventCalls);
        assertNull(this.service.getDeathban(this.player.getUniqueId()));
        assertTrue(this.server.syncLaterTasks.isEmpty());
    }

    @Test
    void deathbanPlayerStoresBanAndKicksWithConfiguredDurationAfterTwentyTicks() {
        this.settings.addRule(30, "lazarus.deathban.30");
        this.start();
        this.player.permission("lazarus.deathban.30");

        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "Killed");

        Deathban deathban = this.service.getDeathban(this.player.getUniqueId());
        assertNotNull(deathban);
        assertEquals(1_060_000L, deathban.getBannedUntil());
        assertEquals("Killed", deathban.getReason());
        assertEquals("world:1,64,2", deathban.getLocation());
        assertEquals(1, this.server.syncLaterTasks.size());
        assertEquals(20L, this.server.syncLaterDelays.get(0));
        assertTrue(this.server.kicks.isEmpty());

        this.server.runAllSyncLater();

        assertEquals(1, this.server.kicks.size());
        assertEquals(this.player.asPlayer(), this.server.kicks.get(0).player);
        assertEquals("BAN 30 minutes Killed", this.server.kicks.get(0).message);
    }

    @Test
    void kickUsesEotwMessageWhenEotwIsActive() {
        this.start();
        this.server.eotwActive = true;

        this.service.deathbanPlayer(this.player.asPlayer(), this.player.asPlayer().getLocation(), 60_000, "Killed");
        this.server.runAllSyncLater();

        assertEquals(1, this.server.kicks.size());
        assertEquals("DEATHBAN_EOTW_MESSAGE", this.server.kicks.get(0).message);
    }

    @Test
    void playerDeathUsesDeathMessageLocationAndBanTime() {
        this.settings.defaultBanMinutes = 5;
        this.start();
        PlayerDeathEvent event = new PlayerDeathEvent(this.player.asPlayer(), new ArrayList<>(), 0, "fell");

        this.service.onPlayerDeath(event);

        Deathban deathban = this.service.getDeathban(this.player.getUniqueId());
        assertNotNull(deathban);
        assertEquals("fell", deathban.getReason());
        assertEquals("world:1,64,2", deathban.getLocation());
        assertEquals(1_300_000L, deathban.getBannedUntil());
        assertEquals(1, this.server.syncLaterTasks.size());

        this.server.runAllSyncLater();

        assertEquals("BAN 5 minutes fell", this.server.kicks.get(0).message);
    }

    @Test
    void preLoginReturnsEarlyWhenNotBannedOrExpiredWithoutEotw() {
        UUID expired = this.player.getUniqueId();
        Deathban deathban = new Deathban();
        deathban.setBannedUntil(500_000L);
        deathban.setReason("old");
        deathban.setLocation("loc");
        this.repository.loaded.put(expired, deathban);
        this.start();
        AsyncPlayerPreLoginEvent event = this.loginEvent(expired);

        this.service.onAsyncPlayerPreLoginEvent(event);

        assertEquals(Result.ALLOWED, event.getLoginResult());
        assertEquals("", event.getKickMessage());
    }

    @Test
    void preLoginBlocksExpiredEntryDuringEotw() {
        UUID expired = this.player.getUniqueId();
        this.repository.loaded.put(expired, this.ban(1_120_000L, "old"));
        this.start();
        this.clock.setMillis(1_200_000L);
        this.server.eotwActive = true;
        AsyncPlayerPreLoginEvent event = this.loginEvent(expired);

        this.service.onAsyncPlayerPreLoginEvent(event);

        assertEquals(Result.KICK_BANNED, event.getLoginResult());
        assertEquals("DEATHBAN_EOTW_MESSAGE", event.getKickMessage());
    }

    @Test
    void preLoginBlocksActiveBanDuringEotw() {
        UUID banned = this.player.getUniqueId();
        this.repository.loaded.put(banned, this.ban(1_120_000L, "reason"));
        this.start();
        this.server.eotwActive = true;
        AsyncPlayerPreLoginEvent event = this.loginEvent(banned);

        this.service.onAsyncPlayerPreLoginEvent(event);

        assertEquals(Result.KICK_BANNED, event.getLoginResult());
        assertEquals("DEATHBAN_EOTW_MESSAGE", event.getKickMessage());
    }

    @Test
    void preLoginBlocksActiveBanWhenNoLives() {
        UUID banned = this.player.getUniqueId();
        this.repository.loaded.put(banned, this.ban(1_120_000L, "reason"));
        this.start();
        AsyncPlayerPreLoginEvent event = this.loginEvent(banned);

        this.service.onAsyncPlayerPreLoginEvent(event);

        assertEquals(Result.KICK_BANNED, event.getLoginResult());
        assertEquals("BAN 2 minutes reason", event.getKickMessage());
    }

    @Test
    void preLoginConfirmThenConsumesLifeRemovesBanAndAllowsNextAttempt() {
        UUID banned = this.player.getUniqueId();
        this.repository.loaded.put(banned, this.ban(1_120_000L, "reason"));
        this.lives.set(banned, 2);
        this.start();
        AsyncPlayerPreLoginEvent first = this.loginEvent(banned);

        this.service.onAsyncPlayerPreLoginEvent(first);

        assertEquals(Result.KICK_BANNED, first.getLoginResult());
        assertEquals("BAN 2 minutes reason\n\nJOIN 2", first.getKickMessage());
        assertTrue(this.service.isDeathBanned(banned));
        assertEquals(2, this.lives.stored(banned));

        AsyncPlayerPreLoginEvent second = this.loginEvent(banned);

        this.service.onAsyncPlayerPreLoginEvent(second);

        assertEquals(Result.ALLOWED, second.getLoginResult());
        assertEquals(1, this.lives.stored(banned));
        assertFalse(this.service.isDeathBanned(banned));
        assertNull(this.service.getDeathban(banned));
        assertTrue(this.server.asyncTasks.isEmpty());
        assertTrue(this.repository.saved.isEmpty());

        AsyncPlayerPreLoginEvent third = this.loginEvent(banned);
        this.service.onAsyncPlayerPreLoginEvent(third);

        assertEquals(Result.ALLOWED, third.getLoginResult());
        assertEquals("", third.getKickMessage());
        assertEquals(1, this.lives.stored(banned));
    }

    private Deathban ban(long bannedUntil, String reason) {
        Deathban deathban = new Deathban();
        deathban.setBannedUntil(bannedUntil);
        deathban.setReason(reason);
        deathban.setLocation("loc");
        return deathban;
    }

    private AsyncPlayerPreLoginEvent loginEvent(UUID uuid) {
        try {
            return new AsyncPlayerPreLoginEvent("Victim", InetAddress.getByName("127.0.0.1"), uuid);
        } catch(java.net.UnknownHostException error) {
            throw new IllegalStateException(error);
        }
    }
}
