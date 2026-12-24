package me.qiooip.lazarus.modules.kits.storage;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class YamlKitRepositoryTest {

    @Test
    void loadsSectionsInFileOrderWithLegacyDefaults(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        write(file, "First:\n"
            + "  type: NORMAL\n"
            + "  delay: 0\n"
            + "  contents: \"abc\"\n"
            + "  armor: \"def\"\n"
            + "Second:\n"
            + "  type: KITMAP\n"
            + "  delay: -1\n"
            + "  contents: \"\"\n"
            + "  armor: \"\"\n"
            + "Missing:\n"
            + "  delay: 7\n");

        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        List<KitRecord> records = repository.load();

        assertEquals(3, records.size());

        assertEquals("First", records.get(0).getName());
        assertEquals("NORMAL", records.get(0).getType());
        assertEquals(0, records.get(0).getDelay());
        assertEquals("abc", records.get(0).getContents());
        assertEquals("def", records.get(0).getArmor());

        assertEquals("Second", records.get(1).getName());
        assertEquals("KITMAP", records.get(1).getType());
        assertEquals(-1, records.get(1).getDelay());
        assertEquals("", records.get(1).getContents());
        assertEquals("", records.get(1).getArmor());

        assertEquals("Missing", records.get(2).getName());
        assertNull(records.get(2).getType());
        assertEquals(7, records.get(2).getDelay());
        assertNull(records.get(2).getContents());
        assertNull(records.get(2).getArmor());
    }

    @Test
    void saveAllWritesExactKeysAndPreservesOtherSections(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        write(file, "Existing:\n"
            + "  type: SPECIAL\n"
            + "  delay: -1\n"
            + "  contents: \"old-contents\"\n"
            + "  armor: \"old-armor\"\n");

        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        repository.load();
        repository.saveAll(Collections.singletonList(new KitRecord("New", "NORMAL", 5, "new-contents", "new-armor")));

        YamlConfiguration saved = load(file);
        assertEquals("SPECIAL", saved.getString("Existing.type"));
        assertEquals(-1, saved.getInt("Existing.delay"));
        assertEquals("old-contents", saved.getString("Existing.contents"));
        assertEquals("old-armor", saved.getString("Existing.armor"));

        assertEquals("NORMAL", saved.getString("New.type"));
        assertEquals(5, saved.getInt("New.delay"));
        assertEquals("new-contents", saved.getString("New.contents"));
        assertEquals("new-armor", saved.getString("New.armor"));
        assertTrue(saved.isConfigurationSection("New"));
    }

    @Test
    void saveAllWritesEmptyStringsAndEmptyListStillSavesConfiguration(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        write(file, "Existing:\n"
            + "  type: NORMAL\n"
            + "  delay: 1\n"
            + "  contents: \"c\"\n"
            + "  armor: \"a\"\n");

        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        repository.load();
        repository.saveAll(Collections.singletonList(new KitRecord("Empty", "KITMAP", 0, "", "")));

        YamlConfiguration saved = load(file);
        assertEquals("", saved.getString("Empty.contents"));
        assertEquals("", saved.getString("Empty.armor"));

        repository.saveAll(Collections.emptyList());
        YamlConfiguration afterEmptySave = load(file);
        assertEquals("KITMAP", afterEmptySave.getString("Empty.type"));
        assertEquals("NORMAL", afterEmptySave.getString("Existing.type"));
    }

    @Test
    void removeDeletesSectionAndSavesImmediately(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        write(file, "Alpha:\n"
            + "  type: NORMAL\n"
            + "  delay: 2\n"
            + "  contents: \"a\"\n"
            + "  armor: \"b\"\n"
            + "Beta:\n"
            + "  type: KITMAP\n"
            + "  delay: 3\n"
            + "  contents: \"c\"\n"
            + "  armor: \"d\"\n");

        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        repository.load();
        repository.remove("Alpha");

        YamlConfiguration saved = load(file);
        assertFalse(saved.contains("Alpha"));
        assertEquals("KITMAP", saved.getString("Beta.type"));
        assertEquals(3, saved.getInt("Beta.delay"));

        repository.remove("Missing");
        assertFalse(load(file).contains("Missing"));
        assertEquals("KITMAP", load(file).getString("Beta.type"));
    }

    @Test
    void missingFileCopiesDefaultResourceThenLoads(@TempDir File directory) throws IOException {
        File file = new File(new File(directory, "nested"), "kits.yml");
        String defaults = "Starter:\n"
            + "  type: NORMAL\n"
            + "  delay: -1\n"
            + "  contents: \"starter-contents\"\n"
            + "  armor: \"starter-armor\"\n";

        YamlKitRepository repository = new YamlKitRepository(file,
            () -> new ByteArrayInputStream(defaults.getBytes(StandardCharsets.UTF_8)));

        List<KitRecord> records = repository.load();

        assertTrue(file.exists());
        assertEquals(1, records.size());
        assertEquals("Starter", records.get(0).getName());
        assertEquals("normal", records.get(0).getType().toLowerCase());
        assertEquals(-1, records.get(0).getDelay());
        assertEquals("starter-contents", records.get(0).getContents());
        assertEquals("starter-armor", records.get(0).getArmor());
    }

    @Test
    void missingFileWithoutEmbeddedResourceFails(@TempDir File directory) {
        File file = new File(directory, "kits.yml");
        YamlKitRepository repository = new YamlKitRepository(file, () -> null);

        assertThrows(IllegalArgumentException.class, repository::load);
    }

    @Test
    void invalidYamlFailsOnLoad(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        write(file, "Broken: [unclosed\n");

        YamlKitRepository repository = new YamlKitRepository(file, () -> null);

        assertThrows(RuntimeException.class, repository::load);
    }

    @Test
    void recordsSaveAndReloadInGivenOrder(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        write(file, "");
        YamlKitRepository repository = new YamlKitRepository(file, () -> null);
        List<KitRecord> records = Arrays.asList(
            new KitRecord("One", "NORMAL", 10, "one-c", "one-a"),
            new KitRecord("Two", "KITMAP", 20, "two-c", "two-a")
        );

        repository.saveAll(records);

        List<KitRecord> loaded = new YamlKitRepository(file, () -> null).load();
        assertEquals(2, loaded.size());
        assertEquals("One", loaded.get(0).getName());
        assertEquals("Two", loaded.get(1).getName());
        assertEquals("two-c", loaded.get(1).getContents());
        assertEquals(20, loaded.get(1).getDelay());
    }

    private static void write(File file, String content) throws IOException {
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
    }

    private static YamlConfiguration load(File file) throws IOException {
        YamlConfiguration configuration = new YamlConfiguration();
        try {
            configuration.load(file);
        } catch (Exception error) {
            throw new IOException(error);
        }
        return configuration;
    }
}
