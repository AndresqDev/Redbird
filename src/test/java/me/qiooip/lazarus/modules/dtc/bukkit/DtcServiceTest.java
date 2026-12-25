package me.qiooip.lazarus.modules.dtc.bukkit;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcEvents;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcMessages;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcRepository;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcRewards;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcSettings;
import me.qiooip.lazarus.modules.dtc.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.dtc.support.MutableClock;
import me.qiooip.lazarus.modules.dtc.support.TestConsoleSender;
import me.qiooip.lazarus.modules.dtc.support.TestDtcLocation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DtcServiceTest {

    private FakeDtcRepository repository;
    private FakeDtcSettings settings;
    private FakeDtcMessages messages;
    private FakeDtcBroadcasts broadcasts;
    private FakeDtcLocationFormatter formatter;
    private FakeDtcEvents events;
    private FakeDtcRewards rewards;
    private FakeListenerRegistrar listeners;
    private MutableClock clock;
    private Block block;
    private Location location;
    private World world;
    private DtcData data;
    private Player winner;
    private DtcService service;

    @BeforeEach
    void setUp() {
        this.block = mock(Block.class);
        this.location = TestDtcLocation.create(1100, 4, 1100, this.block);
        when(this.block.getLocation()).thenReturn(this.location);
        this.world = this.location.getWorld();
        this.winner = mock(Player.class);
        when(this.winner.getName()).thenReturn("Winner");
        when(this.winner.getWorld()).thenReturn(this.world);
        this.data = new DtcData();
        this.data.setLocation(this.location);
        this.repository = new FakeDtcRepository();
        this.repository.data = this.data;
        this.settings = new FakeDtcSettings();
        this.messages = new FakeDtcMessages();
        this.broadcasts = new FakeDtcBroadcasts();
        this.formatter = new FakeDtcLocationFormatter();
        this.events = new FakeDtcEvents();
        this.rewards = new FakeDtcRewards();
        this.listeners = new FakeListenerRegistrar();
        this.clock = MutableClock.fixed(1_000L);
        this.service = new DtcService(this.repository, this.settings, this.messages, this.broadcasts,
            this.formatter, this.events, this.rewards, this.listeners, this.clock);
    }

    @Test
    void startLoadsDataAndBindsDestroyedListener() {
        this.service.start();

        assertEquals(1, this.repository.loadCalls);
        assertSame(this.data, this.service.getDtcData());
        assertEquals(1, this.events.bindCalls);
        assertFalse(this.service.isActive());
    }

    @Test
    void stopBeforeStartDoesNothingAndStopUnbindsAndSaves() {
        this.service.stop();

        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.unbindCalls);

        this.service.start();
        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(this.data, this.repository.lastSaved);
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.events.destroyedListener);

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void startFailureDoesNotBindOrSave() {
        this.repository.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, this::startService);
        this.service.stop();

        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
        assertEquals(0, this.repository.saveCalls);
    }

    private void startService() {
        this.service.start();
    }

    @Test
    void startDtcWithoutLocationSendsNotSetupAndDoesNotRegister() {
        DtcData empty = new DtcData();
        this.repository.data = empty;
        TestConsoleSender sender = new TestConsoleSender();
        this.service.start();

        this.service.startDtc(sender, 5);

        assertEquals(Collections.singletonList("PSTART_NOT_SETUP"), sender.getMessages());
        assertFalse(this.service.isActive());
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.events.startEvents.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(0, empty.getBreaksLeft());
        assertEquals(0L, empty.getStartTime());
        verify(this.block, never()).setType(Material.OBSIDIAN);
    }

    @Test
    void startDtcSetsCoreStartsTimeFiresEventAndBroadcastsStartedLines() {
        TestConsoleSender sender = new TestConsoleSender();
        this.service.start();

        this.service.startDtc(sender, 7);

        assertTrue(this.service.isActive());
        assertEquals(7, this.service.getBreaksLeft());
        assertEquals(7, this.data.getBreaksLeft());
        assertEquals(1_000L, this.data.getStartTime());
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertEquals(Collections.singletonList(this.data), this.events.startEvents);
        assertTrue(this.events.stopEvents.isEmpty());
        verify(this.block).setType(Material.OBSIDIAN);
        assertEquals(Arrays.asList("START1 world:1100,4,1100 7", "START2 7"), this.broadcasts.messages);
        assertTrue(sender.getMessages().isEmpty());
    }

    @Test
    void startDtcRegistersListenerOnEveryCallAndOverwritesState() {
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 3);
        this.clock.setMillis(2_500L);
        this.service.startDtc(new TestConsoleSender(), -2);

        assertEquals(Arrays.asList(this.service, this.service), this.listeners.registered);
        assertEquals(-2, this.service.getBreaksLeft());
        assertEquals(2_500L, this.data.getStartTime());
        assertEquals(2, this.events.startEvents.size());
    }

    @Test
    void stopDtcNullClearsBlockUnregistersAndFiresStopWithoutRewards() {
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 4);

        this.service.stopDtc(null);

        assertFalse(this.service.isActive());
        verify(this.block).setType(Material.AIR);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(Collections.singletonList(this.data), this.events.stopEvents);
        assertTrue(this.events.destroyedEvents.isEmpty());
        assertTrue(this.rewards.winners.isEmpty());
    }

    @Test
    void stopDtcWinnerFiresDestroyedAndRewardsBoundWinner() {
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 4);

        this.service.stopDtc(this.winner);

        assertFalse(this.service.isActive());
        verify(this.block).setType(Material.AIR);
        assertEquals(1, this.events.destroyedEvents.size());
        assertSame(this.data, this.events.destroyedEvents.get(0).data);
        assertSame(this.winner, this.events.destroyedEvents.get(0).winner);
        assertEquals(Collections.singletonList(this.winner), this.rewards.winners);
        assertTrue(this.events.stopEvents.isEmpty());
    }

    @Test
    void onBlockBreakIgnoresDifferentLocation() {
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 3);
        this.broadcasts.messages.clear();
        Block other = mock(Block.class);
        Location otherLocation = TestDtcLocation.create(1, 2, 3, other);
        when(other.getLocation()).thenReturn(otherLocation);
        BlockBreakEvent event = new BlockBreakEvent(other, this.winner);

        this.service.onBlockBreak(event);

        assertFalse(event.isCancelled());
        assertEquals(3, this.data.getBreaksLeft());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void onBlockBreakCancelsAndAnnouncesHealthAtInterval() {
        this.settings.breakMessageInterval = 2;
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 5);
        this.broadcasts.messages.clear();
        BlockBreakEvent first = new BlockBreakEvent(this.block, this.winner);
        BlockBreakEvent second = new BlockBreakEvent(this.block, this.winner);
        BlockBreakEvent third = new BlockBreakEvent(this.block, this.winner);

        this.service.onBlockBreak(first);

        assertTrue(first.isCancelled());
        assertEquals(4, this.data.getBreaksLeft());
        assertEquals(Collections.singletonList("PHEALTH 4"), this.broadcasts.messages);

        this.service.onBlockBreak(second);

        assertTrue(second.isCancelled());
        assertEquals(3, this.data.getBreaksLeft());
        assertEquals(1, this.broadcasts.messages.size());

        this.service.onBlockBreak(third);

        assertTrue(third.isCancelled());
        assertEquals(2, this.data.getBreaksLeft());
        assertEquals(Arrays.asList("PHEALTH 4", "PHEALTH 2"), this.broadcasts.messages);
        verify(this.block, never()).setType(Material.AIR);
    }

    @Test
    void onBlockBreakZeroIntervalNeverAnnounces() {
        this.settings.breakMessageInterval = 0;
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 4);
        this.broadcasts.messages.clear();

        this.service.onBlockBreak(new BlockBreakEvent(this.block, this.winner));
        this.service.onBlockBreak(new BlockBreakEvent(this.block, this.winner));

        assertEquals(2, this.data.getBreaksLeft());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void finalBreakPlaysSoundBroadcastsDestroyedRewardsAndStops() {
        this.settings.breakMessageInterval = 0;
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 2);
        this.clock.setMillis(6_500L);
        this.broadcasts.messages.clear();

        this.service.onBlockBreak(new BlockBreakEvent(this.block, this.winner));

        assertTrue(this.service.isActive());
        assertEquals(1, this.data.getBreaksLeft());
        assertTrue(this.broadcasts.messages.isEmpty());

        BlockBreakEvent last = new BlockBreakEvent(this.block, this.winner);
        this.service.onBlockBreak(last);

        assertTrue(last.isCancelled());
        assertFalse(this.service.isActive());
        assertEquals(0, this.data.getBreaksLeft());
        verify(this.world).playSound(this.location, Sound.WITHER_DEATH, 1.0f, 1.0f);
        assertEquals(Collections.singletonList("PDESTROYED Winner D5500"), this.broadcasts.messages);
        verify(this.block).setType(Material.AIR);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(Collections.singletonList(this.winner), this.rewards.winners);
        assertEquals(1, this.events.destroyedEvents.size());
    }

    @Test
    void nonPositiveBreaksWinsOnFirstBreak() {
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 0);
        this.broadcasts.messages.clear();

        this.service.onBlockBreak(new BlockBreakEvent(this.block, this.winner));

        assertFalse(this.service.isActive());
        assertEquals(-1, this.data.getBreaksLeft());
        assertEquals(Collections.singletonList(this.winner), this.rewards.winners);
        assertEquals(Collections.singletonList("PDESTROYED Winner D0"), this.broadcasts.messages);
    }

    @Test
    void stopWhileActiveSavesBeforeStoppingThenUnbinds() {
        this.service.start();
        this.service.startDtc(new TestConsoleSender(), 9);
        this.broadcasts.messages.clear();

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(this.data, this.repository.lastSaved);
        assertFalse(this.service.isActive());
        verify(this.block).setType(Material.OBSIDIAN);
        verify(this.block).setType(Material.AIR);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(Collections.singletonList(this.data), this.events.stopEvents);
        assertEquals(1, this.events.unbindCalls);
        assertSame(this.data, this.service.getDtcData());
    }

    @Test
    void dataAccessorsReflectLoadedData() {
        this.service.start();
        this.data.setBreaksLeft(17);

        assertSame(this.data, this.service.getDtcData());
        assertEquals(17, this.service.getBreaksLeft());
        assertFalse(this.service.isActive());
    }
}
