package me.qiooip.lazarus.modules.factions.storage;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsJsonCodec;
import me.qiooip.lazarus.modules.factions.api.FactionsJsonFiles;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonFactionsStorageTest {

    private FakeJsonFiles files;
    private FakeJsonCodec codec;
    private JsonFactionsStorage storage;

    @BeforeEach
    void setUp() {
        this.files = new FakeJsonFiles();
        this.codec = new FakeJsonCodec();
        this.storage = new JsonFactionsStorage(this.files, this.codec);
    }

    @Test
    void missingFilesReturnEmptyMapsWithoutAnnouncementAndPlayersRetainEntries() {
        FactionsLoadResult<Faction> factionsResult = this.storage.loadFactions();
        FactionsLoadResult<FactionPlayer> playersResult = this.storage.loadPlayers();

        assertTrue(factionsResult.getEntries().isEmpty());
        assertFalse(factionsResult.isAnnounceLoaded());
        assertFalse(factionsResult.retainsEntriesWithoutFaction());
        assertTrue(playersResult.getEntries().isEmpty());
        assertFalse(playersResult.isAnnounceLoaded());
        assertTrue(playersResult.retainsEntriesWithoutFaction());
        assertEquals(0, this.codec.decodeCalls);
    }

    @Test
    void presentFilesDecodeAndAnnounceLoaded() {
        this.files.factions = "factions-content";
        this.files.players = "players-content";
        PlayerFaction faction = new PlayerFaction();
        UUID factionId = UUID.randomUUID();
        faction.setId(factionId);
        faction.setName("Team");
        FactionPlayer player = new FactionPlayer();
        UUID playerId = UUID.randomUUID();
        player.setUuid(playerId);
        player.setFactionId(factionId);
        this.codec.decodedFactions.put(factionId, faction);
        this.codec.decodedPlayers.put(playerId, player);

        FactionsLoadResult<Faction> factionsResult = this.storage.loadFactions();
        FactionsLoadResult<FactionPlayer> playersResult = this.storage.loadPlayers();

        assertTrue(factionsResult.isAnnounceLoaded());
        assertSame(faction, factionsResult.getEntries().get(factionId));
        assertTrue(playersResult.isAnnounceLoaded());
        assertTrue(playersResult.retainsEntriesWithoutFaction());
        assertSame(player, playersResult.getEntries().get(playerId));
        assertEquals("factions-content", this.codec.lastDecodedFactions);
        assertEquals("players-content", this.codec.lastDecodedPlayers);
    }

    @Test
    void writesEncodeAndDelegateAlwaysReturningTrue() {
        Map<UUID, Faction> factions = new HashMap<>();
        PlayerFaction faction = new PlayerFaction();
        UUID id = UUID.randomUUID();
        faction.setId(id);
        factions.put(id, faction);
        Map<UUID, FactionPlayer> players = new HashMap<>();
        FactionPlayer player = new FactionPlayer();
        UUID playerId = UUID.randomUUID();
        player.setUuid(playerId);
        players.put(playerId, player);

        assertTrue(this.storage.writeFactions(factions));
        assertTrue(this.storage.writePlayers(players));

        assertSame(factions, this.codec.lastEncodedFactions);
        assertSame(players, this.codec.lastEncodedPlayers);
        assertEquals("encoded-factions", this.files.factions);
        assertEquals("encoded-players", this.files.players);
    }

    @Test
    void deletePlayersDeletesFileAndOtherHooksAreNoOps() {
        this.storage.deletePlayers();
        this.storage.deleteFactions();
        this.storage.onFactionDisband(new PlayerFaction());
        this.storage.onPlayerLeave(new FactionPlayer());

        assertEquals(1, this.files.deletePlayersCalls);
        assertEquals(0, this.files.writePlayersCalls);
        assertEquals(0, this.files.writeFactionsCalls);
    }

    private static final class FakeJsonFiles implements FactionsJsonFiles {

        private String factions;
        private String players;
        private int writeFactionsCalls;
        private int writePlayersCalls;
        private int deletePlayersCalls;

        @Override
        public String readFactions() {
            return this.factions;
        }

        @Override
        public void writeFactions(String content) {
            this.writeFactionsCalls++;
            this.factions = content;
        }

        @Override
        public String readPlayers() {
            return this.players;
        }

        @Override
        public void writePlayers(String content) {
            this.writePlayersCalls++;
            this.players = content;
        }

        @Override
        public void deletePlayers() {
            this.deletePlayersCalls++;
            this.players = null;
        }
    }

    private static final class FakeJsonCodec implements FactionsJsonCodec {

        private final Map<UUID, Faction> decodedFactions = new HashMap<>();
        private final Map<UUID, FactionPlayer> decodedPlayers = new HashMap<>();
        private Map<UUID, Faction> lastEncodedFactions;
        private Map<UUID, FactionPlayer> lastEncodedPlayers;
        private String lastDecodedFactions;
        private String lastDecodedPlayers;
        private int decodeCalls;

        @Override
        public String encodeFactions(Map<UUID, Faction> factions) {
            this.lastEncodedFactions = factions;
            return "encoded-factions";
        }

        @Override
        public Map<UUID, Faction> decodeFactions(String content) {
            this.decodeCalls++;
            this.lastDecodedFactions = content;
            return this.decodedFactions;
        }

        @Override
        public String encodePlayers(Map<UUID, FactionPlayer> players) {
            this.lastEncodedPlayers = players;
            return "encoded-players";
        }

        @Override
        public Map<UUID, FactionPlayer> decodePlayers(String content) {
            this.decodeCalls++;
            this.lastDecodedPlayers = content;
            return this.decodedPlayers;
        }
    }
}
