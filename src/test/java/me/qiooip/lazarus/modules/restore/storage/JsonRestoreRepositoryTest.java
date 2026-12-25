package me.qiooip.lazarus.modules.restore.storage;

import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.support.MutableClock;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonRestoreRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorAndEmptySaveDoNotCreateDirectory() {
        File directory = new File(this.tempDir.toFile(), "restore");
        StubCodec codec = new StubCodec();
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec,
            MutableClock.fixed(1_000L));

        assertFalse(directory.exists());

        repository.save(Collections.emptyMap());

        assertFalse(directory.exists());
        assertEquals(0, codec.serializeCalls);
    }

    @Test
    void loadWithoutDirectoryReturnsMutableEmptyMapWithoutCodec() {
        File directory = new File(this.tempDir.toFile(), "restore");
        StubCodec codec = new StubCodec();
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec,
            MutableClock.fixed(1_000L));

        Map<UUID, InventoryData> loaded = repository.load(48);

        assertTrue(loaded.isEmpty());
        loaded.put(UUID.randomUUID(), data());
        assertEquals(1, loaded.size());
        assertEquals(0, codec.deserializeCalls);
    }

    @Test
    void loadReadsFreshFilesWithoutNewlinesAndSkipsEmptyFiles() throws Exception {
        File directory = this.tempDir.resolve("restore").toFile();
        assertTrue(directory.mkdirs());
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        Files.write(new File(directory, first + ".json").toPath(),
            "line1\n line2\r\nline3".getBytes(StandardCharsets.UTF_8));
        Files.write(new File(directory, second + ".json").toPath(), new byte[0]);
        Files.write(new File(directory, "not-a-uuid.json").toPath(), new byte[0]);
        StubCodec codec = new StubCodec();
        InventoryData firstData = data();
        codec.result = firstData;
        MutableClock clock = MutableClock.fixed(Instant.now().toEpochMilli());
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec, clock);

        Map<UUID, InventoryData> loaded = repository.load(48);

        assertEquals(1, loaded.size());
        assertSame(firstData, loaded.get(first));
        assertEquals(1, codec.deserializeCalls);
        assertEquals("line1 line2line3", codec.lastContent);
    }

    @Test
    void loadKeepsFreshFilesAndDeletesExpiredFilesBasedOnCacheHours() throws Exception {
        File directory = this.tempDir.resolve("restore").toFile();
        assertTrue(directory.mkdirs());
        UUID id = UUID.randomUUID();
        File file = new File(directory, id + ".json");
        Files.write(file.toPath(), "fresh".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        InventoryData stored = data();
        codec.result = stored;
        MutableClock clock = MutableClock.fixed(Instant.now().toEpochMilli());
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec, clock);

        Map<UUID, InventoryData> freshLoaded = repository.load(48);

        assertTrue(file.exists());
        assertEquals(1, freshLoaded.size());
        assertSame(stored, freshLoaded.get(id));

        clock.setMillis(Instant.now().plus(50, ChronoUnit.HOURS).toEpochMilli());

        Map<UUID, InventoryData> afterExpired = repository.load(48);

        assertFalse(file.exists());
        assertTrue(afterExpired.isEmpty());

        Files.write(file.toPath(), "kept".getBytes(StandardCharsets.UTF_8));
        clock.setMillis(Instant.now().plus(50, ChronoUnit.HOURS).toEpochMilli());

        Map<UUID, InventoryData> kept = repository.load(50);

        assertTrue(file.exists());
        assertEquals(1, kept.size());
        assertSame(stored, kept.get(id));
    }

    @Test
    void loadPropagatesInvalidUuidAndCodecFailures() throws Exception {
        File directory = this.tempDir.resolve("restore").toFile();
        assertTrue(directory.mkdirs());
        Files.write(new File(directory, "not-a-uuid.json").toPath(), "x".getBytes(StandardCharsets.UTF_8));
        StubCodec codec = new StubCodec();
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec,
            MutableClock.fixed(Instant.now().toEpochMilli()));

        assertThrows(IllegalArgumentException.class, () -> repository.load(48));

        File invalid = new File(directory, "not-a-uuid.json");
        assertTrue(invalid.delete());
        UUID id = UUID.randomUUID();
        Files.write(new File(directory, id + ".json").toPath(), "data".getBytes(StandardCharsets.UTF_8));
        codec.failure = new IllegalStateException("decode failed");

        assertSame(codec.failure, assertThrows(IllegalStateException.class, () -> repository.load(48)));
    }

    @Test
    void saveCreatesDirectoryWritesExactUtf8AndOverwritesExistingFiles() throws Exception {
        File directory = new File(this.tempDir.toFile(), "nested/restore");
        UUID id = UUID.randomUUID();
        StubCodec codec = new StubCodec();
        codec.serialized = "{\"contents\":\"\",\"armor\":\"\"}\n";
        InventoryData data = data();
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec,
            MutableClock.fixed(1_000L));
        Map<UUID, InventoryData> dataMap = new HashMap<>();
        dataMap.put(id, data);

        repository.save(dataMap);

        File file = new File(directory, id + ".json");
        assertTrue(directory.isDirectory());
        assertTrue(file.isFile());
        assertSame(data, codec.lastSerializedData);
        assertEquals(codec.serialized, new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));

        codec.serialized = "second";
        repository.save(dataMap);

        assertEquals("second", new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        assertEquals(2, codec.serializeCalls);
    }

    @Test
    void deleteRemovesFileAndIgnoresMissingDirectory() throws Exception {
        File directory = new File(this.tempDir.toFile(), "restore");
        UUID id = UUID.randomUUID();
        StubCodec codec = new StubCodec();
        JsonRestoreRepository repository = new JsonRestoreRepository(directory, codec,
            MutableClock.fixed(1_000L));

        repository.delete(id);

        assertTrue(directory.mkdirs());
        File file = new File(directory, id + ".json");
        Files.write(file.toPath(), "content".getBytes(StandardCharsets.UTF_8));
        repository.delete(id);

        assertFalse(file.exists());
        repository.delete(id);
    }

    private static InventoryData data() {
        return new InventoryData(new ItemStack[0], new ItemStack[0]);
    }

    private static final class StubCodec implements RestoreJsonCodec {

        private String serialized = "";
        private InventoryData lastSerializedData;
        private int serializeCalls;
        private int deserializeCalls;
        private String lastContent;
        private InventoryData result;
        private RuntimeException failure;

        @Override
        public String serialize(InventoryData data) {
            this.serializeCalls++;
            this.lastSerializedData = data;
            return this.serialized;
        }

        @Override
        public InventoryData deserialize(String content) {
            this.deserializeCalls++;
            this.lastContent = content;
            if(this.failure != null) {
                throw this.failure;
            }
            return this.result;
        }
    }
}
