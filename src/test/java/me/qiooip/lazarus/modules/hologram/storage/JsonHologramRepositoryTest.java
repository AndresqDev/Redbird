package me.qiooip.lazarus.modules.hologram.storage;

import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.bukkit.StaticHologram;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonHologramRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorDoesNotCreateDirectoryOrFileUntilUsed() {
        File parent = new File(this.tempDir.toFile(), "holograms");
        File file = new File(parent, "holograms.json");

        new JsonHologramRepository(file, new StubCodec());

        assertFalse(parent.exists());
        assertFalse(file.exists());
    }

    @Test
    void loadCreatesMissingDirectoryAndEmptyFileAndReturnsMutableEmptyList() {
        File parent = new File(this.tempDir.toFile(), "holograms");
        File file = new File(parent, "holograms.json");
        StubCodec codec = new StubCodec();
        JsonHologramRepository repository = new JsonHologramRepository(file, codec);

        List<Hologram> loaded = repository.load();

        assertTrue(parent.isDirectory());
        assertTrue(file.isFile());
        assertEquals(0L, file.length());
        assertEquals(0, codec.deserializeCalls);
        assertTrue(loaded.isEmpty());
        loaded.add(new StaticHologram());
        assertEquals(1, loaded.size());
    }

    @Test
    void loadPreservesExistingFileContentAndConcatenatesLinesWithoutNewlines() throws Exception {
        File file = new File(this.tempDir.toFile(), "holograms.json");
        Files.write(file.toPath(), "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = Arrays.asList(new StaticHologram(), new StaticHologram());
        JsonHologramRepository repository = new JsonHologramRepository(file, codec);

        List<Hologram> loaded = repository.load();

        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
        assertSame(codec.deserialized, loaded);
        assertEquals("line1\n line2\r\nline3",
            new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    @Test
    void loadReturnsNullWhenCodecReturnsNullForNonNullContent() throws Exception {
        File file = new File(this.tempDir.toFile(), "holograms.json");
        Files.write(file.toPath(), "null".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.deserialized = null;
        JsonHologramRepository repository = new JsonHologramRepository(file, codec);

        assertNull(repository.load());
        assertEquals("null", codec.lastContent);
    }

    @Test
    void loadPropagatesCodecFailure() throws Exception {
        File file = new File(this.tempDir.toFile(), "holograms.json");
        Files.write(file.toPath(), "[{}]".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        codec.failure = new IllegalStateException("decode failed");
        JsonHologramRepository repository = new JsonHologramRepository(file, codec);

        IllegalStateException error = org.junit.jupiter.api.Assertions.assertThrows(
            IllegalStateException.class, repository::load);

        assertSame(codec.failure, error);
    }

    @Test
    void saveCreatesMissingFileAndWritesExactUtf8OutputWithoutNewline() throws Exception {
        File parent = new File(this.tempDir.toFile(), "nested");
        File file = new File(parent, "holograms.json");
        StubCodec codec = new StubCodec();
        codec.serialized = "{\n  \"world\": \"\u00f1\"\n}";
        JsonHologramRepository repository = new JsonHologramRepository(file, codec);
        List<Hologram> holograms = Collections.singletonList(new StaticHologram());

        repository.save(holograms);

        assertTrue(file.isFile());
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertSame(holograms, codec.lastSaved);
    }

    @Test
    void savePreservesExistingEmptyFileThenOverwrites() throws Exception {
        File file = new File(this.tempDir.toFile(), "holograms.json");
        assertTrue(file.createNewFile());
        StubCodec codec = new StubCodec();
        codec.serialized = "[]";
        JsonHologramRepository repository = new JsonHologramRepository(file, codec);

        repository.save(new ArrayList<>());

        assertEquals("[]", new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
    }

    private static final class StubCodec implements HologramJsonCodec {

        private String serialized = "";
        private List<Hologram> deserialized = new ArrayList<>();
        private String lastContent;
        private List<Hologram> lastSaved;
        private int deserializeCalls;
        private RuntimeException failure;

        @Override
        public String serialize(List<Hologram> holograms) {
            this.lastSaved = holograms;
            return this.serialized;
        }

        @Override
        public List<Hologram> deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.deserialized;
        }
    }
}
