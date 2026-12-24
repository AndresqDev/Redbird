package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.modules.profiles.support.ProfileTestSupport;
import me.qiooip.lazarus.userdata.Userdata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonProfileStoreTest {

    @Test
    void missingFileReturnsMissingWithoutCallingCodec(@TempDir File directory) {
        FakeCodec codec = new FakeCodec();
        JsonProfileStore store = new JsonProfileStore(directory, codec);
        UUID uuid = UUID.randomUUID();

        ProfileLookup lookup = store.find(uuid);

        assertEquals(ProfileLookupStatus.MISSING, lookup.getStatus());
        assertNull(lookup.getUserdata());
        assertTrue(codec.deserialized.isEmpty());
    }

    @Test
    void existingFileDeserializesContentAfterLegacyLineConcatenation(@TempDir File directory) throws IOException {
        UUID uuid = UUID.randomUUID();
        Userdata expected = ProfileTestSupport.newUserdata(uuid, "Alice");
        FakeCodec codec = new FakeCodec();
        codec.byContent.put("{\"name\":\"Alice\"}", expected);
        Files.write(new File(directory, uuid + ".json").toPath(),
            "{\"name\":\n\"Alice\"}".getBytes(StandardCharsets.UTF_8));

        ProfileLookup lookup = new JsonProfileStore(directory, codec).find(uuid);

        assertEquals(ProfileLookupStatus.READ, lookup.getStatus());
        assertSame(expected, lookup.getUserdata());
        assertEquals(1, codec.deserialized.size());
        assertEquals("{\"name\":\"Alice\"}", codec.deserialized.get(0));
    }

    @Test
    void existingEmptyFileReturnsUnreadableWithoutCallingCodec(@TempDir File directory) throws IOException {
        UUID uuid = UUID.randomUUID();
        File file = new File(directory, uuid + ".json");
        assertTrue(file.createNewFile());
        FakeCodec codec = new FakeCodec();

        ProfileLookup lookup = new JsonProfileStore(directory, codec).find(uuid);

        assertEquals(ProfileLookupStatus.UNREADABLE, lookup.getStatus());
        assertNull(lookup.getUserdata());
        assertTrue(codec.deserialized.isEmpty());
    }

    @Test
    void existingWhitespaceOnlyFileReturnsUnreadable(@TempDir File directory) throws IOException {
        UUID uuid = UUID.randomUUID();
        Files.write(new File(directory, uuid + ".json").toPath(), "\n\n".getBytes(StandardCharsets.UTF_8));
        FakeCodec codec = new FakeCodec();

        ProfileLookup lookup = new JsonProfileStore(directory, codec).find(uuid);

        assertEquals(ProfileLookupStatus.UNREADABLE, lookup.getStatus());
        assertTrue(codec.deserialized.isEmpty());
    }

    @Test
    void nullCodecResultIsReturnedAsReadWithNullUserdata(@TempDir File directory) throws IOException {
        UUID uuid = UUID.randomUUID();
        Files.write(new File(directory, uuid + ".json").toPath(), "null".getBytes(StandardCharsets.UTF_8));
        FakeCodec codec = new FakeCodec();
        codec.defaultUserdata = null;

        ProfileLookup lookup = new JsonProfileStore(directory, codec).find(uuid);

        assertEquals(ProfileLookupStatus.READ, lookup.getStatus());
        assertNull(lookup.getUserdata());
        assertEquals("null", codec.deserialized.get(0));
    }

    @Test
    void saveCreatesMissingDirectoryAndUsesPassedUuidForFileName(@TempDir File directory) throws IOException {
        File nested = new File(directory, "userdata");
        FakeCodec codec = new FakeCodec();
        codec.serializedOutput = "first-content";
        UUID targetId = UUID.randomUUID();
        Userdata data = ProfileTestSupport.newUserdata(UUID.randomUUID(), "Alice");
        JsonProfileStore store = new JsonProfileStore(nested, codec);

        store.save(targetId, data);

        assertTrue(nested.isDirectory());
        File file = new File(nested, targetId + ".json");
        assertTrue(file.isFile());
        assertFalse(new File(nested, data.getUuid() + ".json").exists());
        assertEquals("first-content", read(file));
        assertEquals(1, codec.serialized.size());
        assertSame(data, codec.serialized.get(0));

        codec.serializedOutput = "second";
        store.save(targetId, data);
        assertEquals("second", read(file));
        assertEquals(2, codec.serialized.size());
    }

    @Test
    void saveThenFindDeserializesWrittenContentWithoutNewlines(@TempDir File directory) {
        UUID uuid = UUID.randomUUID();
        Userdata expected = ProfileTestSupport.newUserdata(uuid, "Alice");
        FakeCodec codec = new FakeCodec();
        codec.serializedOutput = "line-one\nline-two";
        codec.byContent.put("line-oneline-two", expected);
        JsonProfileStore store = new JsonProfileStore(directory, codec);

        store.save(uuid, expected);
        ProfileLookup lookup = store.find(uuid);

        assertEquals(ProfileLookupStatus.READ, lookup.getStatus());
        assertSame(expected, lookup.getUserdata());
        assertEquals("line-oneline-two", codec.deserialized.get(0));
    }

    @Test
    void deleteAllDeletesDirectoryOnlyWhenEmptyAndNeverRecursively(@TempDir File directory) throws IOException {
        File userdata = new File(directory, "userdata");
        assertTrue(userdata.mkdir());
        File file = new File(userdata, "profile.json");
        assertTrue(file.createNewFile());
        JsonProfileStore store = new JsonProfileStore(userdata, new FakeCodec());

        store.deleteAll();

        assertTrue(userdata.exists());
        assertTrue(file.exists());

        Files.delete(file.toPath());
        store.deleteAll();

        assertFalse(userdata.exists());

        store.deleteAll();
        assertFalse(userdata.exists());
    }

    private static String read(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    }

    private static final class FakeCodec implements ProfileJsonCodec {

        private final Map<String, Userdata> byContent = new HashMap<>();
        private final List<String> deserialized = new ArrayList<>();
        private final List<Userdata> serialized = new ArrayList<>();
        private Userdata defaultUserdata;
        private String serializedOutput = "encoded";

        @Override
        public String serialize(Userdata userdata) {
            this.serialized.add(userdata);
            return this.serializedOutput;
        }

        @Override
        public Userdata deserialize(String content) {
            this.deserialized.add(content);
            return this.byContent.containsKey(content) ? this.byContent.get(content) : this.defaultUserdata;
        }
    }
}
