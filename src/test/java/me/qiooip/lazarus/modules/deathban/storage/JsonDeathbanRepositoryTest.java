package me.qiooip.lazarus.modules.deathban.storage;

import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanJsonCodec;
import me.qiooip.lazarus.modules.deathban.api.DeathbanLoadResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonDeathbanRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorDoesNotCreateDirectoryOrFileUntilUsed() {
        File parent = new File(this.tempDir.toFile(), "deathbans");
        File file = new File(parent, "deathbans.json");

        new JsonDeathbanRepository(file, new StubCodec());

        assertFalse(parent.exists());
        assertFalse(file.exists());
    }

    @Test
    void loadCreatesMissingDirectoryAndEmptyFileAndReturnsEmptyMutableMapWithoutCodec() {
        File parent = new File(this.tempDir.toFile(), "deathbans");
        File file = new File(parent, "deathbans.json");
        StubCodec codec = new StubCodec();
        JsonDeathbanRepository repository = new JsonDeathbanRepository(file, codec);

        DeathbanLoadResult result = repository.load();

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
        assertEquals(0, codec.deserializeCalls);
        assertFalse(result.isAnnounceLoaded());
        assertTrue(result.getDeathbans().isEmpty());
        result.getDeathbans().put(UUID.randomUUID(), new Deathban());
        assertEquals(1, result.getDeathbans().size());
    }

    @Test
    void loadReadsExistingContentWithoutNewlinesAndAnnouncesLoaded() throws Exception {
        File file = new File(this.tempDir.toFile(), "deathbans.json");
        Files.write(file.toPath(), "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        Map<UUID, Deathban> map = new HashMap<>();
        map.put(UUID.randomUUID(), new Deathban());
        codec.deserialized = map;
        JsonDeathbanRepository repository = new JsonDeathbanRepository(file, codec);

        DeathbanLoadResult result = repository.load();

        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
        assertTrue(result.isAnnounceLoaded());
        assertSame(map, result.getDeathbans());
    }

    @Test
    void loadReturnsNullEntriesWhenCodecReturnsNullForNonNullContent() throws Exception {
        File file = new File(this.tempDir.toFile(), "deathbans.json");
        Files.write(file.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = null;
        JsonDeathbanRepository repository = new JsonDeathbanRepository(file, codec);

        DeathbanLoadResult result = repository.load();

        assertTrue(result.isAnnounceLoaded());
        assertNull(result.getDeathbans());
        assertEquals("null", codec.lastContent);
    }

    @Test
    void loadPropagatesCodecFailure() throws Exception {
        File file = new File(this.tempDir.toFile(), "deathbans.json");
        Files.write(file.toPath(), "{}".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.failure = new IllegalStateException("decode failed");
        JsonDeathbanRepository repository = new JsonDeathbanRepository(file, codec);

        assertSame(codec.failure, assertThrows(IllegalStateException.class, repository::load));
    }

    @Test
    void saveCreatesMissingFileAndWritesExactUtf8Output() throws Exception {
        File parent = new File(this.tempDir.toFile(), "nested");
        File file = new File(parent, "deathbans.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "{\n  \"reason\": \"\u00f1\"\n}";
        JsonDeathbanRepository repository = new JsonDeathbanRepository(file, codec);
        Map<UUID, Deathban> map = Collections.singletonMap(UUID.randomUUID(), new Deathban());

        repository.save(map);

        assertTrue(file.isFile());
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertSame(map, codec.lastSaved);
    }

    private static final class StubCodec implements DeathbanJsonCodec {

        private String serialized = "";
        private Map<UUID, Deathban> deserialized = new HashMap<>();
        private String lastContent;
        private Map<UUID, Deathban> lastSaved;
        private int deserializeCalls;
        private RuntimeException failure;

        @Override
        public String serialize(Map<UUID, Deathban> deathbans) {
            this.lastSaved = deathbans;
            return this.serialized;
        }

        @Override
        public Map<UUID, Deathban> deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.deserialized;
        }
    }
}
