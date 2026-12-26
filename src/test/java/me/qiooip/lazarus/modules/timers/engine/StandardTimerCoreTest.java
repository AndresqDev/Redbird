package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.TimersService;
import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import me.qiooip.lazarus.modules.timers.api.TimersPurgeType;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StandardTimerCoreTest {

    private TimersTestFixture fixture;
    private TimersService service;
    private UUID uuid;
    private Player player;
    private Location location;

    @BeforeEach
    void setUp() {
        this.fixture = new TimersTestFixture();
        this.service = this.fixture.newService();
        this.uuid = UUID.randomUUID();
        this.player = TimersTestFixture.player(this.uuid);
        this.location = mock(Location.class);
        when(this.player.getLocation()).thenReturn(this.location);
        this.fixture.players.online.put(this.uuid, this.player);
    }

    @Test
    void appleAndGappleUseConfigDelaysMessagesFormatsAndPlaceholders() {
        AppleTimerCore apple = this.service.appleTimer();
        GAppleTimerCore gapple = this.service.gAppleTimer();
        assertEquals(30, apple.delay());
        assertEquals(TimersTimeFormat.MILLIS_TO_MINUTES, apple.format());
        assertEquals(TimersCooldownType.APPLE, apple.lunarCooldownType());
        assertEquals("P:normal-expired", apple.expiryMessage());
        assertEquals("NORMAL_APPLE", apple.placeholder());
        this.fixture.settings.normalGoldenApplePlaceholder = "LIVE";
        assertEquals("LIVE", apple.placeholder());

        apple.activate(this.player);
        this.fixture.executor.advance(10000);
        assertEquals("MILLIS_TO_MINUTES@20000", apple.scoreboardEntry(this.player));
        this.fixture.executor.advance(20000);
        verify(this.player).sendMessage("P:normal-expired");

        assertEquals(60, gapple.delay());
        assertNull(gapple.format());
        assertNull(gapple.lunarCooldownType());
        assertEquals("P:enchanted-expired", gapple.expiryMessage());
        assertEquals("ENCHANTED_APPLE", gapple.placeholder());
        gapple.activate(this.player);
        this.fixture.executor.advance(30000);
        assertEquals("MILLIS_TO_MINUTES@30000", gapple.scoreboardEntry(this.player));
        this.fixture.executor.advance(30000);
        verify(this.player).sendMessage("P:enchanted-expired");
    }

    @Test
    void enderPearlArcherAndCombatTagBehaviors() {
        EnderPearlTimerCore pearl = this.service.enderPearlTimer();
        assertEquals(15, pearl.delay());
        assertEquals(TimersTimeFormat.MILLIS_TO_SECONDS, pearl.format());
        assertEquals(TimersCooldownType.ENDERPEARL, pearl.lunarCooldownType());
        assertEquals("ENDERPEARL", pearl.placeholder());
        pearl.activate(this.player);
        this.fixture.executor.advance(5000);
        assertEquals("MILLIS_TO_SECONDS@10000s", pearl.scoreboardEntry(this.player));
        this.fixture.executor.advance(10000);
        verify(this.player).sendMessage("P:pearl-expired");

        ArcherTagTimerCore archer = this.service.archerTagTimer();
        assertEquals("ARCHER", archer.placeholder());
        archer.activate(this.player);
        this.fixture.executor.advance(4000);
        archer.activate(this.player);
        assertEquals(1, this.fixture.events.cancels.size());
        assertEquals(3, this.fixture.events.activations.size());
        this.fixture.executor.advance(10000);
        assertEquals(1, this.fixture.scoreboard.playerUpdates.size());
        assertEquals(this.player, this.fixture.scoreboard.playerUpdates.get(0).player);
        assertFalse(this.fixture.scoreboard.playerUpdates.get(0).lunarOnly);
        verify(this.player).sendMessage("P:archer-expired");

        CombatTagTimerCore combat = this.service.combatTagTimer();
        assertEquals(TimersCooldownType.COMBAT_TAG, combat.lunarCooldownType());
        combat.activate(this.player);
        this.fixture.executor.advance(20000);
        assertEquals(TimersGlassType.SPAWN_WALL, this.fixture.glass.calls.get(0).type);
        assertEquals(this.player, this.fixture.glass.calls.get(0).player);
        verify(this.player).sendMessage("P:combat-expired");

        combat.activate(this.player, 5);
        combat.cancel(this.uuid);
        assertEquals(1, this.fixture.glass.calls.size());
        combat.cancel(this.player);
        assertEquals(2, this.fixture.glass.calls.size());
        assertEquals(TimersGlassType.SPAWN_WALL, this.fixture.glass.calls.get(1).type);
        combat.cancel(this.player);
        assertEquals(3, this.fixture.glass.calls.size());
    }

    @Test
    void teleportTimersRunCallbacksAndTeleportsSync() {
        HomeTimerCore home = this.service.homeTimer();
        home.activate(this.player, 5, this.location);
        this.fixture.executor.advance(5000);
        assertEquals(1, this.fixture.scheduler.syncTasks.size());
        assertTrue(this.fixture.teleport.calls.isEmpty());
        this.fixture.scheduler.runSyncAll();
        assertEquals(1, this.fixture.teleport.calls.size());
        assertEquals(this.location, this.fixture.teleport.calls.get(0).location);
        verify(this.player).sendMessage("F:home-teleported");
        assertEquals("HOME", home.placeholder());
        assertEquals("MILLIS_TO_SECONDS@0s", home.scoreboardEntry(this.player));

        StuckTimerCore stuck = this.service.stuckTimer();
        stuck.activate(this.player, this.location);
        this.fixture.executor.advance(12000);
        this.fixture.scheduler.runSyncAll();
        assertEquals(2, this.fixture.teleport.calls.size());
        assertEquals("F:stuck-teleported", stuck.expiryMessage());
        stuck.cancel(this.player);
        assertEquals(1, this.fixture.factions.stuckRemovals.size());
        stuck.cancel(this.uuid);
        assertEquals(1, this.fixture.factions.stuckRemovals.size());
        assertEquals("STUCK", stuck.placeholder());

        TeleportTimerCore teleport = this.service.teleportTimer();
        teleport.activate(this.player, 4, this.location);
        this.fixture.executor.advance(4000);
        this.fixture.scheduler.runSyncAll();
        assertEquals(3, this.fixture.teleport.calls.size());
        verify(this.player).sendMessage("P:spawn-teleported");

        AtomicBoolean ran = new AtomicBoolean();
        teleport.activate(this.player, 4, this.location, () -> ran.set(true));
        this.fixture.executor.advance(4000);
        this.fixture.scheduler.runSyncAll();
        assertEquals(4, this.fixture.teleport.calls.size());
        assertTrue(ran.get());
        assertEquals("TELEPORT", teleport.placeholder());
    }

    @Test
    void logoutRunsPortOnSyncAtExpiry() {
        LogoutTimerCore logout = this.service.logoutTimer();
        assertEquals(TimersCooldownType.LOGOUT, logout.lunarCooldownType());
        assertEquals("LOGOUT", logout.placeholder());
        logout.activate(this.player);
        this.fixture.executor.advance(5000);
        assertTrue(this.fixture.logout.logouts.isEmpty());
        assertEquals(1, this.fixture.scheduler.syncTasks.size());
        this.fixture.scheduler.runSyncAll();
        assertEquals(1, this.fixture.logout.logouts.size());
        assertEquals(this.player, this.fixture.logout.logouts.get(0));
    }

    @Test
    void saleAndKeySaleBroadcastOnExpiryAndExposePlaceholders() {
        SaleTimerCore sale = this.service.saleTimer();
        KeySaleTimerCore keySale = this.service.keySaleTimer();
        assertEquals("sale-finished-Store", sale.expiryMessage());
        assertEquals("sale-finished-Key", keySale.expiryMessage());
        assertEquals("SALE", sale.placeholder());
        assertEquals("KEYSALE", keySale.placeholder());
        this.fixture.settings.salePlaceholder = "S2";
        assertEquals("S2", sale.placeholder());

        sale.activate(50);
        keySale.activate(60);
        this.fixture.executor.advance(10000);
        assertEquals("MILLIS_TO_MINUTES@40000", sale.scoreboardEntry());
        this.fixture.executor.advance(40000);
        assertEquals("sale-finished-Store", this.fixture.broadcasts.messages.get(0));
        assertFalse(sale.isActive());
        this.fixture.executor.advance(10000);
        assertEquals("sale-finished-Key", this.fixture.broadcasts.messages.get(1));
        assertFalse(keySale.isActive());
    }

    @Test
    void sotwExpiryRunsGamesScoreboardAndBroadcastAndPlaceholderDependsOnPlayer() {
        SotwTimerCore sotw = this.service.sotwTimer();
        assertEquals(180, sotw.delay());
        sotw.activate(30);
        this.fixture.games.sotwEnabled.put(this.uuid, true);
        assertEquals("SOTW_ENABLED", sotw.placeholder(this.player));
        this.fixture.games.sotwEnabled.put(this.uuid, false);
        assertEquals("SOTW", sotw.placeholder(this.player));
        this.fixture.settings.sotwPlaceholder = "S2";
        assertEquals("S2", sotw.placeholder(this.player));

        this.fixture.executor.advance(30000);
        assertEquals(1, this.fixture.games.showSotwCalls);
        assertEquals(1, this.fixture.scoreboard.onlineUpdates.size());
        assertFalse(this.fixture.scoreboard.onlineUpdates.get(0));
        assertEquals("sotw-ended", this.fixture.broadcasts.messages.get(0));
        assertFalse(sotw.isActive());

        sotw.activate(0);
        assertFalse(sotw.isActive());
        sotw.activate(30);
        sotw.cancel();
        assertFalse(sotw.isActive());
    }

    @Test
    void eotwWithSenderActsLocallyWhileDirectActivateLosesCallback() {
        EotwTimerCore eotw = this.service.eotwTimer();
        assertEquals(TimersTimeFormat.MILLIS_TO_MINUTES, eotw.format());
        eotw.activateEotw(45);
        assertEquals("MILLIS_TO_MINUTES@45000", eotw.scoreboardEntry());
        this.fixture.executor.advance(45000);
        assertEquals(1, this.fixture.games.startEotwDelays.size());
        assertEquals(45, this.fixture.games.startEotwDelays.get(0));
        assertEquals("EOTW", eotw.placeholder());

        eotw.activate(30);
        this.fixture.executor.advance(30000);
        assertEquals(1, this.fixture.games.startEotwDelays.size());
    }

    @Test
    void purgeInitialAndPurgeTimerTypesAndCallbacks() {
        PurgeTimerCore purge = this.service.purgeTimer();
        purge.activatePurge(TimersPurgeType.INITIAL_DELAY, 10, 60);
        assertTrue(purge.isPurgeActive(TimersPurgeType.INITIAL_DELAY));
        assertFalse(purge.isPurgeActive(TimersPurgeType.PURGE_TIMER));
        assertEquals("PURGE_START", purge.placeholder());
        this.fixture.executor.advance(10000);
        assertEquals(1, this.fixture.games.startPurgeDurations.size());
        assertEquals(60, this.fixture.games.startPurgeDurations.get(0));
        assertFalse(purge.isActive());

        purge.activatePurge(TimersPurgeType.PURGE_TIMER, 20, -1);
        assertTrue(purge.isPurgeActive(TimersPurgeType.PURGE_TIMER));
        assertEquals("PURGE", purge.placeholder());
        this.fixture.executor.advance(20000);
        assertEquals("purge-ended", this.fixture.broadcasts.messages.get(0));
        assertFalse(purge.isActive());

        purge.activatePurge(TimersPurgeType.INITIAL_DELAY, 0, 30);
        assertFalse(purge.isActive());
        assertFalse(purge.isPurgeActive(TimersPurgeType.INITIAL_DELAY));
        assertEquals("PURGE_START", purge.placeholder());
    }

    @Test
    void archerAndCombatTagReactivationAndZeroDelayQuirks() {
        ArcherTagTimerCore archer = this.service.archerTagTimer();
        archer.activate(this.player);
        archer.activate(this.player.getUniqueId());
        assertTrue(archer.isActive(this.player));
        assertEquals(1, this.fixture.events.cancels.size());
        archer.activate(this.player.getUniqueId(), 0);
        assertTrue(archer.isActive(this.player));
        assertEquals(1, this.fixture.events.cancels.size());

        CombatTagTimerCore combat = this.service.combatTagTimer();
        combat.activate(this.player);
        combat.activate(this.player.getUniqueId(), 0);
        assertFalse(combat.isActive(this.player));
        assertEquals(2, this.fixture.events.cancels.size());
    }
}
