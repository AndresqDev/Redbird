package me.qiooip.lazarus.modules.dtc.storage;

import me.qiooip.lazarus.games.dtc.DtcData;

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

public final class JsonDtcRepository implements DtcRepository {

    private final File dtcFile;
    private final DtcJsonCodec codec;

    public JsonDtcRepository(File dtcFile, DtcJsonCodec codec) {
        this.dtcFile = Objects.requireNonNull(dtcFile, "dtcFile");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public DtcData load() {
        String content = readWholeFile(ensureFile());

        if(content == null) {
            return new DtcData();
        }

        return this.codec.deserialize(content);
    }

    @Override
    public void save(DtcData data) {
        writeString(ensureFile(), this.codec.serialize(data));
    }

    private File ensureFile() {
        File parent = this.dtcFile.getParentFile();

        if(parent != null && !parent.exists()) parent.mkdir();

        if(!this.dtcFile.exists()) {
            try {
                this.dtcFile.createNewFile();
            } catch(IOException e) {
                e.printStackTrace();
            }
        }

        return this.dtcFile;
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
