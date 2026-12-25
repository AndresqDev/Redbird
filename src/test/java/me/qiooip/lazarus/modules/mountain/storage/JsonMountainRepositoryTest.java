package me.qiooip.lazarus.modules.mountain.storage;

import me.qiooip.lazarus.games.mountain.MountainData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonMountainRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorDoesNotCreateDirectoryOrFileUntilUsed() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "mountains.json");

        new JsonMountainRepository(file, new StubCodec());

        assertFalse(parent.exists());
        assertFalse(file.exists());
    }

    @Test
    void loadCreatesMissingDirectoryAndEmptyFileAndReturnsEmptyListWithoutCodec() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "mountains.json");
        StubCodec codec = new StubCodec();
        JsonMountainRepository repository = new JsonMountainRepository(file, codec);

        List<MountainData> data = repository.load();

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
        assertEquals(0, codec.deserializeCalls);
        assertTrue(data.isEmpty());
        data.add(org.mockito.Mockito.mock(MountainData.class));
        assertEquals(1, data.size());
    }

    @Test
    void loadReadsExistingContentWithoutNewlinesAndReturnsCodecList() throws Exception {
        File file = new File(this.tempDir.toFile(), "mountains.json");
        Files.write(file.toPath(), "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        List<MountainData> data = new ArrayList<>();
        data.add(org.mockito.Mockito.mock(MountainData.class));
        codec.deserialized = data;
        JsonMountainRepository repository = new JsonMountainRepository(file, codec);

        assertSame(data, repository.load());
        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
    }

    @Test
    void loadPropagatesCodecFailureAndNullDeserializedList() throws Exception {
        File file = new File(this.tempDir.toFile(), "mountains.json");
        Files.write(file.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = null;
        JsonMountainRepository repository = new JsonMountainRepository(file, codec);

        assertNull(repository.load());

        codec.failure = new IllegalStateException("decode failed");

        assertSame(codec.failure, assertThrows(IllegalStateException.class, repository::load));
    }

    @Test
    void saveCreatesMissingFileAndWritesExactUtf8Output() throws Exception {
        File parent = new File(this.tempDir.toFile(), "nested");
        File file = new File(parent, "mountains.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "[]\n";
        JsonMountainRepository repository = new JsonMountainRepository(file, codec);
        List<MountainData> data = Collections.singletonList(org.mockito.Mockito.mock(MountainData.class));

        repository.save(data);

        assertTrue(file.isFile());
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertSame(data, codec.lastSaved);
    }

    private static final class StubCodec implements MountainJsonCodec {

        private String serialized = "";
        private List<MountainData> deserialized = new ArrayList<>();
        private String lastContent;
        private List<MountainData> lastSaved;
        private int deserializeCalls;
        private RuntimeException failure;

        @Override
        public String serialize(List<MountainData> mountains) {
            this.lastSaved = mountains;
            return this.serialized;
        }

        @Override
        public List<MountainData> deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.deserialized;
        }
    }
}
