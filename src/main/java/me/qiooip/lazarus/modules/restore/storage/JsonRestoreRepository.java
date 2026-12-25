package me.qiooip.lazarus.modules.restore.storage;

import me.qiooip.lazarus.modules.restore.api.InventoryData;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class JsonRestoreRepository implements RestoreRepository {

    private final File restoreDir;
    private final RestoreJsonCodec codec;
    private final Clock clock;

    public JsonRestoreRepository(File restoreDir, RestoreJsonCodec codec, Clock clock) {
        this.restoreDir = Objects.requireNonNull(restoreDir, "restoreDir");
        this.codec = Objects.requireNonNull(codec, "codec");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public Map<UUID, InventoryData> load(int fileCacheHours) {
        Map<UUID, InventoryData> inventories = new HashMap<>();
        File[] files = this.restoreDir.listFiles();
        if(files == null) return inventories;

        for(File file : files) {
            Instant creationDate = creationDate(file);
            if(creationDate == null) continue;

            if(ChronoUnit.HOURS.between(creationDate, Instant.now(this.clock)) > fileCacheHours) {
                file.delete();
                continue;
            }

            String content = readWholeFile(file);
            if(content == null) continue;

            UUID uuid = UUID.fromString(file.getName().replace(".json", ""));
            inventories.put(uuid, this.codec.deserialize(content));
        }

        return inventories;
    }

    @Override
    public void save(Map<UUID, InventoryData> inventories) {
        inventories.forEach((uuid, inventory) -> {
            if(!this.restoreDir.exists()) this.restoreDir.mkdir();

            File file = ensureFile(uuid.toString() + ".json");
            writeString(file, this.codec.serialize(inventory));
        });
    }

    @Override
    public void delete(UUID uuid) {
        new File(this.restoreDir, uuid.toString() + ".json").delete();
    }

    private File ensureFile(String fileName) {
        File file = new File(this.restoreDir, fileName);

        if(!file.exists()) {
            try {
                file.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return file;
    }

    private static Instant creationDate(File file) {
        try {
            BasicFileAttributes attributes = Files.readAttributes(file.toPath(), BasicFileAttributes.class);
            return attributes.creationTime().toInstant();
        } catch(IOException e) {
            e.printStackTrace();
        }

        return null;
    }

    private static void writeString(File file, String content) {
        try(BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(content);
        } catch(IOException e) {
            e.printStackTrace();
        }
    }

    private static String readWholeFile(File file) {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;

            while((line = reader.readLine()) != null) {
                builder.append(line);
            }

            return builder.length() != 0 ? builder.toString() : null;
        } catch(IOException e) {
            e.printStackTrace();
        }

        return null;
    }
}
