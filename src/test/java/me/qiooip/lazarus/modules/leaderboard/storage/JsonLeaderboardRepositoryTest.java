package me.qiooip.lazarus.modules.leaderboard.storage;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardJsonCodec;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLoadResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonLeaderboardRepositoryTest {

    @TempDir
    Path temporaryDirectory;

    private static final class RecordingCodec implements LeaderboardJsonCodec {

        private final Map<Class<?>, Object> results = new HashMap<>();
        private final List<String> deserializeContents = new ArrayList<>();
        private final List<Class<?>> deserializeTypes = new ArrayList<>();
        private final List<Object> serializeValues = new ArrayList<>();
        private final List<Class<?>> serializeTypes = new ArrayList<>();
        private final List<String> serialized = new ArrayList<>();
        private RuntimeException deserializeFailure;
        private RuntimeException serializeFailure;

        @Override
        @SuppressWarnings("unchecked")
        public <T> T deserialize(String content, Class<T> type) {
            this.deserializeContents.add(content);
            this.deserializeTypes.add(type);
            if(this.deserializeFailure != null) {
                throw this.deserializeFailure;
            }
            return (T) this.results.get(type);
        }

        @Override
        public String serialize(Object value, Class<?> type) {
            this.serializeValues.add(value);
            this.serializeTypes.add(type);
            if(this.serializeFailure != null) {
                throw this.serializeFailure;
            }
            return this.serialized.isEmpty() ? "SERIALIZED" : this.serialized.remove(0);
        }
    }

    private File file(String name) {
        return this.temporaryDirectory.resolve("leaderboards").resolve(name).toFile();
    }

    @Test
    void loadCreatesParentDirectoryAndEmptyFilesThenReturnsNewEmptyHolders() {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        RecordingCodec codec = new RecordingCodec();
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);

        LeaderboardLoadResult result = repository.load();

        assertTrue(playersFile.getParentFile().isDirectory());
        assertTrue(playersFile.isFile());
        assertTrue(factionsFile.isFile());
        assertEquals(0L, playersFile.length());
        assertEquals(0L, factionsFile.length());
        assertTrue(result.getPlayers().getTopKills().isEmpty());
        assertTrue(result.getPlayers().getTopDeaths().isEmpty());
        assertTrue(result.getPlayers().getTopBalance().isEmpty());
        assertTrue(result.getPlayers().getTopHighestKillstreak().isEmpty());
        assertTrue(result.getFactions().getTopKills().isEmpty());
        assertTrue(result.getFactions().getTopPoints().isEmpty());
        assertTrue(result.getFactions().getTopBalance().isEmpty());
        assertTrue(result.getFactions().getTopKothsCapped().isEmpty());
        assertTrue(codec.deserializeContents.isEmpty());
        assertTrue(codec.serializeValues.isEmpty());
    }

    @Test
    void loadStripsLineBreaksAndParsesPlayersBeforeFactions() throws IOException {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        Files.createDirectories(playersFile.getParentFile().toPath());
        Files.write(playersFile.toPath(), "line1\nline2\n".getBytes(StandardCharsets.UTF_8));
        Files.write(factionsFile.toPath(), "other\nline\n".getBytes(StandardCharsets.UTF_8));
        RecordingCodec codec = new RecordingCodec();
        PlayerCacheHolder players = new PlayerCacheHolder();
        FactionCacheHolder factions = new FactionCacheHolder();
        codec.results.put(PlayerCacheHolder.class, players);
        codec.results.put(FactionCacheHolder.class, factions);
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);

        LeaderboardLoadResult result = repository.load();

        assertSame(players, result.getPlayers());
        assertSame(factions, result.getFactions());
        assertEquals(2, codec.deserializeContents.size());
        assertEquals("line1line2", codec.deserializeContents.get(0));
        assertEquals(PlayerCacheHolder.class, codec.deserializeTypes.get(0));
        assertEquals("otherline", codec.deserializeContents.get(1));
        assertEquals(FactionCacheHolder.class, codec.deserializeTypes.get(1));
    }

    @Test
    void loadDelegatesNullJsonToCodecAndPropagatesNullHolder() throws IOException {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        Files.createDirectories(playersFile.getParentFile().toPath());
        Files.write(playersFile.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        Files.write(factionsFile.toPath(), "factions".getBytes(StandardCharsets.UTF_8));
        RecordingCodec codec = new RecordingCodec();
        FactionCacheHolder factions = new FactionCacheHolder();
        codec.results.put(PlayerCacheHolder.class, null);
        codec.results.put(FactionCacheHolder.class, factions);
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);

        LeaderboardLoadResult result = repository.load();

        assertNull(result.getPlayers());
        assertSame(factions, result.getFactions());
        assertEquals("null", codec.deserializeContents.get(0));
    }

    @Test
    void loadPropagatesDeserializeFailureAfterCreatingFiles() throws IOException {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        Files.createDirectories(playersFile.getParentFile().toPath());
        try {
            Files.write(playersFile.toPath(), "bad".getBytes(StandardCharsets.UTF_8));
        } catch(IOException error) {
            throw new IllegalStateException(error);
        }
        RecordingCodec codec = new RecordingCodec();
        codec.deserializeFailure = new IllegalStateException("bad json");
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);

        assertThrows(IllegalStateException.class, repository::load);
        assertTrue(playersFile.isFile());
        assertFalse(factionsFile.exists());
    }

    @Test
    void saveWritesOnlyNonNullHoldersInOrderWithCodecTypesAndNoNewline() throws IOException {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        RecordingCodec codec = new RecordingCodec();
        codec.serialized.add("PLAYERS");
        codec.serialized.add("FACTIONS");
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);
        PlayerCacheHolder players = new PlayerCacheHolder();
        FactionCacheHolder factions = new FactionCacheHolder();

        repository.save(players, factions);

        assertEquals("PLAYERS", new String(Files.readAllBytes(playersFile.toPath()), StandardCharsets.UTF_8));
        assertEquals("FACTIONS", new String(Files.readAllBytes(factionsFile.toPath()), StandardCharsets.UTF_8));
        assertEquals(2, codec.serializeValues.size());
        assertSame(players, codec.serializeValues.get(0));
        assertSame(factions, codec.serializeValues.get(1));
        assertEquals(PlayerCacheHolder.class, codec.serializeTypes.get(0));
        assertEquals(FactionCacheHolder.class, codec.serializeTypes.get(1));
    }

    @Test
    void saveNullHoldersSkipsTheirFilesAndLeavesExistingContentUntouched() throws IOException {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        Files.createDirectories(playersFile.getParentFile().toPath());
        Files.write(playersFile.toPath(), "OLD_PLAYERS".getBytes(StandardCharsets.UTF_8));
        Files.write(factionsFile.toPath(), "OLD_FACTIONS".getBytes(StandardCharsets.UTF_8));
        RecordingCodec codec = new RecordingCodec();
        codec.serialized.add("NEW_FACTIONS");
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);
        FactionCacheHolder factions = new FactionCacheHolder();

        repository.save(null, factions);
        assertEquals("OLD_PLAYERS", new String(Files.readAllBytes(playersFile.toPath()), StandardCharsets.UTF_8));
        assertEquals("NEW_FACTIONS", new String(Files.readAllBytes(factionsFile.toPath()), StandardCharsets.UTF_8));
        assertEquals(1, codec.serializeValues.size());

        Files.write(playersFile.toPath(), "STILL_OLD".getBytes(StandardCharsets.UTF_8));
        repository.save(null, null);
        assertEquals("STILL_OLD", new String(Files.readAllBytes(playersFile.toPath()), StandardCharsets.UTF_8));
        assertEquals("NEW_FACTIONS", new String(Files.readAllBytes(factionsFile.toPath()), StandardCharsets.UTF_8));
        assertEquals(1, codec.serializeValues.size());
    }

    @Test
    void saveCreatesMissingDirectoryAndFiles() {
        File playersFile = this.temporaryDirectory.resolve("missing/players.json").toFile();
        File factionsFile = this.temporaryDirectory.resolve("missing/factions.json").toFile();
        RecordingCodec codec = new RecordingCodec();
        codec.serialized.add("P");
        codec.serialized.add("F");
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);

        repository.save(new PlayerCacheHolder(), new FactionCacheHolder());

        assertTrue(playersFile.getParentFile().isDirectory());
        assertEquals("P", this.read(playersFile));
        assertEquals("F", this.read(factionsFile));
    }

    @Test
    void saveSerializeFailureLeavesCreatedFileUntouchedAndPropagates() throws IOException {
        File playersFile = this.file("players.json");
        File factionsFile = this.file("factions.json");
        RecordingCodec codec = new RecordingCodec();
        codec.serializeFailure = new IllegalStateException("serialize failed");
        JsonLeaderboardRepository repository = new JsonLeaderboardRepository(playersFile, factionsFile, codec);

        assertThrows(IllegalStateException.class, () -> repository.save(new PlayerCacheHolder(),
            new FactionCacheHolder()));

        assertTrue(playersFile.isFile());
        assertEquals(0L, playersFile.length());
        assertFalse(factionsFile.exists());
    }

    private String read(File file) {
        try {
            return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        } catch(IOException error) {
            throw new IllegalStateException(error);
        }
    }
}
