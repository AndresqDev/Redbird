package me.qiooip.lazarus.modules.kits.bukkit;

import me.qiooip.lazarus.modules.kits.domain.KitType;
import me.qiooip.lazarus.modules.kits.storage.KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.KitRecord;
import me.qiooip.lazarus.modules.kits.storage.KitRepository;
import me.qiooip.lazarus.modules.kits.storage.YamlKitRepository;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitDataMapperTest {

    @Test
    void mapsValidRecordInLegacyOrderAndDecodesContentsThenArmor() {
        RecordingCodec codec = new RecordingCodec();
        KitDataMapper mapper = new KitDataMapper(codec);

        KitData kit = mapper.fromRecord(new KitRecord("Starter", "NORMAL", 15, "CON", "ARM"));

        assertNotNull(kit);
        assertEquals("Starter", kit.getName());
        assertEquals(KitType.NORMAL, kit.getType());
        assertEquals(15, kit.getDelay());
        assertEquals("lazarus.kit.Starter", kit.getPermission());
        assertEquals(3, kit.getContents().length);
        assertEquals(3, kit.getArmor().length);
        assertEquals(Arrays.asList("CON", "ARM"), codec.decoded);
    }

    @Test
    void skipsInvalidTypeBeforeDecoding() {
        RecordingCodec codec = new RecordingCodec();
        KitDataMapper mapper = new KitDataMapper(codec);

        assertNull(mapper.fromRecord(new KitRecord("Bad", "normal", 5, "CON", "ARM")));
        assertNull(mapper.fromRecord(new KitRecord("Unknown", "OTHER", 5, "CON", "ARM")));
        assertTrue(codec.decoded.isEmpty());
    }

    @Test
    void missingTypeThrowsNullPointerBeforeDecoding() {
        RecordingCodec codec = new RecordingCodec();
        KitDataMapper mapper = new KitDataMapper(codec);

        assertThrows(NullPointerException.class,
            () -> mapper.fromRecord(new KitRecord("Missing", null, 0, "CON", "ARM")));
        assertTrue(codec.decoded.isEmpty());
    }

    @Test
    void encodesKitFieldsAndArraysInLegacyOrder() {
        RecordingCodec codec = new RecordingCodec();
        KitDataMapper mapper = new KitDataMapper(codec);

        KitData kit = new KitData();
        kit.setName("King");
        kit.setType(KitType.SPECIAL);
        kit.setDelay(-1);
        kit.setContents(new ItemStack[36]);
        kit.setArmor(new ItemStack[4]);

        KitRecord record = mapper.toRecord(kit);

        assertEquals("King", record.getName());
        assertEquals("SPECIAL", record.getType());
        assertEquals(-1, record.getDelay());
        assertEquals("b64:36", record.getContents());
        assertEquals("b64:4", record.getArmor());
        assertEquals(2, codec.encoded.size());
        assertEquals(36, codec.encoded.get(0).length);
        assertEquals(4, codec.encoded.get(1).length);
    }

    @Test
    void roundTripsThroughRealYamlWithFakeCodec(@TempDir File directory) throws IOException {
        File file = new File(directory, "kits.yml");
        String yaml = "Archer:\n"
            + "  type: KITMAP\n"
            + "  delay: 5\n"
            + "  contents: \"content-data\"\n"
            + "  armor: \"armor-data\"\n";
        Files.write(file.toPath(), yaml.getBytes(StandardCharsets.UTF_8));

        RecordingCodec codec = new RecordingCodec();
        KitRepository repository = new YamlKitRepository(file, () -> null);
        KitDataMapper mapper = new KitDataMapper(codec);

        List<KitRecord> records = repository.load();
        assertEquals(1, records.size());

        KitData kit = mapper.fromRecord(records.get(0));
        assertNotNull(kit);
        assertEquals("Archer", kit.getName());
        assertEquals(KitType.KITMAP, kit.getType());
        assertEquals(5, kit.getDelay());
        assertEquals(12, kit.getContents().length);
        assertEquals(10, kit.getArmor().length);

        kit.setDelay(60);
        repository.saveAll(Collections.singletonList(mapper.toRecord(kit)));

        YamlConfiguration saved = new YamlConfiguration();
        try {
            saved.load(file);
        } catch (Exception error) {
            throw new AssertionError(error);
        }

        assertEquals("KITMAP", saved.getString("Archer.type"));
        assertEquals(60, saved.getInt("Archer.delay"));
        assertEquals("b64:12", saved.getString("Archer.contents"));
        assertEquals("b64:10", saved.getString("Archer.armor"));
    }

    private static final class RecordingCodec implements KitItemCodec {

        private final List<String> decoded = new ArrayList<>();
        private final List<ItemStack[]> encoded = new ArrayList<>();

        @Override
        public String toBase64(ItemStack[] items) {
            this.encoded.add(items);
            return "b64:" + (items == null ? "null" : items.length);
        }

        @Override
        public ItemStack[] fromBase64(String data) {
            this.decoded.add(data);
            return new ItemStack[data == null ? 0 : data.length()];
        }
    }
}
