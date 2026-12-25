package me.qiooip.lazarus.modules.koth.storage;

import me.qiooip.lazarus.games.koth.KothData;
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
import static org.mockito.Mockito.mock;

class JsonKothRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorDoesNotCreateDirectoryOrFile() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "koths.json");

        new JsonKothRepository(file, new StubCodec());

        assertFalse(parent.exists());
        assertFalse(file.exists());
    }

    @Test
    void loadCreatesMissingDirectoryAndEmptyFileAndReturnsEmptyListWithoutContent() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "koths.json");
        StubCodec codec = new StubCodec();
        JsonKothRepository repository = new JsonKothRepository(file, codec);

        KothLoadResult result = repository.load();

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
        assertEquals(0, codec.deserializeCalls);
        assertFalse(result.isContentPresent());
        assertTrue(result.getKoths().isEmpty());
        result.getKoths().add(mock(KothData.class));
        assertEquals(1, result.getKoths().size());
    }

    @Test
    void loadReadsExistingContentWithoutNewlinesAndReturnsCodecList() throws Exception {
        File file = new File(this.tempDir.toFile(), "koths.json");
        Files.write(file.toPath(), "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        List<KothData> koths = new ArrayList<>();
        koths.add(mock(KothData.class));
        codec.deserialized = koths;
        JsonKothRepository repository = new JsonKothRepository(file, codec);

        KothLoadResult result = repository.load();

        assertTrue(result.isContentPresent());
        assertSame(koths, result.getKoths());
        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
    }

    @Test
    void loadPropagatesCodecFailureAndNullDeserializedList() throws Exception {
        File file = new File(this.tempDir.toFile(), "koths.json");
        Files.write(file.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = null;
        JsonKothRepository repository = new JsonKothRepository(file, codec);

        KothLoadResult result = repository.load();

        assertTrue(result.isContentPresent());
        assertNull(result.getKoths());

        codec.failure = new IllegalStateException("decode failed");

        assertSame(codec.failure, assertThrows(IllegalStateException.class, repository::load));
    }

    @Test
    void saveCreatesMissingDirectoryAndFileAndWritesExactUtf8Output() throws Exception {
        File parent = new File(this.tempDir.toFile(), "nested");
        File file = new File(parent, "koths.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "[]\n";
        JsonKothRepository repository = new JsonKothRepository(file, codec);
        List<KothData> koths = Collections.singletonList(mock(KothData.class));

        repository.save(koths);

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertSame(koths, codec.lastSaved);
    }

    private static final class StubCodec implements KothJsonCodec {

        private String serialized = "";
        private List<KothData> deserialized = new ArrayList<>();
        private String lastContent;
        private List<KothData> lastSaved;
        private int deserializeCalls;
        private RuntimeException failure;

        @Override
        public String serialize(List<KothData> koths) {
            this.lastSaved = koths;
            return this.serialized;
        }

        @Override
        public List<KothData> deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.deserialized;
        }
    }
}
