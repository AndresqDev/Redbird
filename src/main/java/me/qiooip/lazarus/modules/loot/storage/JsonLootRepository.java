package me.qiooip.lazarus.modules.loot.storage;

import me.qiooip.lazarus.games.loot.LootData;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JsonLootRepository implements LootRepository {

    private final File lootFile;
    private final LootJsonCodec codec;

    public JsonLootRepository(File lootFile, LootJsonCodec codec) {
        this.codec = Objects.requireNonNull(codec, "codec");
        this.lootFile = getOrCreateFile(lootFile.getParentFile(), lootFile.getName());
    }

    @Override
    public List<LootData> load() {
        String content = readWholeFile(this.lootFile);

        if(content == null) {
            return new ArrayList<>();
        }

        return this.codec.deserialize(content);
    }

    @Override
    public void save(List<LootData> loots) {
        writeString(this.lootFile, this.codec.serialize(loots));
    }

    private static File getOrCreateFile(File parent, String name) {
        File file = new File(parent, name);

        if(!parent.exists()) parent.mkdir();

        if(!file.exists()) {
            try {
                file.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return file;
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
