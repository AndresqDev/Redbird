package me.qiooip.lazarus.modules.conquest.storage;

import me.qiooip.lazarus.games.conquest.ConquestData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonConquestRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorDoesNotCreateDirectoryOrFile() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "conquest.json");

        new JsonConquestRepository(file, new StubCodec());

        assertFalse(parent.exists());
        assertFalse(file.exists());
    }

    @Test
    void loadCreatesMissingDirectoryAndFileAndReturnsNewDataWithoutContent() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "conquest.json");
        StubCodec codec = new StubCodec();
        JsonConquestRepository repository = new JsonConquestRepository(file, codec);

        ConquestLoadResult result = repository.load();

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
        assertFalse(result.isContentPresent());
        assertTrue(result.getConquest() instanceof ConquestData);
        assertTrue(result.getConquest().getCuboids().values().stream().allMatch(java.util.Objects::isNull));
        assertNull(result.getConquest().getCuboids().get(me.qiooip.lazarus.games.conquest.ZoneType.RED));
        assertEquals(0, codec.deserializeCalls);
    }

    @Test
    void loadReadsExistingContentAndPropagatesCodecFailureAndNullDeserialization() throws Exception {
        File file = new File(this.tempDir.toFile(), "conquest.json");
        Files.write(file.toPath(), "line1\n line2".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        ConquestData data = new ConquestData();
        codec.deserialized = data;
        JsonConquestRepository repository = new JsonConquestRepository(file, codec);

        ConquestLoadResult result = repository.load();

        assertTrue(result.isContentPresent());
        assertSame(data, result.getConquest());
        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2", codec.lastContent);

        codec.deserialized = null;
        result = repository.load();
        assertTrue(result.isContentPresent());
        assertNull(result.getConquest());

        codec.failure = new IllegalStateException("decode failed");
        assertSame(codec.failure, assertThrows(IllegalStateException.class, repository::load));
    }

    @Test
    void saveCreatesDirectoryAndFileAndWritesExactUtf8() throws Exception {
        File parent = new File(this.tempDir.toFile(), "nested");
        File file = new File(parent, "conquest.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "{\"cuboids\":{}}\n";
        JsonConquestRepository repository = new JsonConquestRepository(file, codec);
        ConquestData data = new ConquestData();

        repository.save(data);

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertSame(data, codec.lastSerialized);
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    private static final class StubCodec implements ConquestJsonCodec {

        private String serialized = "";
        private ConquestData deserialized;
        private ConquestData lastSerialized;
        private String lastContent;
        private int deserializeCalls;
        private RuntimeException failure;

        @Override
        public String serialize(ConquestData conquest) {
            this.lastSerialized = conquest;
            return this.serialized;
        }

        @Override
        public ConquestData deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.deserialized;
        }
    }
}
