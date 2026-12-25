package me.qiooip.lazarus.modules.rankannouncer.bukkit;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncement;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerMessages;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerPlayers;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerScheduler;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncerSettings;
import me.qiooip.lazarus.modules.rankannouncer.support.FakeRankAnnouncements;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RankAnnouncerServiceTest {

    private FakeRankAnnouncerSettings settings;
    private FakeRankAnnouncements announcements;
    private FakeRankAnnouncerScheduler scheduler;
    private FakeRankAnnouncerPlayers players;
    private FakeRankAnnouncerMessages messages;
    private RankAnnouncerService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeRankAnnouncerSettings();
        this.announcements = new FakeRankAnnouncements();
        this.scheduler = new FakeRankAnnouncerScheduler();
        this.players = new FakeRankAnnouncerPlayers();
        this.messages = new FakeRankAnnouncerMessages();
        this.service = new RankAnnouncerService(this.settings, this.announcements,
            this.scheduler, this.players, this.messages);
    }

    @Test
    void disabledModeDoesNotLoadScheduleOrBecomeActive() {
        this.settings.enabled = false;
        this.service.start();
        assertFalse(this.service.isActive());
        assertEquals(0, this.announcements.loadCalls);
        assertTrue(this.scheduler.later.isEmpty());
        this.service.announceNow();
        assertEquals(0, this.players.calls);
        this.service.stop();
        assertFalse(this.service.isActive());
    }

    @Test
    void startLoadsAndSchedulesSetupAtTenTicksAndStopCancelsTimer() {
        RankAnnouncement supreme = new RankAnnouncement("perm.supreme", "§5Supreme ");
        this.announcements.data.add(supreme);
        this.settings.intervalSeconds = 7;
        this.service.start();
        assertTrue(this.service.isActive());
        assertEquals(1, this.announcements.loadCalls);
        assertEquals(1, this.scheduler.later.size());
        FakeRankAnnouncerScheduler.Delayed delayed = this.scheduler.later.get(0);
        assertEquals(10L, delayed.delayTicks);
        assertFalse(delayed.handle.cancelled);

        delayed.action.run();
        assertEquals(1, this.scheduler.timers.size());
        FakeRankAnnouncerScheduler.Timer timer = this.scheduler.timers.get(0);
        assertEquals(0L, timer.delayTicks);
        assertEquals(140L, timer.periodTicks);
        assertEquals(0, this.players.calls);

        this.service.stop();
        assertTrue(timer.handle.cancelled);
        assertEquals(1, timer.handle.cancelCalls);
        assertFalse(this.service.isActive());
        this.service.stop();
        assertEquals(1, timer.handle.cancelCalls);
        this.service.announceNow();
        assertEquals(0, this.players.calls);
    }

    @Test
    void announcementJoinsEligibleNonOpPlayersInRankOrderAndSendsLines() {
        this.announcements.data.add(new RankAnnouncement("perm.supreme", "§5Supreme "));
        this.announcements.data.add(new RankAnnouncement("perm.ruby", "§cRuby "));
        Player admin = mock(Player.class);
        Player alice = mock(Player.class);
        Player bob = mock(Player.class);
        Player noPerm = mock(Player.class);
        when(admin.getName()).thenReturn("Admin");
        when(alice.getName()).thenReturn("Alice");
        when(bob.getName()).thenReturn("Bob");
        when(noPerm.getName()).thenReturn("NoPerm");
        when(admin.isOp()).thenReturn(true);
        when(admin.hasPermission("perm.supreme")).thenReturn(true);
        when(alice.hasPermission("perm.supreme")).thenReturn(true);
        when(alice.hasPermission("perm.ruby")).thenReturn(false);
        when(bob.hasPermission("perm.supreme")).thenReturn(false);
        when(bob.hasPermission("perm.ruby")).thenReturn(true);
        when(noPerm.hasPermission(anyString())).thenReturn(false);
        this.players.players.addAll(Arrays.asList(admin, alice, noPerm, bob));

        this.service.start();
        this.scheduler.later.get(0).action.run();
        this.scheduler.timers.get(0).action.run();

        verify(admin).sendMessage("Online: §5Supreme Alice, §cRuby Bob");
        verify(admin).sendMessage("second");
        verify(alice).sendMessage("Online: §5Supreme Alice, §cRuby Bob");
        verify(alice).sendMessage("second");
        verify(bob).sendMessage("Online: §5Supreme Alice, §cRuby Bob");
        verify(bob).sendMessage("second");
        verify(noPerm).sendMessage("Online: §5Supreme Alice, §cRuby Bob");
        assertEquals(3, this.players.calls);
    }

    @Test
    void emptyDonatorListSendsNothingAndAnnounceNowUsesActiveData() {
        this.announcements.data.add(new RankAnnouncement("perm.ruby", "§cRuby "));
        Player player = mock(Player.class);
        when(player.hasPermission("perm.ruby")).thenReturn(false);
        this.players.players.add(player);
        this.service.start();
        this.service.announceNow();
        verify(player, never()).sendMessage(anyString());

        when(player.hasPermission("perm.ruby")).thenReturn(true);
        when(player.getName()).thenReturn("Ruby");
        this.service.announceNow();
        verify(player).sendMessage("Online: §cRuby Ruby");
        verify(player).sendMessage("second");
        this.service.stop();
        when(player.hasPermission("perm.ruby")).thenReturn(false);
        this.service.announceNow();
        verify(player, times(2)).sendMessage(anyString());
    }

    @Test
    void multiplePlayersSamePermissionUseDelimiterAndUnknownOnlineRebuildPerLine() {
        this.announcements.data.add(new RankAnnouncement("perm.ruby", "R:"));
        this.messages.lines = Arrays.asList("a:<donators>", "b:<donators>");
        Player first = mock(Player.class);
        Player second = mock(Player.class);
        when(first.isOp()).thenReturn(false);
        when(second.isOp()).thenReturn(false);
        when(first.hasPermission("perm.ruby")).thenReturn(true);
        when(second.hasPermission("perm.ruby")).thenReturn(true);
        when(first.getName()).thenReturn("A");
        when(second.getName()).thenReturn("B");
        this.players.players.addAll(Arrays.asList(first, second));
        this.service.start();
        this.service.announceNow();
        verify(first).sendMessage("a:R:A, R:B");
        verify(first).sendMessage("b:R:A, R:B");
        verify(second).sendMessage("a:R:A, R:B");
        verify(second).sendMessage("b:R:A, R:B");
        assertEquals(3, this.players.calls);
    }
}
