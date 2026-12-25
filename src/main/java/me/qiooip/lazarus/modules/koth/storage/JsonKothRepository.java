package me.qiooip.lazarus.modules.koth.storage;

import me.qiooip.lazarus.games.koth.KothData;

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

public final class JsonKothRepository implements KothRepository {

    private final File kothsFile;
    private final KothJsonCodec codec;

    public JsonKothRepository(File kothsFile, KothJsonCodec codec) {
        this.kothsFile = Objects.requireNonNull(kothsFile, "kothsFile");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public KothLoadResult load() {
        String content = readWholeFile(ensureFile());

        if(content == null) {
            return new KothLoadResult(new ArrayList<>(), false);
        }

        return new KothLoadResult(this.codec.deserialize(content), true);
    }

    @Override
    public void save(List<KothData> koths) {
        writeString(ensureFile(), this.codec.serialize(koths));
    }

    private File ensureFile() {
        File parent = this.kothsFile.getParentFile();

        if(parent != null && !parent.exists()) parent.mkdir();

        if(!this.kothsFile.exists()) {
            try {
                this.kothsFile.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return this.kothsFile;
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
