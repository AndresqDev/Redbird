package me.qiooip.lazarus.modules.deathban.storage;

import me.qiooip.lazarus.deathban.Deathban;
import me.qiooip.lazarus.modules.deathban.api.DeathbanJsonCodec;
import me.qiooip.lazarus.modules.deathban.api.DeathbanLoadResult;
import me.qiooip.lazarus.modules.deathban.api.DeathbanRepository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class JsonDeathbanRepository implements DeathbanRepository {

    private final File deathbansFile;
    private final DeathbanJsonCodec codec;

    public JsonDeathbanRepository(File deathbansFile, DeathbanJsonCodec codec) {
        this.deathbansFile = Objects.requireNonNull(deathbansFile, "deathbansFile");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public DeathbanLoadResult load() {
        String content = readWholeFile(ensureFile());

        if(content == null) {
            return new DeathbanLoadResult(new HashMap<>(), false);
        }

        return new DeathbanLoadResult(this.codec.deserialize(content), true);
    }

    @Override
    public void save(Map<UUID, Deathban> deathbans) {
        writeString(ensureFile(), this.codec.serialize(deathbans));
    }

    private File ensureFile() {
        File parent = this.deathbansFile.getParentFile();

        if(parent != null && !parent.exists()) parent.mkdir();

        if(!this.deathbansFile.exists()) {
            try {
                this.deathbansFile.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return this.deathbansFile;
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
