package me.qiooip.lazarus.modules.dtc.storage;

import me.qiooip.lazarus.games.dtc.DtcData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonDtcRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorDoesNotCreateDirectoryOrFileUntilUsed() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "dtc.json");

        new JsonDtcRepository(file, new StubCodec());

        assertFalse(parent.exists());
        assertFalse(file.exists());
    }

    @Test
    void loadCreatesMissingDirectoryAndEmptyFileAndReturnsEmptyDataWithoutCodec() {
        File parent = new File(this.tempDir.toFile(), "games");
        File file = new File(parent, "dtc.json");
        StubCodec codec = new StubCodec();
        JsonDtcRepository repository = new JsonDtcRepository(file, codec);

        DtcData data = repository.load();

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
        assertEquals(0, codec.deserializeCalls);
        assertNotNull(data);
        assertNull(data.getLocation());
    }

    @Test
    void loadReadsExistingContentWithoutNewlinesAndReturnsCodecData() throws Exception {
        File file = new File(this.tempDir.toFile(), "dtc.json");
        Files.write(file.toPath(), "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        DtcData data = new DtcData();
        codec.deserialized = data;
        JsonDtcRepository repository = new JsonDtcRepository(file, codec);

        assertSame(data, repository.load());
        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
    }

    @Test
    void loadReturnsNullAndPropagatesCodecFailure() throws Exception {
        File file = new File(this.tempDir.toFile(), "dtc.json");
        Files.write(file.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = null;
        JsonDtcRepository repository = new JsonDtcRepository(file, codec);

        assertNull(repository.load());
        assertEquals("null", codec.lastContent);

        codec.failure = new IllegalStateException("decode failed");

        assertSame(codec.failure, assertThrows(IllegalStateException.class, repository::load));
    }

    @Test
    void saveCreatesMissingFileAndWritesExactUtf8Output() throws Exception {
        File parent = new File(this.tempDir.toFile(), "nested");
        File file = new File(parent, "dtc.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "{\n  \"location\": null\n}";
        JsonDtcRepository repository = new JsonDtcRepository(file, codec);
        DtcData data = new DtcData();

        repository.save(data);

        assertTrue(file.isFile());
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertSame(data, codec.lastSaved);
    }

    private static final class StubCodec implements DtcJsonCodec {

        private String serialized = "";
        private DtcData deserialized = new DtcData();
        private String lastContent;
        private DtcData lastSaved;
        private int deserializeCalls;
        private RuntimeException failure;

        @Override
        public String serialize(DtcData data) {
            this.lastSaved = data;
            return this.serialized;
        }

        @Override
        public DtcData deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.deserialized;
        }
    }
}
