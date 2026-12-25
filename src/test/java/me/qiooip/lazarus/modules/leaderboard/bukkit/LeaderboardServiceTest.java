package me.qiooip.lazarus.modules.leaderboard.bukkit;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import me.qiooip.lazarus.modules.leaderboard.api.FactionBoardType;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardPlayerSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardEvents;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardFactions;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardLog;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardRepository;
import me.qiooip.lazarus.modules.leaderboard.support.TestConsoleSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.NavigableSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LeaderboardServiceTest {

    private FakeLeaderboardRepository repository;
    private FakeLeaderboardMessages messages;
    private FakeLeaderboardEvents events;
    private FakeLeaderboardFactions factions;
    private FakeLeaderboardLog log;
    private LeaderboardService service;
    private PlayerCacheHolder players;
    private FactionCacheHolder factionHolders;

    @BeforeEach
    void setUp() {
        this.repository = new FakeLeaderboardRepository();
        this.players = this.repository.players;
        this.factionHolders = this.repository.factions;
        this.messages = new FakeLeaderboardMessages();
        this.events = new FakeLeaderboardEvents();
        this.factions = new FakeLeaderboardFactions();
        this.log = new FakeLeaderboardLog();
        this.service = new LeaderboardService(this.repository, this.messages, this.events, this.factions, this.log);
    }

    private static UUID id(String value) {
        return UUID.nameUUIDFromBytes(value.getBytes(StandardCharsets.UTF_8));
    }

    private static UuidCacheEntry<Integer> entry(String name, int value) {
        return new UuidCacheEntry<>(id(name), name, value, 1L);
    }

    private static List<String> names(NavigableSet<UuidCacheEntry<Integer>> set) {
        List<String> names = new ArrayList<>();
        set.forEach(entry -> names.add(entry.getName() + ":" + entry.getValue()));
        return names;
    }

    private void start() {
        this.service.start();
    }

    @Test
    void startLoadsCachesBindsEventsAndStopSavesAndUnbindsOnce() {
        this.start();

        assertEquals(1, this.repository.loadCalls);
        assertSame(this.players, this.service.getPlayerCacheHolder());
        assertSame(this.factionHolders, this.service.getFactionCacheHolder());
        assertEquals(1, this.events.bindCalls);
        assertSame(this.service, this.events.listener);
        assertEquals(0, this.events.unbindCalls);

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertSame(this.players, this.repository.savedPlayers);
        assertSame(this.factionHolders, this.repository.savedFactions);
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.events.listener);

        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertSame(this.players, this.service.getPlayerCacheHolder());
    }

    @Test
    void stopBeforeStartDoesNotSaveOrUnbind() {
        this.service.stop();

        assertEquals(0, this.repository.loadCalls);
        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
    }

    @Test
    void loadFailureDoesNotBindAndStopDoesNotSaveOrUnbind() {
        this.repository.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertEquals(1, this.repository.loadCalls);
        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.bindCalls);
        assertEquals(0, this.events.unbindCalls);
    }

    @Test
    void bindFailureDoesNotMarkBoundAndStopDoesNotSaveOrUnbind() {
        this.events.bindFailure = new IllegalStateException("bind failed");

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertEquals(1, this.events.bindCalls);
        assertEquals(0, this.repository.saveCalls);
        assertEquals(0, this.events.unbindCalls);
        assertNull(this.events.listener);
    }

    @Test
    void saveFailureStillUnbindsAndPropagates() {
        this.start();
        this.repository.saveFailure = new IllegalStateException("save failed");

        assertThrows(IllegalStateException.class, this.service::stop);

        assertEquals(0, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
        assertNull(this.events.listener);
        this.service.stop();
        assertEquals(0, this.repository.saveCalls);
        assertEquals(1, this.events.unbindCalls);
    }

    @Test
    void unbindFailureStillPropagatesAndResetsStartedState() {
        this.start();
        this.events.unbindFailure = new IllegalStateException("unbind failed");

        assertThrows(IllegalStateException.class, this.service::stop);
        this.events.unbindFailure = null;
        this.service.stop();

        assertEquals(1, this.repository.saveCalls);
        assertEquals(2, this.events.unbindCalls);
        assertNull(this.events.listener);
    }

    @Test
    void playerUpdateReplacesExistingEntryReordersAndFiresEvent() {
        this.start();
        this.players.getTopKills().add(entry("A", 10));
        this.players.getTopKills().add(entry("B", 20));

        this.service.updatePlayerValue(id("A"), "Alice", PlayerBoardType.KILLS, 30);

        assertEquals(Arrays.asList("Alice:30", "B:20"), names(this.players.getTopKills()));
        assertEquals(Collections.singletonList(PlayerBoardType.KILLS), this.events.playerUpdates);
        assertTrue(this.players.getTopKills().first().getTimestamp() > 1L);
    }

    @Test
    void playerNewEntryWithoutOverflowDoesNotFireEventUntilUpdatedAgain() {
        this.start();

        this.service.updatePlayerValue(id("A"), "Alice", PlayerBoardType.DEATHS, 5);

        assertEquals(Collections.singletonList("Alice:5"), names(this.players.getTopDeaths()));
        assertTrue(this.events.playerUpdates.isEmpty());

        this.service.updatePlayerValue(id("A"), "Alice2", PlayerBoardType.DEATHS, 6);

        assertEquals(Collections.singletonList("Alice2:6"), names(this.players.getTopDeaths()));
        assertEquals(Collections.singletonList(PlayerBoardType.DEATHS), this.events.playerUpdates);
    }

    @Test
    void playerOverflowDropsLowestNewEntryButStillFiresEvent() {
        this.start();
        for(int i = 0; i < 10; i++) {
            this.players.getTopBalance().add(entry("P" + i, 100 - i));
        }

        this.service.updatePlayerValue(id("Low"), "Low", PlayerBoardType.BALANCE, 1);

        assertEquals(10, this.players.getTopBalance().size());
        assertEquals("P0:100", this.players.getTopBalance().first().getName() + ":"
            + this.players.getTopBalance().first().getValue());
        assertFalse(names(this.players.getTopBalance()).contains("Low:1"));
        assertEquals(Collections.singletonList(PlayerBoardType.BALANCE), this.events.playerUpdates);
    }

    @Test
    void playerOverflowDropsLowestExistingWhenNewEntryIsHighest() {
        this.start();
        for(int i = 0; i < 10; i++) {
            this.players.getTopHighestKillstreak().add(entry("S" + i, 10 - i));
        }

        this.service.updatePlayerValue(id("Top"), "Top", PlayerBoardType.KILLSTREAK, 99);

        assertEquals(10, this.players.getTopHighestKillstreak().size());
        assertEquals("Top:99", this.players.getTopHighestKillstreak().first().getName() + ":"
            + this.players.getTopHighestKillstreak().first().getValue());
        assertFalse(names(this.players.getTopHighestKillstreak()).contains("S9:1"));
        assertEquals(Collections.singletonList(PlayerBoardType.KILLSTREAK), this.events.playerUpdates);
    }

    @Test
    void playerUpdateOfExistingEntryAtCapacityDoesNotPollLast() {
        this.start();
        for(int i = 0; i < 10; i++) {
            this.players.getTopKills().add(entry("P" + i, 100 - i));
        }

        this.service.updatePlayerValue(id("P0"), "Updated", PlayerBoardType.KILLS, 1);

        assertEquals(10, this.players.getTopKills().size());
        assertEquals("P1:99", names(this.players.getTopKills()).get(0));
        assertEquals("P9:91", names(this.players.getTopKills()).get(8));
        assertEquals("Updated:1", names(this.players.getTopKills()).get(9));
        assertEquals(Collections.singletonList(PlayerBoardType.KILLS), this.events.playerUpdates);
    }

    @Test
    void factionUpdatesUseTheirOwnHoldersAndFireFactionEvents() {
        this.start();
        this.factionHolders.getTopKills().add(entry("Old", 5));
        this.factionHolders.getTopPoints().add(entry("Old", 5));
        this.factionHolders.getTopBalance().add(entry("Old", 5));
        this.factionHolders.getTopKothsCapped().add(entry("Old", 5));

        this.service.updateFactionValue(id("Old"), "Faction", FactionBoardType.KILLS, 10);
        this.service.updateFactionValue(id("Old"), "Faction", FactionBoardType.POINTS, 20);
        this.service.updateFactionValue(id("Old"), "Faction", FactionBoardType.BALANCE, 30);
        this.service.updateFactionValue(id("Old"), "Faction", FactionBoardType.KOTHS_CAPPED, 40);

        assertEquals(Collections.singletonList("Faction:10"), names(this.factionHolders.getTopKills()));
        assertEquals(Collections.singletonList("Faction:20"), names(this.factionHolders.getTopPoints()));
        assertEquals(Collections.singletonList("Faction:30"), names(this.factionHolders.getTopBalance()));
        assertEquals(Collections.singletonList("Faction:40"), names(this.factionHolders.getTopKothsCapped()));
        assertEquals(Arrays.asList(FactionBoardType.KILLS, FactionBoardType.POINTS,
            FactionBoardType.BALANCE, FactionBoardType.KOTHS_CAPPED), this.events.factionUpdates);
        assertTrue(this.events.playerUpdates.isEmpty());
    }

    @Test
    void legacyUpdateCacheValueUsesProvidedTypeSetAndFiresLegacyUpdate() {
        this.start();
        NavigableSet<UuidCacheEntry<Integer>> set = new ConcurrentSkipListSet<>();
        set.add(entry("Alice", 10));
        LeaderboardType type = mock(LeaderboardType.class);
        when(type.getLeaderboard()).thenReturn(set);

        this.service.updateCacheValue(type, id("Alice"), "Alice2", 25);

        assertEquals(Collections.singletonList("Alice2:25"), names(set));
        assertEquals(Collections.singletonList(type), this.events.legacyUpdates);

        NavigableSet<UuidCacheEntry<Integer>> empty = new ConcurrentSkipListSet<>();
        LeaderboardType emptyType = mock(LeaderboardType.class);
        when(emptyType.getLeaderboard()).thenReturn(empty);
        this.service.updateCacheValue(emptyType, id("Bob"), "Bob", 5);
        assertEquals(Collections.singletonList("Bob:5"), names(empty));
        assertEquals(Collections.singletonList(type), this.events.legacyUpdates);
    }

    @Test
    void playerUsernameChangeUpdatesAllFourBoardsInOrder() {
        this.start();
        this.players.getTopKills().add(entry("Old", 1));
        this.players.getTopDeaths().add(entry("Old", 2));
        this.players.getTopBalance().add(entry("Old", 3));
        this.players.getTopHighestKillstreak().add(entry("Old", 4));
        LeaderboardPlayerSnapshot snapshot = new LeaderboardPlayerSnapshot(id("Old"), "Old", 1, 2, 3, 4);

        this.service.onPlayerUsernameChange(snapshot, "New");

        assertEquals(Collections.singletonList("New:1"), names(this.players.getTopKills()));
        assertEquals(Collections.singletonList("New:2"), names(this.players.getTopDeaths()));
        assertEquals(Collections.singletonList("New:3"), names(this.players.getTopBalance()));
        assertEquals(Collections.singletonList("New:4"), names(this.players.getTopHighestKillstreak()));
        assertEquals(Arrays.asList(PlayerBoardType.KILLS, PlayerBoardType.DEATHS,
            PlayerBoardType.BALANCE, PlayerBoardType.KILLSTREAK), this.events.playerUpdates);
    }

    @Test
    void playerUsernameChangeSkipsEventsForMissingEntriesButStillAddsThem() {
        this.start();
        this.players.getTopKills().add(entry("Old", 1));
        LeaderboardPlayerSnapshot snapshot = new LeaderboardPlayerSnapshot(id("Old"), "Old", 1, 2, 3, 4);

        this.service.onPlayerUsernameChange(snapshot, "New");

        assertEquals(Collections.singletonList("New:1"), names(this.players.getTopKills()));
        assertEquals(Collections.singletonList("New:2"), names(this.players.getTopDeaths()));
        assertEquals(Collections.singletonList("New:3"), names(this.players.getTopBalance()));
        assertEquals(Collections.singletonList("New:4"), names(this.players.getTopHighestKillstreak()));
        assertEquals(Collections.singletonList(PlayerBoardType.KILLS), this.events.playerUpdates);
    }

    @Test
    void factionRenameUpdatesAllFourFactionBoardsInOrder() {
        this.start();
        this.factionHolders.getTopKills().add(entry("Old", 1));
        this.factionHolders.getTopPoints().add(entry("Old", 2));
        this.factionHolders.getTopBalance().add(entry("Old", 3));
        this.factionHolders.getTopKothsCapped().add(entry("Old", 4));
        LeaderboardFactionSnapshot snapshot = new LeaderboardFactionSnapshot(id("Old"), "Old", 1, 2, 3, 4);

        this.service.onFactionRename(snapshot, "New");

        assertEquals(Collections.singletonList("New:1"), names(this.factionHolders.getTopKills()));
        assertEquals(Collections.singletonList("New:2"), names(this.factionHolders.getTopPoints()));
        assertEquals(Collections.singletonList("New:3"), names(this.factionHolders.getTopBalance()));
        assertEquals(Collections.singletonList("New:4"), names(this.factionHolders.getTopKothsCapped()));
        assertEquals(Arrays.asList(FactionBoardType.KILLS, FactionBoardType.POINTS,
            FactionBoardType.BALANCE, FactionBoardType.KOTHS_CAPPED), this.events.factionUpdates);
    }

    @Test
    void playerAndFactionValueChangeDelegateToMetric() {
        this.start();
        this.players.getTopBalance().add(entry("Alice", 1));
        this.factionHolders.getTopPoints().add(entry("Faction", 1));

        this.service.onPlayerValueChange(id("Alice"), "Alice", PlayerBoardType.BALANCE, 99);
        this.service.onFactionValueChange(id("Faction"), "Faction", FactionBoardType.POINTS, 77);

        assertEquals(Collections.singletonList("Alice:99"), names(this.players.getTopBalance()));
        assertEquals(Collections.singletonList("Faction:77"), names(this.factionHolders.getTopPoints()));
        assertEquals(Collections.singletonList(PlayerBoardType.BALANCE), this.events.playerUpdates);
        assertEquals(Collections.singletonList(FactionBoardType.POINTS), this.events.factionUpdates);
    }

    @Test
    void disbandNotPresentDoesNothingAndDoesNotQueryFactions() {
        this.start();
        this.factionHolders.getTopKills().add(entry("Other", 10));
        this.factions.playerFactions = Collections.singletonList(
            new LeaderboardFactionSnapshot(id("Other"), "Other", 10, 0, 0, 0));

        this.service.onFactionDisband(id("Missing"));

        assertEquals(Collections.singletonList("Other:10"), names(this.factionHolders.getTopKills()));
        assertTrue(this.events.factionUpdates.isEmpty());
        assertEquals(0, this.factions.calls);
    }

    @Test
    void disbandRemovesFromAffectedBoardsAndReCachesTopTenOnly() {
        this.start();
        UUID disbanded = id("Disbanded");
        this.factionHolders.getTopKills().add(new UuidCacheEntry<>(disbanded, "Disbanded", 50, 1L));
        this.factionHolders.getTopKills().add(entry("Keep", 5));
        this.factionHolders.getTopPoints().add(new UuidCacheEntry<>(disbanded, "Disbanded", 60, 1L));
        this.factionHolders.getTopPoints().add(entry("Keep", 5));
        this.factionHolders.getTopBalance().add(entry("Unaffected", 1));

        List<LeaderboardFactionSnapshot> snapshots = new ArrayList<>();
        for(int i = 0; i < 12; i++) {
            snapshots.add(new LeaderboardFactionSnapshot(id("F" + i), "F" + i, 100 - i, i, 0, 0));
        }
        this.factions.playerFactions = snapshots;

        this.service.onFactionDisband(disbanded);

        assertEquals(10, this.factionHolders.getTopKills().size());
        assertEquals(10, this.factionHolders.getTopPoints().size());
        assertEquals(Collections.singletonList("Unaffected:1"), names(this.factionHolders.getTopBalance()));
        assertEquals("F0:100", names(this.factionHolders.getTopKills()).get(0));
        assertEquals("F9:91", names(this.factionHolders.getTopKills()).get(9));
        assertEquals("F11:11", names(this.factionHolders.getTopPoints()).get(0));
        assertEquals("F2:2", names(this.factionHolders.getTopPoints()).get(9));
        assertFalse(names(this.factionHolders.getTopKills()).contains("Disbanded:50"));
        assertFalse(names(this.factionHolders.getTopPoints()).contains("F1:1"));
        assertEquals(2, this.events.factionUpdates.size());
        assertTrue(this.events.factionUpdates.containsAll(Arrays.asList(FactionBoardType.KILLS,
            FactionBoardType.POINTS)));
        assertEquals(1, this.factions.calls);
    }

    @Test
    void disbandWithNoRemainingFactionsClearsAffectedBoardAndFiresEvent() {
        this.start();
        UUID disbanded = id("Solo");
        this.factionHolders.getTopKothsCapped().add(new UuidCacheEntry<>(disbanded, "Solo", 9, 1L));
        this.factions.playerFactions = Collections.emptyList();

        this.service.onFactionDisband(disbanded);

        assertTrue(this.factionHolders.getTopKothsCapped().isEmpty());
        assertEquals(Collections.singletonList(FactionBoardType.KOTHS_CAPPED), this.events.factionUpdates);
        assertEquals(1, this.factions.calls);
    }

    @Test
    void removeFactionOnDisbandDelegatesToSameBehavior() {
        this.start();
        UUID disbanded = id("Solo");
        this.factionHolders.getTopKills().add(new UuidCacheEntry<>(disbanded, "Solo", 9, 1L));
        this.factions.playerFactions = Collections.emptyList();

        this.service.removeFactionOnDisband(disbanded);

        assertTrue(this.factionHolders.getTopKills().isEmpty());
        assertEquals(Collections.singletonList(FactionBoardType.KILLS), this.events.factionUpdates);
    }

    @Test
    void sendPlayerLeaderboardEmptyUsesPrefixAndNoLeaderboards() {
        this.start();
        TestConsoleSender sender = new TestConsoleSender();

        this.service.sendPlayerLeaderboard(sender, PlayerBoardType.KILLS);

        assertEquals(Collections.singletonList("PEMPTY"), sender.getMessages());
    }

    @Test
    void sendPlayerLeaderboardFormatsHeaderTitleLinesAndFooter() {
        this.start();
        this.players.getTopKills().add(entry("Alice", 100));
        this.players.getTopKills().add(entry("Bob", 50));
        this.messages.titles.put(PlayerBoardType.KILLS, "TITLE_LIVE");
        this.messages.lineFormats.put(PlayerBoardType.KILLS, "<number>|<player>|<value>|<player>");
        TestConsoleSender sender = new TestConsoleSender();

        this.service.sendPlayerLeaderboard(sender, PlayerBoardType.KILLS);

        assertEquals(Arrays.asList("HEADER", "TITLE_LIVE", "1|Alice|100|Alice", "2|Bob|50|Bob",
            "FOOTER"), sender.getMessages());
    }

    @Test
    void sendPlayerLeaderboardWithNullEntryNameThrowsReplacingNull() {
        this.start();
        this.players.getTopKills().add(new UuidCacheEntry<>(id("A"), null, 100, 1L));
        TestConsoleSender sender = new TestConsoleSender();

        assertThrows(NullPointerException.class,
            () -> this.service.sendPlayerLeaderboard(sender, PlayerBoardType.KILLS));

        assertEquals(Arrays.asList("HEADER", "TITLE_KILLS"), sender.getMessages());
    }

    @Test
    void sendLegacyLeaderboardMessageUsesTypeMetadataAndSet() {
        this.start();
        NavigableSet<UuidCacheEntry<Integer>> set = new ConcurrentSkipListSet<>();
        set.add(entry("Alice", 100));
        LeaderboardType type = mock(LeaderboardType.class);
        when(type.getTitle()).thenReturn("LEGACY_TITLE");
        when(type.getLineFormat()).thenReturn("L <number> <player> <value>");
        when(type.getLeaderboard()).thenReturn(set);
        TestConsoleSender sender = new TestConsoleSender();

        this.service.sendLeaderboardMessage(sender, type);

        assertEquals(Arrays.asList("HEADER", "LEGACY_TITLE", "L 1 Alice 100", "FOOTER"),
            sender.getMessages());

        sender.clearMessages();
        NavigableSet<UuidCacheEntry<Integer>> empty = new ConcurrentSkipListSet<>();
        when(type.getLeaderboard()).thenReturn(empty);
        this.service.sendLeaderboardMessage(sender, type);
        assertEquals(Collections.singletonList("PEMPTY"), sender.getMessages());
    }

    @Test
    void deleteAllLeaderboardsClearsBothHoldersAndLogsWithoutEventsOrSave() {
        this.start();
        this.players.getTopKills().add(entry("Alice", 100));
        this.factionHolders.getTopPoints().add(entry("Faction", 50));

        this.service.deleteAllLeaderboards();

        assertTrue(this.players.getTopKills().isEmpty());
        assertTrue(this.factionHolders.getTopPoints().isEmpty());
        assertEquals(Collections.singletonList("- &cDeleted all leaderboards."), this.log.messages);
        assertTrue(this.events.playerUpdates.isEmpty());
        assertTrue(this.events.factionUpdates.isEmpty());
        assertEquals(0, this.repository.saveCalls);
    }

    @Test
    void deleteAllLeaderboardsBeforeStartThrowsNullPointerWithoutLogging() {
        assertThrows(NullPointerException.class, this.service::deleteAllLeaderboards);
        assertTrue(this.log.messages.isEmpty());
    }
}
