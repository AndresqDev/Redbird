package me.qiooip.lazarus.modules.schedule.storage;

import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonScheduleRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void constructorCreatesEmptyScheduleFileAndLoadReturnsEmptyList() {
        JsonScheduleRepository repository = new JsonScheduleRepository(this.tempDir.toFile());
        File file = new File(this.tempDir.toFile(), "schedule.json");

        assertTrue(file.exists());
        assertTrue(repository.load().isEmpty());
    }

    @Test
    void saveWritesLegacyJsonShapeWithReflectiveLocalDateTime() throws Exception {
        JsonScheduleRepository repository = new JsonScheduleRepository(this.tempDir.toFile());
        ScheduleEntry entry = new ScheduleEntry(1, "Koth", "12:00", LocalDateTime.of(2026, 12, 24, 12, 0));

        repository.save(Collections.singletonList(entry));

        String expected = "[\n"
            + "  {\n"
            + "    \"id\": 1,\n"
            + "    \"name\": \"Koth\",\n"
            + "    \"timeString\": \"12:00\",\n"
            + "    \"time\": {\n"
            + "      \"date\": {\n"
            + "        \"year\": 2026,\n"
            + "        \"month\": 12,\n"
            + "        \"day\": 24\n"
            + "      },\n"
            + "      \"time\": {\n"
            + "        \"hour\": 12,\n"
            + "        \"minute\": 0,\n"
            + "        \"second\": 0,\n"
            + "        \"nano\": 0\n"
            + "      }\n"
            + "    }\n"
            + "  }\n"
            + "]";
        String content = new String(Files.readAllBytes(new File(this.tempDir.toFile(), "schedule.json").toPath()),
            StandardCharsets.UTF_8);
        assertEquals(expected, content);
    }

    @Test
    void saveAndLoadRoundTripPreservesAllFields() {
        JsonScheduleRepository repository = new JsonScheduleRepository(this.tempDir.toFile());
        ScheduleEntry first = new ScheduleEntry(1, "Conquest", "11:30", LocalDateTime.of(2026, 12, 24, 11, 30));
        ScheduleEntry second = new ScheduleEntry(2, "DTC", "0:05", LocalDateTime.of(2026, 12, 25, 0, 5));

        repository.save(Arrays.asList(first, second));
        List<ScheduleEntry> loaded = new JsonScheduleRepository(this.tempDir.toFile()).load();

        assertEquals(2, loaded.size());
        assertEquals(1, loaded.get(0).getId());
        assertEquals("Conquest", loaded.get(0).getName());
        assertEquals("11:30", loaded.get(0).getTimeString());
        assertEquals(LocalDateTime.of(2026, 12, 24, 11, 30), loaded.get(0).getTime());
        assertEquals(2, loaded.get(1).getId());
        assertEquals("DTC", loaded.get(1).getName());
        assertEquals("0:05", loaded.get(1).getTimeString());
        assertEquals(LocalDateTime.of(2026, 12, 25, 0, 5), loaded.get(1).getTime());
    }

    @Test
    void saveEmptyListWritesEmptyJsonArray() throws Exception {
        JsonScheduleRepository repository = new JsonScheduleRepository(this.tempDir.toFile());

        repository.save(Collections.<ScheduleEntry>emptyList());

        String content = new String(Files.readAllBytes(new File(this.tempDir.toFile(), "schedule.json").toPath()),
            StandardCharsets.UTF_8);
        assertEquals("[]", content);
        assertTrue(repository.load().isEmpty());
    }

    @Test
    void loadReadsLinesConcatenatedWithoutNewlines() throws Exception {
        File file = new File(this.tempDir.toFile(), "schedule.json");
        Files.write(file.toPath(), ("[\n  {\n    \"id\": 7,\n    \"name\": \"EnderDragon\",\n"
            + "    \"timeString\": \"23:59\",\n    \"time\": {\n      \"date\": {\n        \"year\": 2026,\n"
            + "        \"month\": 12,\n        \"day\": 31\n      },\n      \"time\": {\n        \"hour\": 23,\n"
            + "        \"minute\": 59,\n        \"second\": 0,\n        \"nano\": 0\n      }\n    }\n  }\n]\n")
            .getBytes(StandardCharsets.UTF_8));

        List<ScheduleEntry> loaded = new JsonScheduleRepository(this.tempDir.toFile()).load();

        assertEquals(1, loaded.size());
        assertEquals(7, loaded.get(0).getId());
        assertEquals("EnderDragon", loaded.get(0).getName());
        assertEquals(LocalDateTime.of(2026, 12, 31, 23, 59), loaded.get(0).getTime());
    }
}
