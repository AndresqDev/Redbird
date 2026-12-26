package me.qiooip.lazarus.modules.display.scoreboard;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionDtrChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRelationChangeEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent.LeaveReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakeDisplayClaims;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayGames;
import me.qiooip.lazarus.modules.display.support.FakeDisplayLunar;
import me.qiooip.lazarus.modules.display.support.FakeDisplayNms;
import me.qiooip.lazarus.modules.display.support.FakeDisplayProfiles;
import me.qiooip.lazarus.modules.display.support.FakeDisplayScheduler;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.FakeDisplayStaff;
import me.qiooip.lazarus.modules.display.support.FakePlayerScoreboard;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardAbilities;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardMessages;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardPvpClass;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSettings;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSotw;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardTimers;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardUpdater;
import me.qiooip.lazarus.modules.display.support.RecordingDisplayListeners;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScoreboardServiceTest {

    private FakeDisplayServer server;
    private FakeDisplayScheduler scheduler;
    private FakeDisplayNms nms;
    private FakeScoreboardMessages messages;
    private FakeDisplayFactions factions;
    private FakeScoreboardUpdater customUpdater;
    private RecordingDisplayListeners listeners;
    private ScoreboardService service;
    private Player player;

    @BeforeEach
    void setUp() {
        this.server = new FakeDisplayServer();
        this.scheduler = new FakeDisplayScheduler();
        this.nms = new FakeDisplayNms();
        this.messages = new FakeScoreboardMessages();
        this.factions = new FakeDisplayFactions();
        this.customUpdater = new FakeScoreboardUpdater();
        this.listeners = new RecordingDisplayListeners();

        this.service = new ScoreboardService(
            new FakeScoreboardSettings(),
            this.messages,
            this.server,
            this.scheduler,
            this.nms,
            new FakeDisplayFormatting(),
            this.factions,
            new FakeDisplayClaims(),
            new FakeDisplayStaff(),
            new FakeDisplayProfiles(),
            new FakeScoreboardTimers(),
            new FakeScoreboardAbilities(),
            new FakeScoreboardPvpClass(),
            new FakeScoreboardSotw(),
            new FakeDisplayGames(),
            new FakeDisplayLunar(),
            this.listeners);

        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(this.player.getName()).thenReturn("Alice");
    }

    private FakePlayerScoreboard fakeScoreboardFor(Player target) {
        FakePlayerScoreboard scoreboard = new FakePlayerScoreboard();
        this.nms.scoreboard = scoreboard;
        this.service.loadScoreboard(target);
        return scoreboard;
    }

    @Test
    void startSchedulesOnlineLoadAndRegistersListenerExactlyOnce() {
        this.server.online.add(this.player);
        FakePlayerScoreboard scoreboard = new FakePlayerScoreboard();
        this.nms.scoreboard = scoreboard;

        this.service.start();
        this.service.start();

        assertEquals(1, this.scheduler.syncTasks.size());
        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));
        assertEquals(1, this.scheduler.delayedTasks.size());
        assertEquals(10L, this.scheduler.delayedTasks.get(0).delayTicks);

        this.scheduler.runSync();

        assertEquals(Collections.singletonList(this.player), this.nms.scoreboardRequests);
        assertEquals(1, scoreboard.tabRelationCalls.size());
        assertEquals(this.server.online, scoreboard.tabRelationCalls.get(0));
        assertSame(scoreboard, this.service.getPlayerScoreboard(this.player));
        assertSame(scoreboard, this.service.getPlayerScoreboard(this.player.getUniqueId()));
    }

    @Test
    void loadUpdatesExistingScoreboardsAndRemovesOnQuit() {
        Player other = mock(Player.class);
        when(other.getUniqueId()).thenReturn(UUID.randomUUID());
        when(other.getName()).thenReturn("Other");
        FakePlayerScoreboard first = new FakePlayerScoreboard();
        FakePlayerScoreboard second = new FakePlayerScoreboard();
        this.nms.scoreboard = first;
        this.service.loadScoreboard(other);
        this.nms.scoreboard = second;

        this.service.loadScoreboard(this.player);

        assertTrue(first.calls.contains("updateRelation:Alice"));
        assertEquals(2, this.service.getScoreboards().size());

        this.scheduler.asyncTasks.clear();
        PlayerQuitEvent quit = new PlayerQuitEvent(this.player, "");
        this.service.onPlayerQuit(quit);
        assertEquals(1, this.scheduler.asyncTasks.size());

        this.scheduler.runAsync();
        assertTrue(second.unregistered);
        assertNull(this.service.getPlayerScoreboard(this.player));
        this.service.removeScoreboard(this.player);
    }

    @Test
    void joinEventLoadsThroughBukkitExecutorAndStaffToggleUsesMessages() {
        PlayerJoinEvent join = new PlayerJoinEvent(this.player, "");
        FakePlayerScoreboard scoreboard = new FakePlayerScoreboard();
        this.nms.scoreboard = scoreboard;

        this.service.onPlayerJoin(join);

        assertSame(scoreboard, this.service.getPlayerScoreboard(this.player));

        assertTrue(this.service.isStaffSb(this.player));
        this.service.toggleStaffScoreboard(this.player);
        assertFalse(this.service.isStaffSb(this.player));
        verify(this.player).sendMessage("disabled-message");
        assertTrue(this.service.getStaffSb().contains(this.player.getUniqueId()));

        this.service.toggleStaffScoreboard(this.player);
        assertTrue(this.service.isStaffSb(this.player));
        verify(this.player).sendMessage("enabled-message");
        assertFalse(this.service.getStaffSb().contains(this.player.getUniqueId()));
    }

    @Test
    void setUpdaterReplacesAndDisableCancelsClearsButKeepsStaffSet() {
        FakePlayerScoreboard scoreboard = this.fakeScoreboardFor(this.player);
        this.service.setUpdater(this.customUpdater);
        FakeScoreboardUpdater replacement = new FakeScoreboardUpdater();
        this.service.setUpdater(replacement);
        assertTrue(this.customUpdater.cancelled);
        assertSame(replacement, this.service.getUpdater());

        this.service.toggleStaffScoreboard(this.player);
        assertTrue(this.service.getStaffSb().contains(this.player.getUniqueId()));

        this.service.start();
        this.service.stop();
        this.service.stop();

        assertTrue(replacement.cancelled);
        assertTrue(scoreboard.unregistered);
        assertTrue(this.service.getScoreboards().isEmpty());
        assertTrue(this.service.getStaffSb().contains(this.player.getUniqueId()));
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void updateTabRelationsOverloadsRunAsyncAndUseCurrentScoreboards() {
        Player other = mock(Player.class);
        when(other.getUniqueId()).thenReturn(UUID.randomUUID());
        when(other.getName()).thenReturn("Other");
        FakePlayerScoreboard first = this.fakeScoreboardFor(this.player);
        FakePlayerScoreboard second = this.fakeScoreboardFor(other);
        this.scheduler.asyncTasks.clear();

        this.service.updateTabRelations(this.player, true);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();

        assertTrue(first.lunarOnlyCalls.get(first.lunarOnlyCalls.size() - 1));
        assertTrue(second.lunarOnlyCalls.get(second.lunarOnlyCalls.size() - 1));

        this.service.updateTabRelations(Arrays.asList(this.player, other), false);
        this.scheduler.runAsync();

        assertEquals(2, first.tabRelationCalls.get(first.tabRelationCalls.size() - 1).size());
        assertEquals(2, second.tabRelationCalls.get(second.tabRelationCalls.size() - 1).size());

        this.service.updateTabRelations(Collections.singletonList(other),
            Collections.singletonList(this.player), true);
        this.scheduler.runAsync();

        assertEquals(1, second.tabRelationCalls.get(second.tabRelationCalls.size() - 1).size());
        assertSame(this.player, second.tabRelationCalls.get(second.tabRelationCalls.size() - 1).get(0));
        assertTrue(second.lunarOnlyCalls.get(second.lunarOnlyCalls.size() - 1));
    }

    @Test
    void factionEventsScheduleExpectedAsyncUpdatesAndSkipDisbandLeaveReason() {
        FakePlayerScoreboard scoreboard = this.fakeScoreboardFor(this.player);
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getOnlinePlayers()).thenReturn(new ArrayList<>(Collections.singletonList(this.player)));
        FactionPlayer fplayer = mock(FactionPlayer.class);
        when(fplayer.getPlayer()).thenReturn(this.player);
        this.factions.factions.put(this.player, faction);

        this.scheduler.asyncTasks.clear();
        PlayerJoinFactionEvent join = mock(PlayerJoinFactionEvent.class);
        when(join.getFactionPlayer()).thenReturn(fplayer);
        when(join.getFaction()).thenReturn(faction);
        this.service.onPlayerJoinFaction(join);
        this.drainAsync();

        assertTrue(scoreboard.calls.stream().anyMatch(call -> call.startsWith("tabRelations:")));

        this.scheduler.asyncTasks.clear();
        scoreboard.calls.clear();
        PlayerLeaveFactionEvent leaveDisband = mock(PlayerLeaveFactionEvent.class);
        when(leaveDisband.getReason()).thenReturn(LeaveReason.DISBAND);
        this.service.onPlayerLeaveFaction(leaveDisband);
        assertTrue(this.scheduler.asyncTasks.isEmpty());
        assertTrue(scoreboard.calls.isEmpty());

        PlayerLeaveFactionEvent leave = mock(PlayerLeaveFactionEvent.class);
        when(leave.getReason()).thenReturn(LeaveReason.LEAVE);
        when(leave.getFactionPlayer()).thenReturn(fplayer);
        when(leave.getFaction()).thenReturn(faction);
        this.service.onPlayerLeaveFaction(leave);
        this.drainAsync();

        verify(fplayer, org.mockito.Mockito.atLeastOnce()).getPlayer();

        FactionRenameEvent rename = mock(FactionRenameEvent.class);
        when(rename.getFaction()).thenReturn(faction);
        this.scheduler.asyncTasks.clear();
        scoreboard.calls.clear();
        this.service.onFactionRename(rename);
        this.drainAsync();
        assertTrue(this.scheduler.asyncTasks.isEmpty());

        FactionDtrChangeEvent dtr = mock(FactionDtrChangeEvent.class);
        when(dtr.getFaction()).thenReturn(faction);
        this.scheduler.asyncTasks.clear();
        this.service.onFactionDtrChange(dtr);
        this.drainAsync();

        FactionRelationChangeEvent ally = mock(FactionRelationChangeEvent.class);
        PlayerFaction target = mock(PlayerFaction.class);
        Player allyPlayer = mock(Player.class);
        when(allyPlayer.getUniqueId()).thenReturn(UUID.randomUUID());
        when(allyPlayer.getName()).thenReturn("Ally");
        when(target.getOnlinePlayers()).thenReturn(new ArrayList<>(Collections.singletonList(allyPlayer)));
        when(ally.getFaction()).thenReturn(faction);
        when(ally.getTargetFaction()).thenReturn(target);
        this.scheduler.asyncTasks.clear();
        this.service.onFactionAllyCreate(ally);
        this.drainAsync();
        assertEquals(2, faction.getOnlinePlayers().size());

        FactionDisbandEvent disband = mock(FactionDisbandEvent.class);
        when(disband.getFaction()).thenReturn(faction);
        PlayerFaction allyFaction = mock(PlayerFaction.class);
        when(allyFaction.getOnlinePlayers()).thenReturn(new ArrayList<>(Collections.singletonList(allyPlayer)));
        when(faction.getAlliesAsFactions()).thenReturn(Collections.singletonList(allyFaction));
        this.scheduler.asyncTasks.clear();
        this.service.onFactionDisband(disband);
        this.drainAsync();
    }

    @Test
    void factionRenameIgnoresNonPlayerFactions() {
        FactionRenameEvent rename = mock(FactionRenameEvent.class);
        when(rename.getFaction()).thenReturn(mock(me.qiooip.lazarus.factions.Faction.class));
        this.service.onFactionRename(rename);
        assertTrue(this.scheduler.asyncTasks.isEmpty());
    }

    @Test
    void invisibilityPotionEventOnlyUpdatesPlayersWithInvisibilityId() {
        FakePlayerScoreboard scoreboard = this.fakeScoreboardFor(this.player);
        PotionEffectAddEvent event = mock(PotionEffectAddEvent.class);
        when(event.getEntity()).thenReturn(this.player);
        this.server.potionEffect = new PotionEffect(PotionEffectType.INVISIBILITY, 100, 0);
        this.scheduler.asyncTasks.clear();
        scoreboard.calls.clear();

        this.service.onPotionEffectAdd(event);
        this.drainAsync();
        assertEquals(1, this.scheduler.asyncTasks.size() + scoreboard.calls.size());
        assertTrue(scoreboard.calls.stream().anyMatch(call -> call.startsWith("tabRelations:")));

        LivingEntity nonPlayer = mock(LivingEntity.class);
        PotionEffectAddEvent nonPlayerEvent = mock(PotionEffectAddEvent.class);
        when(nonPlayerEvent.getEntity()).thenReturn(nonPlayer);
        this.scheduler.asyncTasks.clear();
        scoreboard.calls.clear();
        this.service.onPotionEffectAdd(nonPlayerEvent);
        assertTrue(this.scheduler.asyncTasks.isEmpty());

        PotionEffectAddEvent otherEffect = mock(PotionEffectAddEvent.class);
        when(otherEffect.getEntity()).thenReturn(this.player);
        this.server.potionEffect = new PotionEffect(PotionEffectType.SPEED, 100, 0);
        this.service.onPotionEffectAdd(otherEffect);
        assertTrue(this.scheduler.asyncTasks.isEmpty());
    }

    private void drainAsync() {
        while(!this.scheduler.asyncTasks.isEmpty()) {
            this.scheduler.runAsync();
        }
    }
}
