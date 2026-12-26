package me.qiooip.lazarus.modules.timers;

import me.qiooip.lazarus.abilities.AbilityType;
import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.lunarclient.cooldown.CooldownType;
import me.qiooip.lazarus.modules.timers.support.FakeTimersFaction;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.AppleTimer;
import me.qiooip.lazarus.timer.scoreboard.EotwTimer;
import me.qiooip.lazarus.timer.scoreboard.PurgeTimer;
import me.qiooip.lazarus.timer.scoreboard.SotwTimer;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;
import me.qiooip.lazarus.utils.StringUtils.FormatType;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TimerManagerFacadeTest {

    private Object oldInstance;
    private TimersTestFixture fixture;
    private TimersModule module;
    private TimerManager manager;

    @BeforeEach
    void setUp() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        this.oldInstance = field.get(null);
        this.fixture = new TimersTestFixture();
        this.module = this.fixture.newModule();
        this.manager = TimerManager.attach(this.module);
        this.module.start();
    }

    @AfterEach
    void tearDown() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, this.oldInstance);
    }

    @Test
    void managerHasNoAutoAttachedConstructor() {
        assertThrows(NoSuchMethodException.class, () -> TimerManager.class.getDeclaredConstructor());
    }

    @Test
    void managerExposesFacadeTimersAndMetadata() {
        assertSame(this.manager, TimerManager.getInstance());
        AppleTimer apple = this.manager.getAppleTimer();
        assertNotNull(apple);
        assertEquals("AppleTimer", apple.getName());
        assertEquals(30, apple.getDelay());
        assertTrue(apple.isPersistable());
        assertEquals(FormatType.MILLIS_TO_MINUTES, apple.getFormat());
        assertEquals(CooldownType.APPLE, apple.getLunarCooldownType());
        assertEquals("P:normal-expired", apple.getExpiryMessage());
        assertNull(this.manager.getGAppleTimer().getFormat());
        assertNull(this.manager.getGAppleTimer().getLunarCooldownType());
        assertEquals(CooldownType.COMBAT_TAG, this.manager.getCombatTagTimer().getLunarCooldownType());
        assertEquals(CooldownType.STUCK, this.manager.getStuckTimer().getLunarCooldownType());
        assertEquals("Custom", this.manager.getCustomTimer().getName());
        assertNull(this.manager.getExecutor());
        assertNull(this.manager.getTimersFile());
        assertEquals(13, this.manager.getScoreboardTimers().size());
        assertSame(this.manager.getAppleTimer(), this.manager.getTimerByName("AppleTimer"));
        assertNull(this.manager.getTimerByName("Unknown"));
    }

    @Test
    void scoreboardTimersListReflectsServiceStateAndLegacyTypes() {
        assertEquals(13, this.manager.getScoreboardTimers().size());
        ScoreboardTimer first = this.manager.getScoreboardTimers().get(0);
        assertSame(this.manager.getSaleTimer(), first);
        assertTrue(this.manager.getScoreboardTimers().get(2) instanceof SotwTimer);
        assertTrue(this.manager.getScoreboardTimers().get(3) instanceof EotwTimer);
        assertTrue(this.manager.getScoreboardTimers().get(4) instanceof PurgeTimer);
        assertTrue(this.manager.getScoreboardTimers().get(0) instanceof SystemTimer);
        assertTrue(this.manager.getScoreboardTimers().get(5) instanceof PlayerTimer);
        this.manager.disable();
        assertTrue(this.manager.getScoreboardTimers().isEmpty());
    }

    @Test
    void playerTimerFacadesDelegateAndScoreboardEntries() {
        UUID uuid = UUID.randomUUID();
        Player player = TimersTestFixture.player(uuid);
        this.fixture.players.online.put(uuid, player);
        AppleTimer apple = this.manager.getAppleTimer();
        apple.activate(player);
        this.fixture.executor.advance(10000);
        assertEquals("MILLIS_TO_MINUTES@20000", apple.getScoreboardEntry(player));
        assertTrue(apple.isActive(player));
        apple.cancel(player);
        assertFalse(apple.isActive(player));
        assertEquals("NORMAL_APPLE", apple.getPlaceholder());
        this.fixture.settings.normalGoldenApplePlaceholder = "LIVE";
        assertEquals("LIVE", apple.getPlaceholder());

        this.manager.getGlobalAbilitiesTimer().activate(player);
        this.fixture.executor.advance(5000);
        assertEquals("MILLIS_TO_SECONDS@20000s", this.manager.getGlobalAbilitiesTimer().getScoreboardEntry(player));
        this.manager.getGlobalAbilitiesTimer().cancel(player);

        this.manager.getEnderPearlTimer().activate(player);
        assertEquals("ENDERPEARL", this.manager.getEnderPearlTimer().getPlaceholder());
        assertEquals("MILLIS_TO_SECONDS@15000s", this.manager.getEnderPearlTimer().getScoreboardEntry(player));
        this.manager.getEnderPearlTimer().cancel(player);

        this.manager.getCombatTagTimer().activate(player);
        this.fixture.executor.advance(1000);
        assertEquals("MILLIS_TO_MINUTES@19000", this.manager.getCombatTagTimer().getScoreboardEntry(player));
        this.manager.getCombatTagTimer().cancel(player);
        assertEquals("COMBAT", this.manager.getCombatTagTimer().getPlaceholder());
        assertEquals("ARCHER", this.manager.getArcherTagTimer().getPlaceholder());
        assertEquals("HOME", this.manager.getHomeTimer().getPlaceholder());
        assertEquals("STUCK", this.manager.getStuckTimer().getPlaceholder());
        assertEquals("TELEPORT", this.manager.getTeleportTimer().getPlaceholder());
        assertEquals("LOGOUT", this.manager.getLogoutTimer().getPlaceholder());
    }

    @Test
    void systemAndPurgeTimerFacadesDelegateCallbacksAndPlaceholders() {
        PurgeTimer purge = this.manager.getPurgeTimer();
        purge.activate(PurgeTimer.PurgeTimerType.INITIAL_DELAY, 5, 30);
        assertEquals("PURGE_START", purge.getPlaceholder());
        assertTrue(purge.isActive(PurgeTimer.PurgeTimerType.INITIAL_DELAY));
        this.fixture.executor.advance(5000);
        assertEquals(30, this.fixture.games.startPurgeDurations.get(0));
        purge.activate(PurgeTimer.PurgeTimerType.PURGE_TIMER, 5, -1);
        assertEquals("PURGE", purge.getPlaceholder());
        this.fixture.executor.advance(5000);
        assertEquals("purge-ended", this.fixture.broadcasts.messages.get(0));
        assertFalse(purge.isActive());

        EotwTimer eotw = this.manager.getEotwTimer();
        CommandSender sender = mock(CommandSender.class);
        eotw.activate(sender, 4);
        assertEquals("EOTW", eotw.getPlaceholder());
        this.fixture.executor.advance(4000);
        assertEquals(4, this.fixture.games.startEotwDelays.get(0));
        assertEquals("MILLIS_TO_MINUTES@0", eotw.getScoreboardEntry());

        SotwTimer sotw = this.manager.getSotwTimer();
        UUID uuid = UUID.randomUUID();
        Player player = TimersTestFixture.player(uuid);
        this.fixture.games.sotwEnabled.put(uuid, true);
        assertEquals("SOTW_ENABLED", sotw.getPlaceholder(player));
        sotw.activate(3);
        this.fixture.executor.advance(3000);
        assertEquals(1, this.fixture.games.showSotwCalls);
        assertEquals("sotw-ended", this.fixture.broadcasts.messages.get(1));
    }

    @Test
    void pvpProtFacadeDelegatesAllOperations() {
        UUID uuid = UUID.randomUUID();
        Player player = TimersTestFixture.player(uuid);
        Location location = mock(Location.class);
        when(player.getLocation()).thenReturn(location);
        this.fixture.players.online.put(uuid, player);
        this.fixture.claims.locationResults.put(location, true);
        this.manager.getPvpProtTimer().activate(player, 10, location);
        assertTrue(this.manager.getPvpProtTimer().isActive(player));
        assertEquals("MILLIS_TO_MINUTES@10000", this.manager.getPvpProtTimer().getTimeLeft(player));
        this.fixture.claims.locationResults.put(location, false);
        this.manager.getPvpProtTimer().pause(player, false, location);
        assertTrue(this.manager.getPvpProtTimer().isActive(player));
        this.manager.getPvpProtTimer().pause(player, true);
        assertEquals(1, this.fixture.events.cancels.size());
        this.manager.getPvpProtTimer().cancel(player);
        assertFalse(this.manager.getPvpProtTimer().isActive(player));
        this.fixture.claims.locationResults.put(location, true);
        this.manager.getPvpProtTimer().activate(player, location);
        assertTrue(this.manager.getPvpProtTimer().isActive(player));
        this.manager.getPvpProtTimer().clearPvpProtections();
        assertFalse(this.manager.getPvpProtTimer().isActive(player));
        assertEquals("PVPPROT", this.manager.getPvpProtTimer().getPlaceholder());
        assertEquals("PVPPROT", this.manager.getPvpProtTimer().getPlaceholder());
    }

    @Test
    void abilityWarmupCooldownAndCustomFacadesDelegate() {
        UUID uuid = UUID.randomUUID();
        Player player = TimersTestFixture.player(uuid);
        this.fixture.players.online.put(uuid, player);
        this.manager.getAbilitiesTimer().activate(player, AbilityType.RAGE, 20, "ended");
        assertTrue(this.manager.getAbilitiesTimer().isActive(player, AbilityType.RAGE));
        assertEquals(20000L, this.manager.getAbilitiesTimer().getCooldown(player, AbilityType.RAGE));
        assertNotNull(this.manager.getAbilitiesTimer().getActiveAbilities(player));
        assertNotNull(this.manager.getAbilitiesTimer().getDynamicTimeLeft(player, AbilityType.RAGE));
        this.manager.getAbilitiesTimer().cancel(player, AbilityType.RAGE);
        assertFalse(this.manager.getAbilitiesTimer().isActive(player, AbilityType.RAGE));

        PvpClass pvpClass = mock(PvpClass.class);
        when(pvpClass.getName()).thenReturn("Archer");
        this.manager.getPvpClassWarmupTimer().activate(player, 5, pvpClass);
        assertTrue(this.manager.getPvpClassWarmupTimer().isActive(player, "Archer"));
        assertNotNull(this.manager.getPvpClassWarmupTimer().getTimeLeft(player, "Archer"));
        this.fixture.executor.advance(5000);
        this.fixture.scheduler.runSyncAll();
        verify(pvpClass).activateClass(uuid);
        assertEquals("WARMUP", this.manager.getPvpClassWarmupTimer().getPlaceholder());

        this.manager.getCooldownTimer().activate(player, "KEY", 10, "cd");
        assertTrue(this.manager.getCooldownTimer().isActive(player, "KEY"));
        assertEquals(10000L, this.manager.getCooldownTimer().getCooldown(player, "KEY"));
        assertEquals("MILLIS_TO_SECONDS@10000", this.manager.getCooldownTimer().getTimeLeft(player, "KEY"));
        assertEquals("MILLIS_TO_MINUTES@10000", this.manager.getCooldownTimer().getDynamicTimeLeft(player, "KEY"));
        this.manager.getCooldownTimer().cancel(player, "KEY");
        assertFalse(this.manager.getCooldownTimer().isActive(player, "KEY"));

        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn("Admin");
        this.manager.getCustomTimer().activate(sender, new String[] { "start", "Alpha", "&aTimer", "30" }, 30);
        assertEquals(1, this.manager.getCustomTimer().getCustomTimers().size());
        assertEquals("Alpha", this.manager.getCustomTimer().getCustomTimers().get(0).getName());
        PlayerScoreboard scoreboard = mock(PlayerScoreboard.class);
        this.manager.getCustomTimer().handleScoreboardUpdate(scoreboard);
        verify(scoreboard).add("§aTimer ", "MILLIS_TO_MINUTES@30000");
        assertTrue(this.manager.getCustomTimer().cancel(sender, "alpha"));
        assertFalse(this.manager.getCustomTimer().cancel(sender, "alpha"));
        this.manager.getCustomTimer().listActiveTimers(sender);
        verify(sender, atLeastOnce()).sendMessage(anyString());
    }

    @Test
    void factionFacadesDelegateRegenFreezeAndRally() {
        UUID factionId = UUID.randomUUID();
        FakeTimersFaction fakeFaction = new FakeTimersFaction(factionId, 1.0D, 3.0D);
        this.fixture.factions.add(fakeFaction);
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getId()).thenReturn(factionId);

        this.manager.getFactionFreezeTimer().activate(faction, 5);
        assertTrue(this.manager.getFactionFreezeTimer().isActive(factionId));
        assertTrue(this.manager.getFactionFreezeTimer().isActive(faction));
        assertNotNull(this.manager.getFactionFreezeTimer().getCooldown(faction));
        this.fixture.executor.advance(5000);
        assertFalse(this.manager.getFactionFreezeTimer().isActive(factionId));
        assertEquals(1, fakeFaction.messages.size());
        this.fixture.executor.advance(55000);
        this.fixture.scheduler.runAsyncAll();
        assertEquals(1.5D, fakeFaction.dtr(), 0.0001D);

        this.manager.getFactionRallyTimer().activate(faction);
        assertTrue(this.manager.getFactionRallyTimer().isActive(faction));
        this.fixture.executor.advance(40000);
        assertTrue(fakeFaction.rallyCleared);
        assertEquals(2, fakeFaction.messages.size());
        assertFalse(this.manager.getFactionRallyTimer().isActive(factionId));

        this.manager.getFactionFreezeTimer().activate(faction);
        this.manager.getFactionRallyTimer().activate(factionId);
        assertTrue(this.manager.getFactionFreezeTimer().isActive(factionId));
        assertTrue(this.manager.getFactionRallyTimer().isActive(factionId));
        this.manager.getFactionFreezeTimer().cancel(faction);
        this.manager.getFactionRallyTimer().cancel(faction);
        assertFalse(this.manager.getFactionFreezeTimer().isActive(factionId));
        assertFalse(this.manager.getFactionRallyTimer().isActive(factionId));
    }

    @Test
    void deleteAllTimersDelegatesAndDisablesModuleOnManagerDisable() {
        this.manager.deleteAllTimers();
        assertFalse(this.manager.getSaleTimer().isActive());
        assertEquals(1, this.fixture.persistence.resetCalls);
        assertTrue(this.fixture.log.messages.contains("- &cCleared &e16 &ccooldown timers."));
        this.manager.disable();
        assertTrue(this.fixture.executor.shutdown);
    }

    @Test
    void runtimeTimerInterfacesRemainAssignmentCompatible() {
        Timer timer = this.manager.getPvpProtTimer();
        assertEquals("PvpProtTimer", timer.getName());
        assertTrue(this.manager.getPvpProtTimer() instanceof PlayerTimer);
        assertTrue(this.manager.getSotwTimer() instanceof SystemTimer);
        assertTrue(this.manager.getSotwTimer() instanceof ScoreboardTimer);
    }
}
