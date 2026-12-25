package me.qiooip.lazarus.modules.conquest.storage;

import me.qiooip.lazarus.games.conquest.ConquestData;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class JsonConquestRepository implements ConquestRepository {

    private final File conquestFile;
    private final ConquestJsonCodec codec;

    public JsonConquestRepository(File conquestFile, ConquestJsonCodec codec) {
        this.conquestFile = Objects.requireNonNull(conquestFile, "conquestFile");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public ConquestLoadResult load() {
        String content = readWholeFile(ensureFile());

        if(content == null) {
            return new ConquestLoadResult(new ConquestData(), false);
        }

        return new ConquestLoadResult(this.codec.deserialize(content), true);
    }

    @Override
    public void save(ConquestData conquest) {
        writeString(ensureFile(), this.codec.serialize(conquest));
    }

    private File ensureFile() {
        File parent = this.conquestFile.getParentFile();

        if(parent != null && !parent.exists()) parent.mkdir();

        if(!this.conquestFile.exists()) {
            try {
                this.conquestFile.createNewFile();
            } catch(IOException error) {
                error.printStackTrace();
            }
        }

        return this.conquestFile;
    }

    private static void writeString(File file, String content) {
        try(BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(content);
        } catch(IOException error) {
            error.printStackTrace();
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
        } catch(IOException error) {
            error.printStackTrace();
        }

        return null;
    }
}
