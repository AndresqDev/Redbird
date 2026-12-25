package me.qiooip.lazarus.modules.eotw.bukkit;

import me.qiooip.lazarus.modules.eotw.api.EotwBroadcasts;
import me.qiooip.lazarus.modules.eotw.api.EotwDeathbans;
import me.qiooip.lazarus.modules.eotw.api.EotwFactions;
import me.qiooip.lazarus.modules.eotw.api.EotwKoth;
import me.qiooip.lazarus.modules.eotw.api.EotwKoths;
import me.qiooip.lazarus.modules.eotw.api.EotwMessages;
import me.qiooip.lazarus.modules.eotw.api.EotwPlayers;
import me.qiooip.lazarus.modules.eotw.api.EotwScheduler;
import me.qiooip.lazarus.modules.eotw.api.EotwSettings;
import me.qiooip.lazarus.modules.eotw.api.EotwTimers;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwBroadcasts;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwDeathbans;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwEvents;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwFactions;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwKoths;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwMessages;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwPlayers;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwScheduler;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwSettings;
import me.qiooip.lazarus.modules.eotw.support.FakeEotwTimers;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EotwServiceTest {

    private FakeEotwSettings settings;
    private FakeEotwKoths koths;
    private FakeEotwFactions factions;
    private FakeEotwDeathbans deathbans;
    private FakeEotwBroadcasts broadcasts;
    private FakeEotwTimers timers;
    private FakeEotwPlayers players;
    private FakeEotwScheduler scheduler;
    private FakeEotwEvents events;
    private FakeEotwMessages messages;
    private EotwService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeEotwSettings();
        this.koths = new FakeEotwKoths();
        this.factions = new FakeEotwFactions();
        this.deathbans = new FakeEotwDeathbans();
        this.broadcasts = new FakeEotwBroadcasts();
        this.timers = new FakeEotwTimers();
        this.players = new FakeEotwPlayers();
        this.scheduler = new FakeEotwScheduler();
        this.events = new FakeEotwEvents();
        this.messages = new FakeEotwMessages();
        this.service = new EotwService(this.settings, this.koths, this.factions,
            this.deathbans, this.broadcasts, this.timers, this.players, this.scheduler,
            this.events, this.messages);
    }

    @Test
    void lifecycleBindsAndUnbindsListenerIdempotentlyWithoutResettingRunningState() {
        assertFalse(this.service.isActive());
        this.service.start();
        this.service.start();
        assertEquals(1, this.events.bindCalls);
        assertTrue(this.events.bound);

        this.service.startEotw(5);
        assertTrue(this.service.isActive());
        int allRaidableCalls = this.factions.allRaidableCalls.size();
        int broadcastCalls = this.broadcasts.messages.size();

        this.service.stop();
        this.service.stop();
        assertEquals(1, this.events.unbindCalls);
        assertFalse(this.events.bound);
        assertTrue(this.service.isActive());
        assertEquals(allRaidableCalls, this.factions.allRaidableCalls.size());
        assertEquals(broadcastCalls, this.broadcasts.messages.size());

        this.service.start();
        assertEquals(2, this.events.bindCalls);
        assertTrue(this.events.bound);
    }

    @Test
    void startPreEotwTaskRejectsWhenRunningOrTimerAlreadyActive() {
        CommandSender sender = mock(CommandSender.class);
        this.service.startEotw(1);
        this.koths.findCalls.clear();
        this.broadcasts.messages.clear();

        this.service.startPreEotwTask(sender, 20);

        verify(sender).sendMessage("PALREADY");
        assertTrue(this.koths.findCalls.isEmpty());
        assertTrue(this.timers.activations.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());

        EotwService timerOnly = new EotwService(this.settings, this.koths, this.factions,
            this.deathbans, this.broadcasts, this.timers, this.players, this.scheduler,
            this.events, this.messages);
        this.timers.eotwTimerActive = true;
        CommandSender second = mock(CommandSender.class);
        timerOnly.startPreEotwTask(second, 10);
        verify(second).sendMessage("PALREADY");
        assertTrue(this.timers.activations.isEmpty());
    }

    @Test
    void startPreEotwTaskWithoutKothSendsNoKothAndDoesNotTouchTimerOrBroadcast() {
        CommandSender sender = mock(CommandSender.class);
        this.koths.kothPresent = false;

        this.service.startPreEotwTask(sender, 75);

        verify(sender).sendMessage("PNO_KOTH");
        assertEquals(Collections.singletonList("EOTW"), this.koths.findCalls);
        assertTrue(this.timers.activations.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.broadcasts.staffMessages.isEmpty());
        assertFalse(this.service.isActive());
    }

    @Test
    void startPreEotwTaskActivatesTimerAndBroadcastsStartedMessageWithDelay() {
        CommandSender sender = mock(CommandSender.class);

        this.service.startPreEotwTask(sender, 75);

        assertEquals(1, this.timers.activations.size());
        assertEquals(sender, this.timers.activations.get(0).sender);
        assertEquals(75, this.timers.activations.get(0).delay);
        assertEquals(Collections.singletonList("TIMER:75"), this.broadcasts.messages);
        assertTrue(this.broadcasts.staffMessages.isEmpty());
        assertFalse(this.service.isActive());
        verify(sender, never()).sendMessage(anyString());
    }

    @Test
    void startEotwWithoutKothBroadcastsStaffNoKothAndLeavesInactive() {
        this.koths.kothPresent = false;

        this.service.startEotw(42);

        assertEquals(Collections.singletonList("PNO_KOTH"), this.broadcasts.staffMessages);
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.koths.startCalls.isEmpty());
        assertTrue(this.factions.allRaidableCalls.isEmpty());
        assertTrue(this.timers.cancelledPvp.isEmpty());
        assertEquals(0, this.deathbans.clearCalls);
        assertEquals(0, this.timers.cancelDtrRegenCalls);
        assertFalse(this.service.isActive());
    }

    @Test
    void startEotwAppliesLegacyEffectsAndOnlyCancelsActivePvpTimers() {
        Player activeOne = mock(Player.class);
        Player inactive = mock(Player.class);
        Player activeTwo = mock(Player.class);
        this.players.players.addAll(Arrays.asList(activeOne, inactive, activeTwo));
        this.timers.activePvp.add(activeOne);
        this.timers.activePvp.add(activeTwo);

        this.service.startEotw(42);

        assertTrue(this.service.isActive());
        assertEquals(Collections.singletonList("EOTW"), this.koths.startCalls);
        assertEquals(Collections.singletonList(true), this.factions.allRaidableCalls);
        assertEquals(Collections.singletonList(false), this.factions.spawnSafezoneCalls);
        assertEquals(Collections.singletonList(true), this.factions.spawnDeathbanCalls);
        assertEquals(Arrays.asList(activeOne, activeTwo), this.timers.cancelledPvp);
        assertEquals(1, this.players.calls);
        verify(activeOne).sendMessage("PPVP_OFF");
        verify(activeTwo).sendMessage("PPVP_OFF");
        verify(inactive, never()).sendMessage(anyString());
        assertEquals(1, this.deathbans.clearCalls);
        assertEquals(1, this.timers.cancelDtrRegenCalls);
        assertEquals(0, this.timers.startDtrRegenCalls);
        assertEquals(0, this.timers.cancelEotwTimerCalls);
        assertTrue(this.timers.activations.isEmpty());
        assertEquals(Collections.singletonList("START"), this.broadcasts.messages);
        assertTrue(this.broadcasts.staffMessages.isEmpty());
    }

    @Test
    void startEotwSkipsDeathbanClearWhenSettingDisabledAndHandlesEmptyPlayers() {
        this.settings.clearDeathbansOnStart = false;

        this.service.startEotw(0);

        assertTrue(this.service.isActive());
        assertEquals(0, this.deathbans.clearCalls);
        assertEquals(1, this.players.calls);
        assertEquals(Collections.singletonList("START"), this.broadcasts.messages);
        assertEquals(Collections.singletonList(true), this.factions.allRaidableCalls);
        assertEquals(Collections.singletonList(false), this.factions.spawnSafezoneCalls);
        assertEquals(Collections.singletonList(true), this.factions.spawnDeathbanCalls);
    }

    @Test
    void stopEotwWhenNeitherRunningNorScheduledSendsNotRunningAndDoesNothing() {
        CommandSender sender = mock(CommandSender.class);

        this.service.stopEotw(sender);

        verify(sender).sendMessage("PNOT_RUNNING");
        assertTrue(this.koths.stopRunningCalls.isEmpty());
        assertTrue(this.factions.spawnSafezoneCalls.isEmpty());
        assertTrue(this.factions.allRaidableCalls.isEmpty());
        assertEquals(0, this.timers.cancelEotwTimerCalls);
        assertEquals(0, this.timers.startDtrRegenCalls);
        assertTrue(this.broadcasts.messages.isEmpty());
        assertFalse(this.service.isActive());
    }

    @Test
    void stopEotwWhileRunningStopsKothRestoresStateAndRestartsDtrRegen() {
        CommandSender sender = mock(CommandSender.class);
        this.service.startEotw(5);
        this.koths.startCalls.clear();
        this.koths.stopRunningCalls.clear();
        this.factions.allRaidableCalls.clear();
        this.factions.spawnSafezoneCalls.clear();
        this.factions.spawnDeathbanCalls.clear();
        this.timers.cancelEotwTimerCalls = 0;
        this.timers.startDtrRegenCalls = 0;
        this.broadcasts.messages.clear();

        this.service.stopEotw(sender);

        assertFalse(this.service.isActive());
        assertEquals(Collections.singletonList("EOTW"), this.koths.stopRunningCalls);
        assertEquals(Collections.singletonList(true), this.factions.spawnSafezoneCalls);
        assertEquals(Collections.singletonList(false), this.factions.spawnDeathbanCalls);
        assertEquals(Collections.singletonList(false), this.factions.allRaidableCalls);
        assertEquals(1, this.timers.cancelEotwTimerCalls);
        assertEquals(1, this.timers.startDtrRegenCalls);
        assertEquals(Collections.singletonList("STOP"), this.broadcasts.messages);
        verify(sender, never()).sendMessage(anyString());
    }

    @Test
    void stopEotwWhileOnlyTimerActiveCancelsTimerRestoresStateAndBroadcasts() {
        CommandSender sender = mock(CommandSender.class);
        this.timers.eotwTimerActive = true;

        this.service.stopEotw(sender);

        assertFalse(this.service.isActive());
        assertEquals(Collections.singletonList("EOTW"), this.koths.stopRunningCalls);
        assertEquals(Collections.singletonList(true), this.factions.spawnSafezoneCalls);
        assertEquals(Collections.singletonList(false), this.factions.spawnDeathbanCalls);
        assertEquals(Collections.singletonList(false), this.factions.allRaidableCalls);
        assertEquals(1, this.timers.cancelEotwTimerCalls);
        assertFalse(this.timers.eotwTimerActive);
        assertEquals(1, this.timers.startDtrRegenCalls);
        assertEquals(Collections.singletonList("STOP"), this.broadcasts.messages);
        verify(sender, never()).sendMessage(anyString());
    }

    @Test
    void factionCreateResetsDtrOnNextSyncTickOnlyWhileEotwActiveAndReadsLiveMinDtr() {
        this.service.start();
        this.events.firePlayerFactionCreate("Team");
        assertTrue(this.scheduler.actions.isEmpty());
        assertTrue(this.factions.dtrResets.isEmpty());

        this.service.startEotw(5);
        this.events.firePlayerFactionCreate("Team");
        assertEquals(1, this.scheduler.actions.size());
        assertTrue(this.factions.dtrResets.isEmpty());
        this.settings.factionMinDtr = -3.25D;
        this.scheduler.runAll();
        assertEquals(1, this.factions.dtrResets.size());
        assertEquals("Team", this.factions.dtrResets.get(0).factionName);
        assertEquals(-3.25D, this.factions.dtrResets.get(0).dtr);

        this.events.firePlayerFactionCreate("Other");
        this.scheduler.runAll();
        assertEquals(2, this.factions.dtrResets.size());
        assertEquals("Other", this.factions.dtrResets.get(1).factionName);
    }

    @Test
    void factionCreateTaskScheduledDuringEotwStillRunsAfterStopWithLiveMinDtr() {
        this.service.start();
        this.service.startEotw(5);
        this.events.firePlayerFactionCreate("Team");
        assertEquals(1, this.scheduler.actions.size());

        this.service.stopEotw(mock(CommandSender.class));
        this.settings.factionMinDtr = -1.5D;
        this.scheduler.runAll();

        assertEquals(1, this.factions.dtrResets.size());
        assertEquals("Team", this.factions.dtrResets.get(0).factionName);
        assertEquals(-1.5D, this.factions.dtrResets.get(0).dtr);
    }

    @Test
    void startEotwEffectsOrderMatchesLegacySequence() {
        EotwSettings mockSettings = mock(EotwSettings.class);
        EotwKoths mockKoths = mock(EotwKoths.class);
        EotwFactions mockFactions = mock(EotwFactions.class);
        EotwDeathbans mockDeathbans = mock(EotwDeathbans.class);
        EotwBroadcasts mockBroadcasts = mock(EotwBroadcasts.class);
        EotwTimers mockTimers = mock(EotwTimers.class);
        EotwPlayers mockPlayers = mock(EotwPlayers.class);
        EotwScheduler mockScheduler = mock(EotwScheduler.class);
        me.qiooip.lazarus.modules.eotw.api.EotwEvents mockEvents =
            mock(me.qiooip.lazarus.modules.eotw.api.EotwEvents.class);
        EotwMessages mockMessages = new FakeEotwMessages();
        EotwKoth mockKoth = mock(EotwKoth.class);
        Player player = mock(Player.class);
        when(mockSettings.clearDeathbansOnStart()).thenReturn(true);
        when(mockKoths.findKoth("EOTW")).thenReturn(mockKoth);
        when(mockPlayers.onlinePlayers()).thenReturn(Collections.singletonList(player));
        when(mockTimers.isPvpProtectionActive(player)).thenReturn(true);
        EotwService ordered = new EotwService(mockSettings, mockKoths, mockFactions,
            mockDeathbans, mockBroadcasts, mockTimers, mockPlayers, mockScheduler,
            mockEvents, mockMessages);

        ordered.startEotw(9);

        InOrder order = inOrder(mockKoths, mockKoth, mockFactions, mockPlayers, mockTimers,
            player, mockDeathbans, mockBroadcasts);
        order.verify(mockKoths).findKoth("EOTW");
        order.verify(mockKoth).start();
        order.verify(mockFactions).setAllRaidable(true);
        order.verify(mockFactions).setSpawnFactionState(false, true);
        order.verify(mockPlayers).onlinePlayers();
        order.verify(mockTimers).isPvpProtectionActive(player);
        order.verify(mockTimers).cancelPvpProtection(player);
        order.verify(player).sendMessage("PPVP_OFF");
        order.verify(mockDeathbans).clearDeathbans();
        order.verify(mockTimers).cancelDtrRegen();
        order.verify(mockBroadcasts).sendMessage("START");
    }

    @Test
    void stopEotwEffectsOrderMatchesLegacySequence() {
        EotwSettings mockSettings = mock(EotwSettings.class);
        EotwKoths mockKoths = mock(EotwKoths.class);
        EotwFactions mockFactions = mock(EotwFactions.class);
        EotwDeathbans mockDeathbans = mock(EotwDeathbans.class);
        EotwBroadcasts mockBroadcasts = mock(EotwBroadcasts.class);
        EotwTimers mockTimers = mock(EotwTimers.class);
        EotwPlayers mockPlayers = mock(EotwPlayers.class);
        EotwScheduler mockScheduler = mock(EotwScheduler.class);
        me.qiooip.lazarus.modules.eotw.api.EotwEvents mockEvents =
            mock(me.qiooip.lazarus.modules.eotw.api.EotwEvents.class);
        when(mockTimers.isEotwTimerActive()).thenReturn(true);
        EotwService ordered = new EotwService(mockSettings, mockKoths, mockFactions,
            mockDeathbans, mockBroadcasts, mockTimers, mockPlayers, mockScheduler,
            mockEvents, new FakeEotwMessages());
        CommandSender sender = mock(CommandSender.class);

        ordered.stopEotw(sender);

        InOrder order = inOrder(mockTimers, mockKoths, mockFactions, mockBroadcasts);
        order.verify(mockTimers).isEotwTimerActive();
        order.verify(mockKoths).stopRunningKoth("EOTW");
        order.verify(mockFactions).setSpawnFactionState(true, false);
        order.verify(mockFactions).setAllRaidable(false);
        order.verify(mockTimers).cancelEotwTimer();
        order.verify(mockTimers).startDtrRegen();
        order.verify(mockBroadcasts).sendMessage("STOP");
        verify(sender, never()).sendMessage(anyString());
    }
}
