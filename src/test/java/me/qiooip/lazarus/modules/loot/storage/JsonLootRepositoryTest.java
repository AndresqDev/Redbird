package me.qiooip.lazarus.modules.loot.storage;

import me.qiooip.lazarus.games.loot.LootData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonLootRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorCreatesMissingParentDirectoryAndEmptyFile() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "loot.json");
        StubCodec codec = new StubCodec();

        new JsonLootRepository(file, codec);

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
    }

    @Test
    void constructorPreservesExistingFileContent() throws Exception {
        File file = new File(this.tempDir.toFile(), "loot.json");
        Files.write(file.toPath(), "existing".getBytes(StandardCharsets.UTF_8));

        new JsonLootRepository(file, new StubCodec());

        assertEquals("existing", new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    void loadEmptyFileReturnsEmptyMutableListWithoutCallingCodec() {
        File file = new File(this.tempDir.toFile(), "loot.json");
        StubCodec codec = new StubCodec();
        JsonLootRepository repository = new JsonLootRepository(file, codec);

        List<LootData> loaded = repository.load();

        assertTrue(loaded.isEmpty());
        assertEquals(0, codec.deserializeCalls);
        loaded.add(new LootData());
        assertEquals(1, loaded.size());
    }

    @Test
    void loadConcatenatesLinesWithoutNewlinesAndReturnsCodecResultDirectly() throws Exception {
        File file = new File(this.tempDir.toFile(), "loot.json");
        Files.write(file.toPath(), "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = Arrays.asList(new LootData(), new LootData());
        JsonLootRepository repository = new JsonLootRepository(file, codec);

        List<LootData> loaded = repository.load();

        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
        assertSame(codec.deserialized, loaded);
    }

    @Test
    void loadReturnsNullWhenCodecReturnsNullForNonNullContent() throws Exception {
        File file = new File(this.tempDir.toFile(), "loot.json");
        Files.write(file.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = null;
        JsonLootRepository repository = new JsonLootRepository(file, codec);

        assertNull(repository.load());
        assertEquals("null", codec.lastContent);
    }

    @Test
    void saveWritesExactUtf8CodecOutputWithoutTrailingNewline() throws Exception {
        File file = new File(this.tempDir.toFile(), "loot.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "{\n  \"name\": \"\u00f1\"\n}";
        JsonLootRepository repository = new JsonLootRepository(file, codec);
        List<LootData> loots = Collections.singletonList(new LootData());

        repository.save(loots);

        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertSame(loots, codec.lastSaved);
    }

    private static final class StubCodec implements LootJsonCodec {

        private String serialized = "";
        private List<LootData> deserialized = new ArrayList<>();
        private String lastContent;
        private List<LootData> lastSaved;
        private int deserializeCalls;

        @Override
        public String serialize(List<LootData> loots) {
            this.lastSaved = loots;
            return this.serialized;
        }

        @Override
        public List<LootData> deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            return this.deserialized;
        }
    }
}
