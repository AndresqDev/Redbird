package me.qiooip.lazarus.modules.hologram.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramLeaderboards;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.handlers.leaderboard.LeaderboardHandler;
import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.entry.UuidCacheEntry;
import me.qiooip.lazarus.handlers.leaderboard.event.LeaderboardUpdateEvent;
import me.qiooip.lazarus.hologram.type.LeaderboardHologramType;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.support.RecordingListenerRegistrar;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyHologramLeaderboardsTest {

    private static final Map<String, Object> OLD_LANGUAGE = new HashMap<>();
    private static Field INSTANCE_FIELD;
    private static Object OLD_INSTANCE;
    private static final Map<LeaderboardKind, List<String>> HEADERS = new EnumMap<>(LeaderboardKind.class);
    private static final Map<LeaderboardKind, List<String>> FOOTERS = new EnumMap<>(LeaderboardKind.class);
    private static final Map<LeaderboardKind, String> LINES = new EnumMap<>(LeaderboardKind.class);
    private static final Map<LeaderboardKind, List<LeaderboardEntry>> ENTRIES = new EnumMap<>(LeaderboardKind.class);

    @BeforeAll
    static void installLegacyLeaderboardTypes() throws Exception {
        INSTANCE_FIELD = Lazarus.class.getDeclaredField("instance");
        INSTANCE_FIELD.setAccessible(true);
        OLD_INSTANCE = INSTANCE_FIELD.get(null);

        String[] suffixes = {
            "HOLOGRAM_EMPTY_LINE_FORMAT",
            "HOLOGRAM_TOP_KILLS_HEADER", "HOLOGRAM_TOP_KILLS_FOOTER", "HOLOGRAM_TOP_KILLS_LINE_FORMAT",
            "HOLOGRAM_TOP_DEATHS_HEADER", "HOLOGRAM_TOP_DEATHS_FOOTER", "HOLOGRAM_TOP_DEATHS_LINE_FORMAT",
            "HOLOGRAM_TOP_BALANCE_HEADER", "HOLOGRAM_TOP_BALANCE_FOOTER", "HOLOGRAM_TOP_BALANCE_LINE_FORMAT",
            "HOLOGRAM_TOP_KILLSTREAK_HEADER", "HOLOGRAM_TOP_KILLSTREAK_FOOTER",
            "HOLOGRAM_TOP_KILLSTREAK_LINE_FORMAT",
            "HOLOGRAM_FACTION_TOP_KILLS_HEADER", "HOLOGRAM_FACTION_TOP_KILLS_FOOTER",
            "HOLOGRAM_FACTION_TOP_KILLS_LINE_FORMAT",
            "HOLOGRAM_FACTION_TOP_POINTS_HEADER", "HOLOGRAM_FACTION_TOP_POINTS_FOOTER",
            "HOLOGRAM_FACTION_TOP_POINTS_LINE_FORMAT",
            "HOLOGRAM_FACTION_TOP_BALANCE_HEADER", "HOLOGRAM_FACTION_TOP_BALANCE_FOOTER",
            "HOLOGRAM_FACTION_TOP_BALANCE_LINE_FORMAT",
            "HOLOGRAM_FACTION_TOP_KOTHS_CAPPED_HEADER", "HOLOGRAM_FACTION_TOP_KOTHS_CAPPED_FOOTER",
            "HOLOGRAM_FACTION_TOP_KOTHS_CAPPED_LINE_FORMAT"
        };
        for(String name : suffixes) {
            OLD_LANGUAGE.put(name, Language.class.getField(name).get(null));
        }

        Language.HOLOGRAM_EMPTY_LINE_FORMAT = "empty-<number>";
        configure("HOLOGRAM_TOP_KILLS", "kills");
        configure("HOLOGRAM_TOP_DEATHS", "deaths");
        configure("HOLOGRAM_TOP_BALANCE", "balance");
        configure("HOLOGRAM_TOP_KILLSTREAK", "killstreak");
        configure("HOLOGRAM_FACTION_TOP_KILLS", "faction-kills");
        configure("HOLOGRAM_FACTION_TOP_POINTS", "faction-points");
        configure("HOLOGRAM_FACTION_TOP_BALANCE", "faction-balance");
        configure("HOLOGRAM_FACTION_TOP_KOTHS_CAPPED", "faction-koths");

        PlayerCacheHolder players = new PlayerCacheHolder();
        FactionCacheHolder factions = new FactionCacheHolder();
        players.getTopKills().add(entry("Alice", 100));
        players.getTopKills().add(entry("Bob", 50));
        players.getTopDeaths().add(entry("Dead", 9));
        players.getTopBalance().add(entry("Rich", 500));
        players.getTopHighestKillstreak().add(entry("Streaker", 7));
        factions.getTopKills().add(entry("Fkillers", 11));
        factions.getTopPoints().add(entry("Fpoints", 22));
        factions.getTopBalance().add(entry("Fbalance", 33));
        factions.getTopKothsCapped().add(entry("Fkoths", 44));

        LeaderboardHandler handler = mock(LeaderboardHandler.class);
        when(handler.getPlayerCacheHolder()).thenReturn(players);
        when(handler.getFactionCacheHolder()).thenReturn(factions);
        Lazarus plugin = mock(Lazarus.class);
        when(plugin.getLeaderboardHandler()).thenReturn(handler);
        INSTANCE_FIELD.set(null, plugin);

        storeExpected(LeaderboardKind.PLAYER_KILLS, "kills", new LeaderboardEntry("Alice", 100),
            new LeaderboardEntry("Bob", 50));
        storeExpected(LeaderboardKind.PLAYER_DEATHS, "deaths", new LeaderboardEntry("Dead", 9));
        storeExpected(LeaderboardKind.PLAYER_BALANCE, "balance", new LeaderboardEntry("Rich", 500));
        storeExpected(LeaderboardKind.PLAYER_HIGHEST_KILLSTREAK, "killstreak", new LeaderboardEntry("Streaker", 7));
        storeExpected(LeaderboardKind.FACTION_KILLS, "faction-kills", new LeaderboardEntry("Fkillers", 11));
        storeExpected(LeaderboardKind.FACTION_POINTS, "faction-points", new LeaderboardEntry("Fpoints", 22));
        storeExpected(LeaderboardKind.FACTION_BALANCE, "faction-balance", new LeaderboardEntry("Fbalance", 33));
        storeExpected(LeaderboardKind.FACTION_KOTHS_CAPPED, "faction-koths", new LeaderboardEntry("Fkoths", 44));

        LeaderboardHologramType.values();
    }

    @AfterAll
    static void restoreLegacyState() throws Exception {
        for(Map.Entry<String, Object> entry : OLD_LANGUAGE.entrySet()) {
            Language.class.getField(entry.getKey()).set(null, entry.getValue());
        }
        INSTANCE_FIELD.set(null, OLD_INSTANCE);
    }

    private static void configure(String prefix, String marker) throws Exception {
        Language.class.getField(prefix + "_HEADER").set(null, Arrays.asList(marker + "-h1", marker + "-h2"));
        Language.class.getField(prefix + "_FOOTER").set(null, Collections.singletonList(marker + "-f1"));
        Language.class.getField(prefix + "_LINE_FORMAT").set(null,
            marker + " <number> <player> <value>");
    }

    private static UuidCacheEntry<Integer> entry(String name, int value) {
        UUID uuid = UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
        return new UuidCacheEntry<>(uuid, name, value, 1L);
    }

    private static void storeExpected(LeaderboardKind kind, String marker, LeaderboardEntry... entries) {
        HEADERS.put(kind, Arrays.asList(marker + "-h1", marker + "-h2"));
        FOOTERS.put(kind, Collections.singletonList(marker + "-f1"));
        LINES.put(kind, marker + " <number> <player> <value>");
        ENTRIES.put(kind, new ArrayList<>(Arrays.asList(entries)));
    }

    @Test
    void resolveMapsEveryLegacyParameterCaseInsensitivelyAndReturnsNullForUnknown() {
        LegacyHologramLeaderboards port = new LegacyHologramLeaderboards();
        String[] parameters = {"playerKills", "playerDeaths", "playerBalance", "playerKillstreak",
            "factionKills", "factionPoints", "factionBalance", "factionKoths"};
        LeaderboardKind[] expected = LeaderboardKind.values();

        for(int index = 0; index < parameters.length; index++) {
            assertSame(expected[index], port.resolve(parameters[index]));
            assertSame(expected[index], port.resolve(parameters[index].toUpperCase()));
        }

        assertNull(port.resolve("unknown"));
        assertNull(port.resolve(null));
    }

    @Test
    void exposesCapturedLayoutsAndLiveEmptyLineFormat() {
        LegacyHologramLeaderboards port = new LegacyHologramLeaderboards();

        for(LeaderboardKind kind : LeaderboardKind.values()) {
            assertEquals(HEADERS.get(kind), port.header(kind));
            assertEquals(FOOTERS.get(kind), port.footer(kind));
            assertEquals(LINES.get(kind), port.lineFormat(kind));
            assertEquals(ENTRIES.get(kind), port.entries(kind));
        }

        assertEquals("empty-<number>", port.emptyLineFormat());
        String oldEmpty = Language.HOLOGRAM_EMPTY_LINE_FORMAT;
        List<String> oldHeader = Language.HOLOGRAM_TOP_KILLS_HEADER;
        try {
            Language.HOLOGRAM_EMPTY_LINE_FORMAT = "changed-<number>";
            Language.HOLOGRAM_TOP_KILLS_HEADER = Collections.singletonList("changed-header");
            assertEquals("changed-<number>", port.emptyLineFormat());
            assertEquals(Arrays.asList("kills-h1", "kills-h2"), port.header(LeaderboardKind.PLAYER_KILLS));
        } finally {
            Language.HOLOGRAM_EMPTY_LINE_FORMAT = oldEmpty;
            Language.HOLOGRAM_TOP_KILLS_HEADER = oldHeader;
        }
    }

    @Test
    void eventsBindUnbindAndMapEveryLegacyTypeToModuleKind() {
        RecordingListenerRegistrar registrar = new RecordingListenerRegistrar();
        LegacyHologramEvents events = new LegacyHologramEvents(registrar);
        List<LeaderboardKind> received = new ArrayList<>();

        events.bind(received::add);

        assertEquals(1, registrar.registered.size());
        assertSame(events, registrar.registered.get(0));
        for(LeaderboardKind kind : LeaderboardKind.values()) {
            LeaderboardUpdateEvent event = mock(LeaderboardUpdateEvent.class);
            when(event.getType()).thenReturn(LeaderboardHologramType.valueOf(kind.name()));
            events.onLeaderboardUpdate(event);
        }
        assertEquals(Arrays.asList(LeaderboardKind.values()), received);

        events.unbind();

        assertEquals(1, registrar.unregistered.size());
        assertSame(events, registrar.unregistered.get(0));
        LeaderboardUpdateEvent extra = mock(LeaderboardUpdateEvent.class);
        when(extra.getType()).thenReturn(LeaderboardHologramType.PLAYER_KILLS);
        events.onLeaderboardUpdate(extra);
        assertEquals(8, received.size());

        List<LeaderboardKind> rebounded = new ArrayList<>();
        events.bind(rebounded::add);
        events.onLeaderboardUpdate(extra);
        assertEquals(Collections.singletonList(LeaderboardKind.PLAYER_KILLS), rebounded);
        assertEquals(2, registrar.registered.size());
    }
}
